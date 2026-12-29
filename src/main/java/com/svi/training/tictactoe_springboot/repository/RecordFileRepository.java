package com.svi.training.tictactoe_springboot.repository;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public interface RecordFileRepository {

    List<String> ids(Path folder, String extension) throws IOException;

    boolean isGame(Path file) throws IOException;

    void append(Path file, String line) throws IOException;
}
