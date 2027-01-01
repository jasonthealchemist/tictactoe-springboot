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
import java.util.UUID;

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

    private Path file(UUID id) {
        return root.resolve(id + ".txt");
    }

    @Override
    public synchronized void save(Room room) {
        String text = String.join("\n",
                room.hostPlayerId().toString(),
                Objects.toString(room.guestPlayerId(), ""),
                Objects.toString(room.gameid(), ""),
                room.xPlayerId().toString(),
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
    public synchronized Optional<Room> findById(UUID id) {
        try {
            if (!Files.exists(file(id))) {
                return Optional.empty();
            }

            List<String> fields = Files.readAllLines(file(id), StandardCharsets.UTF_8);
            return fields.isEmpty()
                    ? Optional.empty()
                    : Optional.of(new Room(
                            id,
                            UUID.fromString(fields.getFirst()),
                            optionalId(fields, 1),
                            optionalId(fields, 2),
                            // Three-line rooms created before rematches always started with the host.
                            UUID.fromString(fields.size() > 3 ? fields.get(3) : fields.getFirst()),
                            optionalId(fields, 4),
                            fields.size() > 5 ? Integer.parseInt(fields.get(5)) : 0,
                            fields.size() > 6 ? Integer.parseInt(fields.get(6)) : 0,
                            fields.size() > 7 ? Integer.parseInt(fields.get(7)) : 0));
        } catch (IOException e) {
            throw new IllegalStateException("Could not read room", e);
        }
    }

    private static UUID optionalId(List<String> fields, int index) {
        return fields.size() > index && !fields.get(index).isBlank()
                ? UUID.fromString(fields.get(index)) : null;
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
    public synchronized Optional<Room> findByGameId(UUID gameid) {
        return findAll().stream().filter(room -> gameid.equals(room.gameid())).findFirst();
    }

    @Override
    public synchronized boolean isClosed(UUID gameid) {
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
