package software.ulpgc.katas.domain;

import software.ulpgc.katas.domain.model.User;
import software.ulpgc.katas.domain.model.UserSummary;

import java.util.List;
import java.util.Comparator;
import java.util.Map;
import java.util.TreeMap;

import static java.util.stream.Collectors.counting;
import static java.util.stream.Collectors.groupingBy;

public class UserSummarizer {
    private final int minimumAge;

    public UserSummarizer(int minimumAge) {
        this.minimumAge = minimumAge;
    }

    public UserSummary summarize(List<User> users) {
        List<User> selected = users.stream().filter(user -> user.age() >= minimumAge).toList();
        return new UserSummary(minimumAge, selected.size(), averageAgeOf(selected),
                countByGender(selected), countByNationality(selected), oldestOf(selected), sortedNamesOf(selected));
    }

    private double averageAgeOf(List<User> users) {
        double average = users.stream().mapToInt(User::age).average().orElse(0);
        return Math.round(average * 10) / 10.0;
    }

    private Map<String, Long> countByGender(List<User> users) {
        return users.stream().collect(groupingBy(User::gender, TreeMap::new, counting()));
    }

    private Map<String, Long> countByNationality(List<User> users) {
        return users.stream().collect(groupingBy(User::nationality, TreeMap::new, counting()));
    }

    private String oldestOf(List<User> users) {
        return users.stream().max(Comparator.comparingInt(User::age)).map(User::name).orElse(null);
    }

    private List<String> sortedNamesOf(List<User> users) {
        return users.stream().map(User::name).sorted().toList();
    }
}
