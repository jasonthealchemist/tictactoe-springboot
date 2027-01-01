package com.svi.training.tictactoe_springboot.repository;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

public interface RecordFileRepository {

    List<UUID> ids(Path folder, String extension) throws IOException;

    boolean isGame(Path file) throws IOException;

    void append(Path file, String line) throws IOException;
}
