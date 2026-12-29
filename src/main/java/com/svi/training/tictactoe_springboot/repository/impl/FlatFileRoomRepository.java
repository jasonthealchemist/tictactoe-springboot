package com.svi.training.tictactoe_springboot.repository.impl;

import com.svi.training.tictactoe_springboot.entity.Room;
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

    public FlatFileRoomRepository(@Value("${tictactoe.data-dir}") String dataDirectory) {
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
                Objects.toString(room.gameid(), ""));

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
                            fields.size() > 2 && !fields.get(2).isBlank() ? fields.get(2) : null));
        } catch (IOException e) {
            throw new IllegalStateException("Could not read room", e);
        }
    }

    @Override
    public synchronized List<Room> findAll() {
        if (!Files.isDirectory(root)) {
            return List.of();
        }

        try (var paths = Files.list(root)) {
            return paths.filter(Files::isRegularFile)
                    .map(p -> findById(p.getFileName().toString().replaceFirst("\\.txt$", "")).orElseThrow())
                    .toList();
        } catch (IOException e) {
            throw new IllegalStateException("Could not list rooms", e);
        }
    }

    @Override
    public synchronized void delete(String id) {
        try {
            Files.deleteIfExists(file(id));
        } catch (IOException e) {
            throw new IllegalStateException("Could not delete room", e);
        }
    }
}
