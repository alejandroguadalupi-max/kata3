package software.ulpgc.katas.adapters;

import java.util.List;

public record RandomUserResponse(List<Result> results) {
    public record Result(String gender, Name name, Dob dob, String nat) {
    }

    public record Name(String first, String last) {
    }

    public record Dob(int age) {
    }
}
