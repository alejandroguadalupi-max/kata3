package software.ulpgc.katas;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import software.ulpgc.katas.adapters.ConsoleUserDisplay;
import software.ulpgc.katas.adapters.RandomUserStore;
import software.ulpgc.katas.domain.model.User;
import software.ulpgc.katas.ports.UserDisplay;
import software.ulpgc.katas.ports.UserStore;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

public class Main {
    public static void main(String[] args) throws URISyntaxException, IOException, InterruptedException {
        UserStore userStore = new RandomUserStore(20);
        UserDisplay userDisplay = new ConsoleUserDisplay();
        List<User> users = userStore.load();
        for (User user : users) 
            userDisplay.show(user);
    }
}
