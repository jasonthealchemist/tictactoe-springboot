# Tic Tac Toe (Spring Boot 4)

This project migrates the Java 8 Tic Tac Toe web service to **Spring Boot 4.0.8 and Java 25**.
Players can register, join rooms, save moves, and review game history. The service stores records in
flat files and runs as an executable JAR with embedded Tomcat.

## Build and run

Install **JDK 25** and use the included Maven wrapper. Run these commands in PowerShell from the project root.

```powershell
.\mvnw.cmd -version
.\mvnw.cmd package
java -jar target/tictactoe-springboot-0.0.1-SNAPSHOT.jar
```

Check that Maven reports Java 25. The `package` command builds the JAR. For development,
you can start the service directly with `.\mvnw.cmd spring-boot:run`.
Use the Postman collection below for the checks included in this repository.

Open [Actuator health](http://localhost:8080/actuator/health) and check that `status` is `UP`.
The application also exposes [GET /v1/health](http://localhost:8080/v1/health), which returns `{"msg":"UP"}`.

## Postman demonstration

Import [tictactoe_postman.json](src/main/resources/tictactoe_postman.json) into Postman. Keep the default `baseUrl` of
`http://localhost:8080`. Run the 61 requests in order so later requests can reuse the generated IDs.
Each run creates new player IDs. To keep sample games separate, set
`$env:TICTACTOE_DATA_DIR = './target/demo-data'` in a separate PowerShell window before starting the server.

| Requests | What to demonstrate | Expected result |
| --- | --- | --- |
| 1–18 | Register players, create and join a room, finish a round, request a rematch, then leave | The room changes from `OPEN` to `FULL`. A third player cannot join or play. |
| 19–21 | Check health and the History player list | Both health checks report `UP`. History lists the two participants and excludes the spectator. |
| 22–34 | Save moves, retrieve history, and try invalid requests | Valid moves return 200. Invalid moves return 400. Unknown players and games return 404. |
| 35–55 | Complete three games and attempt a move after a win | The summaries show `X WON`, `O WON`, and `DRAW`. The extra move returns 400. |
| 56–59 | Check pagination and compatibility routes | Page 2 shows `LOST TO Maria`. An invalid page returns 400. Legacy health and game details return 200. |
| 60–61 | Load React player history and game details | The first round still has five moves and its room code. |

**Verify persistence.** Copy a completed `gameid` from [GET /v1/games](http://localhost:8080/v1/games).
Call `GET /v1/games/{gameid}`, restart the application with the same data directory, and repeat
the lookup with that ID. The saved moves should match.

## REST API

Send POST requests with `Content-Type: application/json`. Room requests take a JSON object containing `playerid`.
Player history starts at page 1. Omit `size` to return all games.

| Method | Path | Success | Purpose |
| --- | --- | --- | --- |
| GET | `/actuator/health` | 200 | Check Spring Boot health |
| GET | `/v1/health` | 200 | Check the application |
| GET | `/v1/players?withGames=true` | 200 | List profiles with saved games, newest game first |
| POST | `/v1/players/register` | 201 | Register a player with `playerid` and `name` |
| GET | `/v1/players` | 200 | List registered players |
| GET | `/v1/players/{playerid}/games?page=1&size=10` | 200 | Get newest games first, with opponent, result, and page metadata |
| GET | `/v1/player/{playerid}/games` | 200 | React history. Omitting page size returns all games. |
| GET | `/v1/rooms/{roomid}` | 200 | Read a room and its moves by UUID or eight-character code, including an empty board |
| GET | `/v1/rooms` | 200 | List active rooms |
| POST | `/v1/rooms` | 201 | Create a room for a registered host |
| POST | `/v1/rooms/{roomid}/join` | 200 | Join as the guest and obtain the shared `gameid` |
| POST | `/v1/rooms/{roomid}/leave` | 200 | Close the room and retain game history |
| POST | `/v1/rooms/{roomid}/rematch` | 200 | Both players must agree. The first requester gets X. |
| POST | `/v1/game/save` | 200 | React sends gameid, playerid, symbol, location and datesave after registering the player |
| POST | `/v1/games/save` | 200 | Save one legal move |
| GET | `/v1/games` | 200 | List games, players, start times, move counts, and results |
| GET | `/v1/games/{gameid}` or `/v1/game/{gameid}` | 200 | Read moves in ascending `datesave` order |

### Save a move

Send this first move to `POST /v1/games/save` for a new standalone game.
For a room game, use the `gameid` returned when the guest joined. Only the host and guest can play.
The service checks player IDs supplied by the client but does not authenticate users.

```json
{
  "gameid": "e35f5f93-51f7-4854-af72-fccc6f13bb55",
  "playerid": "5a1c2f0e-8b7d-4c3a-9e6f-2d4b8a7c1e90",
  "playerName": "Jason",
  "symbol": "X",
  "location": 4,
  "datesave": "2026-01-01 10:00:00"
}
```

The first request returns **200** with `{"msg":"Record saved."}`. Send it again to demonstrate a
**400** response with `{"msg":"Record could not be saved."}`.

- Game and player IDs must be distinct UUIDs. Names must be nonblank, at most 50 characters,
  and free of commas and line breaks. Use a valid `yyyy-MM-dd HH:mm:ss` timestamp.
- X starts. Two players alternate, and each keeps the same symbol. Cells are numbered 0–8
  from the top left to the bottom right. Each cell can be used once.
- Three matching symbols in a row, column, or diagonal win. A full board without a winner is a draw.
  A completed game accepts no further moves.

### Error responses

Errors use a JSON object with a `msg` field.

| HTTP status | Example | Message |
| --- | --- | --- |
| 400 | Occupied cell or invalid page on `/v1` | `Record could not be saved.` |
| 404 | Unknown game ID | `Record not found.` |
| 405 | POST to `/v1/games` | `Method not allowed.` |
| 415 | Send a move as `text/plain` | `Unsupported media type.` |
| 500 | Unexpected server failure | `The server ran into an unexpected exception.` |

## Spring architecture

The [Maven build](pom.xml) manages the Web MVC, Validation, Actuator, and WebSocket starters.
Spring injects dependencies through constructors. The [Java packages][source] follow the layers below.

| Layer | What happens during `POST /v1/games/save` |
| --- | --- |
| Controller | [GameController][controller] uses `@RestController`, `@PostMapping`, and `@RequestBody` to receive a [SaveMoveRequest][request] DTO. |
| Validation | `@Validated` requires a name on the current route. The legacy route uses `@Valid`. Jakarta constraints such as `@NotBlank`, `@Pattern`, `@Min`, and `@Max` check the fields. |
| Service | The controller calls [GameService][service]. Its `@Service` implementation, [GameServiceImpl][impl], checks the timestamp, IDs, room membership, turn, and board state. |
| Mapper | [GameMapper][mapper] converts the request to a stored model and maps saved moves to response DTOs. Stored models stay inside the application. |
| Repository | The service saves the move through [GameRepository][repository] and updates the player's history. Only `@Repository` implementations such as [FlatFileGameRepository][files] access files. |
| Error handling | [GlobalExceptionHandler][errors] uses `@RestControllerAdvice` and `@ExceptionHandler` to set HTTP statuses and return JSON messages from [enums][enums]. |

For `GET /v1/games/{gameid}`, `@GetMapping` selects the handler and `@PathVariable` binds the game ID.
The [GameHistory][history] component uses `@Component` so Spring can inject it into both services
that read game history. It orders moves by timestamp and resolves player names.

## Configuration and migration

[application.properties](src/main/resources/application.properties) supplies the storage path and
allowed origins. Set environment variables before starting the service to override the defaults.

| Environment variable | Default | Purpose |
| --- | --- | --- |
| `TICTACTOE_DATA_DIR` | `./data` | Writable directory for players, games, history indexes, and rooms |
| `TICTACTOE_CORS_ORIGINS` | `http://localhost:5500,http://127.0.0.1:5500` | Allowed browser origins for HTTP and WebSocket |

Spring MVC and `jakarta.*` validation replace the original JAX-RS and `javax.*` APIs.
For the original player, health and game endpoints, existing clients can use `/tictactoe-ws/api/v1` or `/api/v1` in place of `/v1`.
These legacy routes return 200 on registration, accept moves without `playerName`, and use the
original defaults for malformed pagination parameters.

The application no longer serves `/configs` under any prefix. Actuator health hides disk details
so the server's local paths stay private.

Player, game and room IDs use Java `UUID` values. JSON and files store them in the usual
hyphenated format. A room lookup also accepts an eight-character code.
Saving a new name with the same player ID keeps the player's history. Separate IDs can share a name.

Player profiles use `<playerid>.profile`, history indexes use `<playerid>.txt`, and moves use
`<gameid>.txt`. The reader supports five-, six-, and seven-field Payara rows and the earlier
Spring Boot `players/` and `games/` folders. Rooms live in `rooms/`. A room move includes its code in column seven so history can group
rounds even after the room closes. Rematches keep the room and scores and start a new game ID. Use a working copy of legacy
records and run one application instance per directory.

## WebSocket updates

[WebSocketConfig][ws] uses `@Configuration` and `@EnableWebSocketMessageBroker` to register
the STOMP endpoint at `/ws`. Subscribe to `/topic/rooms` for the lobby and
`/topic/games/{gameid}` for saved moves. The React lobby loads `GET /v1/rooms` and uses
room broadcasts to show **Join** for open rooms and **Watch** for full rooms.
Players can also enter a room code. The board reads
`GET /v1/rooms/{roomid}` after a notification. Only the two registered participants can play
using their IDs. A spectator reads the same board without joining. Player IDs identify players
for this training project and provide no login or authentication.

[source]: src/main/java/com/svi/training/tictactoe_springboot/
[controller]: src/main/java/com/svi/training/tictactoe_springboot/controller/GameController.java
[request]: src/main/java/com/svi/training/tictactoe_springboot/dto/request/game/SaveMoveRequest.java
[service]: src/main/java/com/svi/training/tictactoe_springboot/service/GameService.java
[impl]: src/main/java/com/svi/training/tictactoe_springboot/service/impl/GameServiceImpl.java
[mapper]: src/main/java/com/svi/training/tictactoe_springboot/mapper/GameMapper.java
[repository]: src/main/java/com/svi/training/tictactoe_springboot/repository/GameRepository.java
[files]: src/main/java/com/svi/training/tictactoe_springboot/repository/impl/FlatFileGameRepository.java
[errors]: src/main/java/com/svi/training/tictactoe_springboot/exception/GlobalExceptionHandler.java
[enums]: src/main/java/com/svi/training/tictactoe_springboot/enums
[history]: src/main/java/com/svi/training/tictactoe_springboot/service/impl/GameHistory.java
[ws]: src/main/java/com/svi/training/tictactoe_springboot/config/WebSocketConfig.java
