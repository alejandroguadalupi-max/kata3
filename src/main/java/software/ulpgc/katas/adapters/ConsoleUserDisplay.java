package software.ulpgc.katas.adapters;

import software.ulpgc.katas.domain.model.User;
import software.ulpgc.katas.ports.UserDisplay;

public class ConsoleUserDisplay implements UserDisplay {
    @Override
    public void show(User user) {
        System.out.println(user);
    }
}
