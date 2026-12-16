package software.ulpgc.katas;

import software.ulpgc.katas.adapters.JsonFileSummaryWriter;
import software.ulpgc.katas.adapters.RandomUserStore;
import software.ulpgc.katas.domain.UserSummarizer;
import software.ulpgc.katas.domain.model.User;
import software.ulpgc.katas.domain.model.UserSummary;
import software.ulpgc.katas.ports.SummaryWriter;
import software.ulpgc.katas.ports.UserServiceException;
import software.ulpgc.katas.ports.UserStore;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;

public class Main {
    private static final String DEFAULT_URL = "https://randomuser.me/api/?results=20&seed=ulpgc&inc=name,gender,dob,nat";
    private static final int DEFAULT_MINIMUM_AGE = 50;
    private static final Path OUTPUT = Path.of("output", "summary.json");
    private static final Duration TIMEOUT = Duration.ofSeconds(10);

    public static void main(String[] args) {
        URI uri = uriFrom(args.length > 0 ? args[0] : DEFAULT_URL);
        int minimumAge = minimumAgeFrom(args.length > 1 ? args[1] : String.valueOf(DEFAULT_MINIMUM_AGE));

        UserStore store = new RandomUserStore(uri, TIMEOUT);
        SummaryWriter writer = new JsonFileSummaryWriter(OUTPUT);
        try {
            List<User> users = store.load();
            UserSummary summary = new UserSummarizer(minimumAge).summarize(users);
            writer.write(summary);
            System.out.println("Received " + users.size() + " users, " + summary.total()
                    + " aged " + minimumAge + " or more. Summary saved to " + OUTPUT);
        } catch (UserServiceException e) {
            exitWith(1, e.reason() + ": " + e.getMessage());
        } catch (IOException e) {
            exitWith(2, "Could not write " + OUTPUT + ": " + e.getMessage());
        }
    }

    private static URI uriFrom(String text) {
        try {
            URI uri = URI.create(text);
            if (!"http".equals(uri.getScheme()) && !"https".equals(uri.getScheme())) {
                exitWith(3, "Invalid URL (it must start with http:// or https://): " + text);
            }
            return uri;
        } catch (IllegalArgumentException e) {
            exitWith(3, "Invalid URL: " + text);
            return null;
        }
    }

    private static int minimumAgeFrom(String text) {
        try {
            int age = Integer.parseInt(text);
            if (age < 0) exitWith(3, "The minimum age cannot be negative: " + text);
            return age;
        } catch (NumberFormatException e) {
            exitWith(3, "The minimum age must be a whole number: " + text);
            return 0;
        }
    }

    private static void exitWith(int code, String message) {
        System.err.println(message);
        System.exit(code);
    }
}
