package software.ulpgc.katas.adapters;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import software.ulpgc.katas.domain.model.User;
import software.ulpgc.katas.ports.UserServiceException;
import software.ulpgc.katas.ports.UserStore;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import static software.ulpgc.katas.ports.UserServiceException.Reason.*;

public class RandomUserStore implements UserStore {
    private final URI uri;
    private final Duration timeout;
    private final HttpClient client;
    private final Gson gson = new Gson();

    public RandomUserStore(URI uri, Duration timeout) {
        this.uri = uri;
        this.timeout = timeout;
        this.client = HttpClient.newBuilder().connectTimeout(timeout).build();
    }

    @Override
    public List<User> load() throws UserServiceException {
        return toUsers(parse(fetch()));
    }

    private String fetch() throws UserServiceException {
        HttpRequest request = HttpRequest.newBuilder(uri).timeout(timeout).GET().build();
        HttpResponse<String> response;
        try {
            response = client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (HttpTimeoutException e) {
            throw new UserServiceException(TIMEOUT, "No answer from " + uri + " after " + timeout.toMillis() + " ms", e);
        } catch (IOException e) {
            throw new UserServiceException(CONNECTION_FAILED, "Could not connect to " + uri, e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new UserServiceException(CONNECTION_FAILED, "Request to " + uri + " was interrupted", e);
        }
        if (response.statusCode() != 200) {
            throw new UserServiceException(HTTP_ERROR, uri + " answered HTTP " + response.statusCode());
        }
        return response.body();
    }

    private RandomUserResponse parse(String body) throws UserServiceException {
        try {
            RandomUserResponse response = gson.fromJson(body, RandomUserResponse.class);
            if (response == null || response.results() == null) {
                throw new UserServiceException(INVALID_JSON, "The response has no 'results' list");
            }
            return response;
        } catch (JsonParseException e) {
            throw new UserServiceException(INVALID_JSON, "The response is not valid JSON", e);
        }
    }

    private List<User> toUsers(RandomUserResponse response) throws UserServiceException {
        List<User> users = new ArrayList<>();
        for (RandomUserResponse.Result result : response.results()) {
            users.add(toUser(result));
        }
        return users;
    }

    private User toUser(RandomUserResponse.Result result) throws UserServiceException {
        if (result == null || result.name() == null || result.dob() == null || result.gender() == null) {
            throw new UserServiceException(INVALID_JSON, "A user in the response has missing fields");
        }
        String name = result.name().first() + " " + result.name().last();
        return new User(name, result.gender(), result.dob().age(), result.nat());
    }
}
