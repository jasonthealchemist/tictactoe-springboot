package com.svi.training.tictactoe_springboot.repository.impl;

import com.svi.training.tictactoe_springboot.entity.Room;
import com.svi.training.tictactoe_springboot.repository.RecordFileRepository;
import com.svi.training.tictactoe_springboot.repository.RoomRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Repository
public class FlatFileRoomRepository implements RoomRepository {

    private final Path root;
    private final RecordFileRepository files;

    public FlatFileRoomRepository(
            @Value("${tictactoe.data-dir}") String dataDirectory,
            RecordFileRepository files) {
        this.files = files;
        root = Path.of(dataDirectory).resolve("rooms");
    }

    private Path file(String id) {
        return root.resolve(id + ".txt");
    }

    @Override
    public synchronized void save(Room room) {
        String text = String.join("\n",
                room.hostPlayerId(),
                Objects.toString(room.guestPlayerId(), ""),
                Objects.toString(room.gameid(), ""),
                room.xPlayerId(),
                Objects.toString(room.readyPlayerId(), ""),
                Integer.toString(room.hostWins()),
                Integer.toString(room.guestWins()),
                Integer.toString(room.draws()));

        try {
            Files.createDirectories(root);
            Files.writeString(file(room.roomid()), text, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Could not save room", e);
        }
    }

    @Override
    public synchronized Optional<Room> findById(String id) {
        try {
            if (!Files.exists(file(id))) {
                return Optional.empty();
            }

            List<String> fields = Files.readAllLines(file(id), StandardCharsets.UTF_8);
            return fields.isEmpty()
                    ? Optional.empty()
                    : Optional.of(new Room(
                            id,
                            fields.get(0),
                            fields.size() > 1 && !fields.get(1).isBlank() ? fields.get(1) : null,
                            fields.size() > 2 && !fields.get(2).isBlank() ? fields.get(2) : null,
                            // Three-line rooms created before rematches always started with the host.
                            fields.size() > 3 ? fields.get(3) : fields.getFirst(),
                            fields.size() > 4 && !fields.get(4).isBlank() ? fields.get(4) : null,
                            fields.size() > 5 ? Integer.parseInt(fields.get(5)) : 0,
                            fields.size() > 6 ? Integer.parseInt(fields.get(6)) : 0,
                            fields.size() > 7 ? Integer.parseInt(fields.get(7)) : 0));
        } catch (IOException e) {
            throw new IllegalStateException("Could not read room", e);
        }
    }

    @Override
    public synchronized List<Room> findAll() {
        try {
            return files.ids(root, ".txt").stream()
                    .map(this::findById)
                    .flatMap(Optional::stream)
                    .toList();
        } catch (IOException e) {
            throw new IllegalStateException("Could not list rooms", e);
        }
    }

    @Override
    public synchronized Optional<Room> findByGameId(String gameid) {
        return findAll().stream().filter(room -> gameid.equals(room.gameid())).findFirst();
    }

    @Override
    public synchronized boolean isClosed(String gameid) {
        return Files.isRegularFile(root.resolve(gameid + ".closed"));
    }

    @Override
    public synchronized void close(Room room) {
        try {
            if (room.gameid() == null) {
                Files.deleteIfExists(file(room.roomid()));
            } else {
                // A departed room's game must never become an unrestricted standalone game.
                Files.move(file(room.roomid()), root.resolve(room.gameid() + ".closed"));
            }
        } catch (IOException e) {
            throw new IllegalStateException("Could not close room", e);
        }
    }
}
