package com.svi.training.tictactoe_springboot;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "server.address=127.0.0.1")
class TictactoeSpringbootApplicationTests {

    private static final String LEGACY = "/tictactoe-ws/api/v1";
    private static final String SAVE = "/v1/games/save";
    private static final String ROOMS = "/v1/rooms";
    private static final HttpClient CLIENT = HttpClient.newHttpClient();
    private static final ObjectMapper JSON = new ObjectMapper();

    @TempDir
    static Path data;

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("tictactoe.data-dir", () -> data.toString());
    }

    @LocalServerPort
    private int port;

    @Test
    void legacyAndModernRoutes() throws Exception {
        assertEquals("UP", get("/actuator/health").path("status").asString());
        assertEquals("UP", get("/v1/health").path("msg").asString());
        assertEquals("UP", get("/api/v1/health").path("msg").asString());
        assertEquals("UP", get(LEGACY + "/health").path("msg").asString());
        for (String prefix : List.of("/v1", "/api/v1", LEGACY)) {
            JsonNode config = get(prefix + "/configs");
            assertTrue(Long.parseLong(config.path("startupTime").asString()) > 0);
            assertEquals(data.toString(), config.path("gameHistoryPath").asString());
        }

        String player = id();
        String game = id();
        post(LEGACY + "/players/register", Map.of("playerid", player, "name", "Jason"), 200);
        var body = move(game, player, "X", 2);
        body.remove("playerName");
        post(SAVE, body, 400);
        post(LEGACY + "/games/save", body, 200);
        JsonNode moves = get(LEGACY + "/game/" + game).path("list");
        assertEquals("Jason", moves.get(0).path("playerName").asString());
        assertEquals(moves, get("/v1/games/" + game).path("list"));
        assertEquals(moves, get(LEGACY + "/games/" + game).path("list"));
        assertTrue(get(LEGACY + "/players").path("list").size() > 0);
    }

    @Test
    void clientErrorsUseJsonAndCorrectStatus() throws Exception {
        String player = register("Jason");
        String games = "/v1/players/" + player + "/games";
        check("GET", games + "?page=abc", "", "application/json", 400);
        check("GET", games + "?size=-1", "", "application/json", 400);
        check("GET", "/v1/missing", "", "application/json", 404);
        check("GET", "/v1/games/" + id(), "", "application/json", 404);
        check("POST", "/v1/games", "{}", "application/json", 405);
        check("POST", SAVE, "text", "text/plain", 415);
        check("POST", SAVE, "{", "application/json", 400);
        post("/v1/players/register", Map.of("playerid", id(), "name", "a,b"), 400);
        post("/v1/players/register", Map.of("playerid", id(), "name", "a\nb"), 400);

        var body = move(id(), player, "X", 0);
        body.remove("location");
        post(SAVE, body, 400);
        body.put("location", 9);
        post(SAVE, body, 400);
        body.put("location", 1);
        body.put("datesave", "2026-02-30 00:00:00");
        post(SAVE, body, 400);
        post(SAVE, move(id(), player, "Z", 0), 400);
        var numeric = move(id(), player, "X", 0);
        numeric.put("symbol", 0);
        post(SAVE, numeric, 400);
        var fractional = move(id(), player, "X", 0);
        fractional.put("location", 0.5);
        post(SAVE, fractional, 400);
        post(SAVE, move(player, player, "X", 1), 400);
    }

    @Test
    void playerIdentityAndOccupiedCellsAreEnforced() throws Exception {
        String x = register("Jason");
        String o = register("Maria");
        String game = id();
        post(SAVE, move(game, x, "O", 0), 400);
        post(SAVE, move(game, x, "X", 0), 200);
        post(SAVE, move(game, x, "O", 1), 400);
        post(SAVE, move(game, o, "O", 0), 400);
        post(SAVE, move(game, o, "O", 1), 200);
        post(SAVE, move(game, id(), "X", 2), 400);
        post(SAVE, move(game, o, "X", 2), 400);
        post(SAVE, move(game, x, "X", 2), 200);
        assertEquals(3, get("/v1/games/" + game).path("list").size());
    }

    @Test
    void resultsHistoryAndPagination() throws Exception {
        String x = register("Jason");
        String o = register("Maria");
        String win = play(x, o, 0, 3, 1, 4, 2);
        post(SAVE, move(win, o, "O", 8), 400);
        String loss = play(x, o, 0, 3, 1, 4, 8, 5);
        String draw = play(x, o, 0, 1, 2, 4, 3, 5, 7, 6, 8);

        String path = LEGACY + "/players/" + x + "/games";
        JsonNode list = get(path).path("list");
        assertEquals(3, list.size());
        assertEquals(list, get(path + "?page=abc&size=-1").path("list"));
        assertEquals("DRAW", list.get(0).path("result").asString());
        assertEquals(draw, list.get(0).path("gameid").asString());
        assertEquals(loss, list.get(1).path("gameid").asString());
        assertEquals("LOST TO Maria", list.get(1).path("result").asString());
        assertEquals("WIN VS Maria", list.get(2).path("result").asString());
        assertEquals("Maria", list.get(2).path("opponent").asString());
        assertEquals("Jason", list.get(2).path("playerX").asString());
        assertEquals("Maria", list.get(2).path("playerO").asString());

        JsonNode page = get(path + "?page=2&size=1");
        assertEquals(2, page.path("list").get(0).path("gameNumber").asInt());
        assertEquals(3, page.path("metadata").path("totalPages").asInt());
        assertEquals(0, get(path + "?page=2147483647&size=2").path("list").size());
        assertEquals(1, get(path + "?size=2147483647").path("metadata").path("totalPages").asInt());

        var results = new HashMap<String, String>();
        for (JsonNode summary : get(LEGACY + "/games").path("list")) {
            String game = summary.path("gameid").asString();
            results.put(game, summary.path("result").asString());
            if (win.equals(game)) {
                assertEquals(2, summary.path("players").size());
                assertEquals("Jason", summary.path("players").get(0).path("playerName").asString());
            }
        }
        assertEquals("X WON", results.get(win));
        assertEquals("O WON", results.get(loss));
        assertEquals("DRAW", results.get(draw));
    }

    @Test
    void onlyOneGuestCanJoinAndOnlyParticipantsCanPlay() throws Exception {
        String host = register("Host");
        String a = register("A");
        String b = register("B");
        String room = post(ROOMS, Map.of("playerid", host), 201).path("roomid").asString();
        String join = ROOMS + "/" + room + "/join";
        post(join, Map.of("playerid", host), 400);
        CyclicBarrier start = new CyclicBarrier(2);
        try (var pool = Executors.newVirtualThreadPerTaskExecutor()) {
            var first = pool.submit(() -> join(start, join, a));
            var second = pool.submit(() -> join(start, join, b));
            var responses = List.of(first.get(), second.get());
            assertEquals(List.of(200, 400), responses.stream().map(HttpResponse::statusCode).sorted().toList());
            var success = responses.stream().filter(r -> r.statusCode() == 200).findFirst().orElseThrow();
            JsonNode joined = JSON.readTree(success.body());
            String guest = joined.path("guestPlayerId").asString();
            String outsider = a.equals(guest) ? b : a;
            String game = joined.path("gameid").asString();

            post(SAVE, move(game, outsider, "X", 0), 400);
            post(SAVE, move(game, host, "X", 0), 200);
            post(SAVE, move(game, outsider, "O", 1), 400);
            post(SAVE, move(game, guest, "O", 1), 200);
            post(ROOMS + "/" + room + "/leave", Map.of("playerid", outsider), 400);
            post(ROOMS + "/" + room + "/leave", Map.of("playerid", host), 200);
            post(SAVE, move(game, host, "X", 2), 400);
            assertEquals(2, get("/v1/games/" + game).path("list").size());
        }
    }

    @Test
    void legacyProfilesIndexesAndAllThreeCsvFormats() throws Exception {
        String game = id();
        String x = id();
        String o = id();
        Files.writeString(data.resolve(x + ".profile"), "Jason\n");
        Files.writeString(data.resolve(x + ".txt"), game + "\n");
        Files.writeString(data.resolve(game + ".txt"),
                game + "," + x + ",X,0,2026-01-01 12:01:00\n"
                + game + "," + o + ",Maria,O,1,2026-01-01 12:00:00\n"
                + game + "," + x + ",Old name,X,2,2026-01-01 12:02:00,ROOM42\n"
                + "malformed\n");

        JsonNode moves = get("/v1/games/" + game).path("list");
        assertEquals(3, moves.size());
        assertEquals("Maria", moves.get(0).path("playerName").asString());
        assertEquals("Jason", moves.get(2).path("playerName").asString());
        JsonNode summary = get("/v1/players/" + x + "/games").path("list").get(0);
        assertEquals("2026-01-01 12:00:00", summary.path("datestart").asString());
        assertEquals("Maria", summary.path("opponent").asString());
    }

    @Test
    void appendingToLegacyFilesPreservesUnterminatedRows() throws Exception {
        String game = id();
        String x = register("Jason");
        String o = register("Maria");
        Files.writeString(data.resolve(game + ".txt"), game + "," + x + ",X,0,2026-01-01 09:00:00");
        Files.writeString(data.resolve(x + ".txt"), game);

        post(SAVE, move(game, o, "O", 1), 200);
        assertEquals(2, get("/v1/games/" + game).path("list").size());
        String next = play(x, o, 1);
        assertEquals(List.of(game, next), Files.readAllLines(data.resolve(x + ".txt")));
    }

    @Test
    void existingBootFilesRemainReadableAndPlayable() throws Exception {
        String game = id();
        String x = id();
        Path players = Files.createDirectories(data.resolve("players"));
        Path games = Files.createDirectories(data.resolve("games"));
        Files.writeString(players.resolve(x + ".txt"), "SmFzb24");
        Files.writeString(games.resolve(game + ".txt"), x + "|SmFzb24|X|0|2026-01-01 12:01:00\n");
        assertEquals("Jason", get("/v1/games/" + game).path("list").get(0).path("playerName").asString());
        assertEquals(1, get("/v1/players/" + x + "/games").path("list").size());
        post(SAVE, move(game, register("Maria"), "O", 2), 200);
        assertEquals(2, get("/v1/games/" + game).path("list").size());
    }

    @Test
    void reactRoomLifecycleAndHistory() throws Exception {
        String host = register("Host");
        String guest = register("Guest");
        var first = Map.of("playerid", host);
        var second = Map.of("playerid", guest);
        var room = post(ROOMS, first, 201);
        String code = room.path("code").asString();
        assertTrue(code.matches("[A-F0-9]{8}"));
        String path = ROOMS + "/" + code;
        String game = post(path.toLowerCase() + "/join", second, 200).path("gameid").asString();
        assertEquals(0, get(path).path("moves").size());
        String again = path + "/rematch";
        post(again, second, 400);
        String save = "/v1/game/save";
        post(save, move(game, guest, "X", 0), 400);
        for (int cell : List.of(0, 3, 1, 4, 2)) {
            boolean cross = cell < 3;
            var body = move(game, cross ? host : guest, cross ? "X" : "O", cell);
            body.remove("playerName");
            post(save, body, 200);
        }
        assertEquals(5, get("/v1/game/" + game).path("list").size());
        assertEquals(5, get(path).path("moves").size());
        post(again, Map.of("playerid", id()), 400);
        post(again, second, 200);
        assertEquals(game, post(again, second, 200).path("gameid").asString());
        assertEquals(guest, get(path).path("room").path("readyPlayerId").asString());
        var next = post(again, first, 200);
        String nextId = next.path("gameid").asString();
        assertFalse(game.equals(nextId));
        assertEquals(guest, next.path("xPlayerId").asString());
        assertEquals(1, next.path("hostWins").asInt());
        post(save, move(nextId, host, "X", 0), 400);
        post(save, move(nextId, guest, "X", 0), 200);
        post(path + "/leave", first, 200);
        check("GET", path, "", "application/json", 404);
        var history = get("/v1/player/" + guest + "/games").path("list");
        assertEquals(2, history.size());
        assertEquals(code, history.get(0).path("roomCode").asString());
        assertEquals(code, history.get(1).path("roomCode").asString());
    }

    @Test
    void storageFailureReturnsJson() throws Exception {
        String game = id();
        // A directory at the move file path prevents appending even on Windows.
        Files.createDirectory(data.resolve(game + ".txt"));
        post("/v1/game/save", move(game, register("Alice"), "X", 0), 500);
    }

    private String play(String x, String o, int... cells) throws Exception {
        String game = id();
        for (int i = 0; i < cells.length; i++) {
            boolean cross = i % 2 == 0;
            post(SAVE, move(game, cross ? x : o, cross ? "X" : "O", cells[i]), 200);
        }
        return game;
    }

    private String register(String name) throws Exception {
        String player = id();
        post("/v1/players/register", Map.of("playerid", player, "name", name), 201);
        return player;
    }

    private String id() {
        return UUID.randomUUID().toString();
    }

    private Map<String, Object> move(String game, String player, String symbol, int location) {
        return new HashMap<>(Map.of("gameid", game, "playerid", player, "symbol", symbol,
                "location", location, "playerName", "Submitted name", "datesave", "2026-01-01 10:00:00"));
    }

    private HttpResponse<String> join(CyclicBarrier start, String path, String player) throws Exception {
        start.await(5, TimeUnit.SECONDS);
        return send("POST", path, JSON.writeValueAsString(Map.of("playerid", player)), "application/json");
    }

    private JsonNode get(String path) throws Exception {
        return check("GET", path, "", "application/json", 200);
    }

    private JsonNode post(String path, Object body, int status) throws Exception {
        return check("POST", path, JSON.writeValueAsString(body), "application/json", status);
    }

    private JsonNode check(String method, String path, String body, String type, int status) throws Exception {
        var response = send(method, path, body, type);
        assertEquals(status, response.statusCode(), () -> method + " " + path + " " + response.body());
        JsonNode json = JSON.readTree(response.body());
        if (status >= 400) {
            assertFalse(json.path("msg").asString().isBlank());
        }
        return json;
    }

    private HttpResponse<String> send(String method, String path, String body, String type) throws Exception {
        var request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + path))
                .timeout(Duration.ofSeconds(10))
                .header("Content-Type", type)
                .method(method, HttpRequest.BodyPublishers.ofString(body))
                .build();
        return CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
    }
}
