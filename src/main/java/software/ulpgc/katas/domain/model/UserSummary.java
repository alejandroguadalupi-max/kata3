package software.ulpgc.katas.domain.model;

import java.util.List;
import java.util.Map;

public record UserSummary(int minimumAge, int total, double averageAge,
                          Map<String, Long> byGender, Map<String, Long> byNationality,
                          String oldest, List<String> names) {
}
