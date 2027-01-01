package com.svi.training.tictactoe_springboot.repository.impl;

import com.svi.training.tictactoe_springboot.entity.Player;
import com.svi.training.tictactoe_springboot.repository.PlayerRepository;
import com.svi.training.tictactoe_springboot.repository.RecordFileRepository;
import com.svi.training.tictactoe_springboot.util.Ids;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

@Repository
public class FlatFilePlayerRepository implements PlayerRepository {

    private final Path root;
    private final RecordFileRepository files;
    private final Path bootProfiles;

    public FlatFilePlayerRepository(
            @Value("${tictactoe.data-dir}") String dataDirectory,
            RecordFileRepository files) {
        this.files = files;
        root = Path.of(dataDirectory);
        bootProfiles = root.resolve("players");
    }

    @Override
    public synchronized void save(Player player) {
        try {
            Files.createDirectories(root);
            Files.writeString(root.resolve(player.playerid() + ".profile"), player.name() + "\n");
        } catch (IOException e) {
            throw new IllegalStateException("Could not save player", e);
        }
    }

    @Override
    public synchronized Optional<Player> findById(UUID id) {
        Path profile = root.resolve(id + ".profile");
        Path encoded = bootProfiles.resolve(id + ".txt");
        try {
            if (Files.isRegularFile(profile)) {
                return Files.readAllLines(profile).stream().findFirst()
                        .map(String::trim)
                        .filter(name -> !name.isBlank())
                        .map(name -> new Player(id, name));
            }
            if (Files.isRegularFile(encoded)) {
                byte[] bytes = Base64.getUrlDecoder().decode(Files.readString(encoded).trim());
                return Optional.of(new Player(id, new String(bytes, StandardCharsets.UTF_8)));
            }
            return Optional.empty();
        } catch (IOException e) {
            throw new IllegalStateException("Could not read player", e);
        }
    }

    @Override
    public synchronized List<Player> findAll() {
        try {
            return Stream.concat(files.ids(root, ".profile").stream(),
                            files.ids(bootProfiles, ".txt").stream())
                    .distinct()
                    .map(this::findById)
                    .flatMap(Optional::stream)
                    .toList();
        } catch (IOException e) {
            throw new IllegalStateException("Could not list players", e);
        }
    }

    @Override
    public synchronized List<UUID> findGameIds(UUID playerid) {
        Path file = root.resolve(playerid + ".txt");
        try {
            if (!Files.isRegularFile(file) || files.isGame(file)) {
                return List.of();
            }
            try (var lines = Files.lines(file)) {
                return lines.map(String::trim)
                        .filter(Ids::isValid)
                        .map(UUID::fromString)
                        .distinct()
                        .toList();
            }
        } catch (IOException e) {
            throw new IllegalStateException("Could not read player history", e);
        }
    }

    @Override
    public synchronized void addGameIfAbsent(UUID playerid, UUID gameid) {
        if (!findGameIds(playerid).contains(gameid)) {
            try {
                files.append(root.resolve(playerid + ".txt"), gameid.toString());
            } catch (IOException e) {
                throw new IllegalStateException("Could not update player history", e);
            }
        }
    }
}
