package com.svi.training.tictactoe_springboot.repository.impl;

import com.svi.training.tictactoe_springboot.repository.RecordFileRepository;
import com.svi.training.tictactoe_springboot.util.Ids;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.UUID;

@Repository
class RecordFiles implements RecordFileRepository {

    @Override
    public List<UUID> ids(Path folder, String extension) throws IOException {
        if (!Files.isDirectory(folder)) {
            return List.of();
        }
        try (var paths = Files.list(folder)) {
            return paths.filter(Files::isRegularFile)
                    .map(path -> path.getFileName().toString())
                    .filter(name -> name.endsWith(extension))
                    .map(name -> name.substring(0, name.length() - extension.length()))
                    .filter(Ids::isValid)
                    .sorted()
                    .map(UUID::fromString)
                    .toList();
        }
    }

    // Payara used the same extension for game CSV files and player history indexes.
    @Override
    public boolean isGame(Path file) throws IOException {
        if (!Files.isRegularFile(file)) {
            return false;
        }
        try (var lines = Files.lines(file)) {
            return lines.filter(line -> !line.isBlank()).findFirst()
                    .map(line -> line.contains(",")).orElse(false);
        }
    }

    @Override
    public void append(Path file, String line) throws IOException {
        Files.createDirectories(file.getParent());
        // An imported file can end immediately after a field. Keep the new row separate.
        if (Files.exists(file) && !endsWithNewline(file)) {
            line = "\n" + line;
        }
        Files.writeString(file, line + "\n", StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    private boolean endsWithNewline(Path file) throws IOException {
        try (var channel = Files.newByteChannel(file)) {
            if (channel.size() == 0) {
                return true;
            }
            ByteBuffer last = ByteBuffer.allocate(1);
            channel.position(channel.size() - 1);
            channel.read(last);
            return last.get(0) == '\n' || last.get(0) == '\r';
        }
    }
}
