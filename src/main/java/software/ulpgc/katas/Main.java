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
        URI uri = URI.create(args.length > 0 ? args[0] : DEFAULT_URL);
        int minimumAge = args.length > 1 ? Integer.parseInt(args[1]) : DEFAULT_MINIMUM_AGE;

        UserStore store = new RandomUserStore(uri, TIMEOUT);
        SummaryWriter writer = new JsonFileSummaryWriter(OUTPUT);
        try {
            List<User> users = store.load();
            UserSummary summary = new UserSummarizer(minimumAge).summarize(users);
            writer.write(summary);
            System.out.println("Received " + users.size() + " users, " + summary.total()
                    + " aged " + minimumAge + " or more. Summary saved to " + OUTPUT);
        } catch (UserServiceException e) {
            System.err.println(e.reason() + ": " + e.getMessage());
            System.exit(1);
        } catch (IOException e) {
            System.err.println("Could not write " + OUTPUT + ": " + e.getMessage());
            System.exit(2);
        }
    }
}
