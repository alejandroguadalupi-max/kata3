package software.ulpgc.katas.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.katas.domain.model.User;
import software.ulpgc.katas.domain.model.UserSummary;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class UserSummarizerTest {
    private final List<User> users = List.of(
            new User("Ana Ruiz", "female", 34, "ES"),
            new User("John Smith", "male", 25, "US"),
            new User("Marie Dubois", "female", 61, "FR"),
            new User("Liam Brown", "male", 47, "GB"));

    @Test
    void keeps_only_users_of_the_minimum_age_or_older() {
        UserSummary summary = new UserSummarizer(30).summarize(users);
        assertEquals(new UserSummary(30, 3, 47.3,
                Map.of("female", 2L, "male", 1L),
                Map.of("ES", 1L, "FR", 1L, "GB", 1L),
                "Marie Dubois",
                List.of("Ana Ruiz", "Liam Brown", "Marie Dubois")), summary);
    }

    @Test
    void minimum_age_zero_keeps_everybody() {
        UserSummary summary = new UserSummarizer(0).summarize(users);
        assertEquals(4, summary.total());
        assertEquals(41.8, summary.averageAge());
        assertEquals("Marie Dubois", summary.oldest());
    }

    @Test
    void no_users_gives_an_empty_summary() {
        UserSummary summary = new UserSummarizer(30).summarize(List.of());
        assertEquals(new UserSummary(30, 0, 0.0, Map.of(), Map.of(), null, List.of()), summary);
    }
}