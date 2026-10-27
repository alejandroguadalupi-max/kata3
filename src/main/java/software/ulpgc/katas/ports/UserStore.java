package software.ulpgc.katas.ports;

public interface UserStore {
    List<User> load();
}
