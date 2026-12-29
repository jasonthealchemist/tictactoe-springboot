package com.svi.training.tictactoe_springboot.repository.impl;

import com.svi.training.tictactoe_springboot.entity.GameMove;
import com.svi.training.tictactoe_springboot.repository.GameRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Base64;
import java.util.List;

@Repository
public class FlatFileGameRepository implements GameRepository {

    private final Path root;

    public FlatFileGameRepository(@Value("${tictactoe.data-dir}") String dataDirectory) {
        root = Path.of(dataDirectory).resolve("games");
    }

    private Path file(String id) {
        return root.resolve(id + ".txt");
    }

    private String encode(String value) {
        return Base64.getUrlEncoder().withoutPadding()
                .encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    private String decode(String value) {
        return new String(Base64.getUrlDecoder().decode(value), StandardCharsets.UTF_8);
    }

    @Override
    public synchronized void saveMove(GameMove move) {
        String line = String.join("|",
                move.playerid(),
                encode(move.playerName()),
                move.symbol(),
                Integer.toString(move.location()),
                move.datesave()) + System.lineSeparator();

        try {
            Files.createDirectories(root);
            Files.writeString(
                    file(move.gameid()),
                    line,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new IllegalStateException("Could not save game move", e);
        }
    }

    @Override
    public synchronized List<GameMove> findMoves(String id) {
        try {
            if (!Files.exists(file(id))) {
                return List.of();
            }

            return Files.readAllLines(file(id), StandardCharsets.UTF_8).stream()
                    .filter(line -> !line.isBlank())
                    .map(line -> {
                        String[] fields = line.split("\\|", -1);
                        return new GameMove(
                                id,
                                fields[0],
                                decode(fields[1]),
                                fields[2],
                                Integer.parseInt(fields[3]),
                                fields[4]);
                    })
                    .toList();
        } catch (IOException | IllegalArgumentException e) {
            throw new IllegalStateException("Could not read game moves", e);
        }
    }

    @Override
    public synchronized List<String> findAllGameIds() {
        if (!Files.isDirectory(root)) {
            return List.of();
        }

        try (var paths = Files.list(root)) {
            return paths.filter(Files::isRegularFile)
                    .map(p -> p.getFileName().toString().replaceFirst("\\.txt$", ""))
                    .toList();
        } catch (IOException e) {
            throw new IllegalStateException("Could not list games", e);
        }
    }
}
