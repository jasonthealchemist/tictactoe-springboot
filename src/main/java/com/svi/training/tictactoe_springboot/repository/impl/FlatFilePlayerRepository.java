package com.svi.training.tictactoe_springboot.repository.impl;

import com.svi.training.tictactoe_springboot.entity.Player;
import com.svi.training.tictactoe_springboot.repository.PlayerRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.List;
import java.util.Optional;

@Repository
public class FlatFilePlayerRepository implements PlayerRepository {

    private final Path root;

    public FlatFilePlayerRepository(@Value("${tictactoe.data-dir}") String dataDirectory) {
        root = Path.of(dataDirectory).resolve("players");
    }

    private Path file(String id) {
        return root.resolve(id + ".txt");
    }

    private String encode(String name) {
        return Base64.getUrlEncoder().withoutPadding()
                .encodeToString(name.getBytes(StandardCharsets.UTF_8));
    }

    private String decode(String value) {
        return new String(Base64.getUrlDecoder().decode(value), StandardCharsets.UTF_8);
    }

    @Override
    public synchronized void save(Player player) {
        try {
            Files.createDirectories(root);
            Files.writeString(file(player.playerid()), encode(player.name()), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Could not save player", e);
        }
    }

    @Override
    public synchronized Optional<Player> findById(String id) {
        try {
            Path file = file(id);
            return Files.exists(file)
                    ? Optional.of(new Player(id, decode(Files.readString(file, StandardCharsets.UTF_8).trim())))
                    : Optional.empty();
        } catch (IOException e) {
            throw new IllegalStateException("Could not read player", e);
        }
    }

    @Override
    public synchronized List<Player> findAll() {
        if (!Files.isDirectory(root)) {
            return List.of();
        }

        try (var paths = Files.list(root)) {
            return paths.filter(Files::isRegularFile)
                    .map(p -> findById(p.getFileName().toString().replaceFirst("\\.txt$", "")).orElseThrow())
                    .toList();
        } catch (IOException e) {
            throw new IllegalStateException("Could not list players", e);
        }
    }
}
