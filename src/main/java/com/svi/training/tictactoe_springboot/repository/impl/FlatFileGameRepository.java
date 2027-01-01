package com.svi.training.tictactoe_springboot.repository.impl;

import com.svi.training.tictactoe_springboot.entity.GameMove;
import com.svi.training.tictactoe_springboot.enums.Symbol;
import com.svi.training.tictactoe_springboot.repository.GameRepository;
import com.svi.training.tictactoe_springboot.repository.RecordFileRepository;
import com.svi.training.tictactoe_springboot.util.Ids;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.TreeSet;
import java.util.UUID;

@Repository
public class FlatFileGameRepository implements GameRepository {

    private final Path root;
    private final RecordFileRepository files;
    private final Path bootGames;

    public FlatFileGameRepository(
            @Value("${tictactoe.data-dir}") String dataDirectory,
            RecordFileRepository files) {
        this.files = files;
        root = Path.of(dataDirectory);
        bootGames = root.resolve("games");
    }

    @Override
    public synchronized boolean exists(UUID id) {
        try {
            return Files.isRegularFile(bootGames.resolve(id + ".txt"))
                    || files.isGame(root.resolve(id + ".txt"));
        } catch (IOException e) {
            throw new IllegalStateException("Could not check game", e);
        }
    }

    @Override
    public synchronized void saveMove(GameMove move) {
        Path encoded = bootGames.resolve(move.gameid() + ".txt");
        try {
            if (Files.isRegularFile(encoded)) {
                String name = Base64.getUrlEncoder().withoutPadding()
                        .encodeToString(move.playerName().getBytes(StandardCharsets.UTF_8));
                files.append(encoded, String.join("|", move.playerid().toString(), name,
                        move.symbol().name(), Integer.toString(move.location()), move.datesave()));
            } else if (move.roomCode() != null) {
                // The existing seven-column format preserves the room after it closes.
                files.append(root.resolve(move.gameid() + ".txt"), String.join(",",
                        move.gameid().toString(), move.playerid().toString(), move.playerName(), move.symbol().name(),
                        Integer.toString(move.location()), move.datesave(), move.roomCode()));
            } else {
                files.append(root.resolve(move.gameid() + ".txt"), String.join(",",
                        move.gameid().toString(), move.playerid().toString(), move.symbol().name(),
                        Integer.toString(move.location()), move.datesave()));
            }
        } catch (IOException e) {
            throw new IllegalStateException("Could not save game move", e);
        }
    }

    @Override
    public synchronized List<GameMove> findMoves(UUID id) {
        Path encoded = bootGames.resolve(id + ".txt");
        boolean boot = Files.isRegularFile(encoded);
        Path file = boot ? encoded : root.resolve(id + ".txt");
        if (!Files.isRegularFile(file)) {
            return List.of();
        }
        try (var lines = Files.lines(file)) {
            return lines.filter(line -> !line.isBlank())
                    .map(line -> parse(id, line, boot))
                    .filter(Objects::nonNull)
                    .toList();
        } catch (IOException e) {
            throw new IllegalStateException("Could not read game moves", e);
        }
    }

    private GameMove parse(UUID id, String line, boolean boot) {
        String[] fields = line.split(boot ? "\\|" : ",", -1);
        if (boot && fields.length != 5) {
            return null;
        }
        if (!boot && (fields.length < 5 || fields.length > 7 || !id.toString().equalsIgnoreCase(fields[0].trim()))) {
            return null;
        }

        // Payara rows have five fields, optionally a name before the symbol and a trailing room code.
        int index = fields.length == 5 ? 2 : 3;
        String playerId = fields[boot ? 0 : 1].trim();
        if (!Ids.isValid(playerId)) {
            return null;
        }
        try {
            String name = fields.length == 5 ? "" : fields[2].trim();
            if (boot) {
                name = new String(Base64.getUrlDecoder().decode(fields[1]), StandardCharsets.UTF_8);
            }
            int location = Integer.parseInt(fields[index + 1].trim());
            if (location < 0 || location > 8) {
                return null;
            }
            return new GameMove(id, UUID.fromString(playerId), name, Symbol.valueOf(fields[index].trim()),
                    location, fields[index + 2].trim(), fields.length == 7 ? fields[6].trim() : null);
        } catch (IllegalArgumentException e) {
            // The original reader skipped malformed rows without losing the rest of the game.
            return null;
        }
    }

    @Override
    public synchronized List<UUID> findAllGameIds() {
        try {
            var ids = new TreeSet<>(Comparator.comparing(UUID::toString));
            ids.addAll(files.ids(bootGames, ".txt"));
            for (UUID id : files.ids(root, ".txt")) {
                if (files.isGame(root.resolve(id + ".txt"))) {
                    ids.add(id);
                }
            }
            return List.copyOf(ids);
        } catch (IOException e) {
            throw new IllegalStateException("Could not list games", e);
        }
    }

    @Override
    public synchronized List<UUID> findUnindexedGames(UUID playerid) {
        // The earlier Spring Boot layout had no player index.
        try {
            return files.ids(bootGames, ".txt").stream()
                    .map(this::findMoves)
                    .filter(moves -> moves.stream().anyMatch(move -> move.playerid().equals(playerid)))
                    .sorted(Comparator.comparing(moves -> moves.getLast().datesave()))
                    .map(moves -> moves.getFirst().gameid())
                    .toList();
        } catch (IOException e) {
            throw new IllegalStateException("Could not list games", e);
        }
    }
}
