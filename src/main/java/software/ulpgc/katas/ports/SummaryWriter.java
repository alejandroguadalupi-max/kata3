package software.ulpgc.katas.ports;

import software.ulpgc.katas.domain.model.UserSummary;

import java.io.IOException;

public interface SummaryWriter {
    void write(UserSummary summary) throws IOException;
}
