package software.ulpgc.katas;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class Main {
    public static void main(String[] args) throws URISyntaxException, IOException, InterruptedException {
        try (HttpClient client = HttpClient.newHttpClient()) {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(new URI("https://randomuser.me/api?results=10"))
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            String json = response.body();
            Gson gson = new Gson();
            JsonArray results = gson.fromJson(json, JsonObject.class)
                    .get("results").getAsJsonArray();
            for (JsonElement result : results) {
                UserDto user = gson.fromJson(result, UserDto.class);
                System.out.println(String.join("\t",
                        user.name.first,
                        user.name.last,
                        user.dob.date));
            }
        }
    }
}
