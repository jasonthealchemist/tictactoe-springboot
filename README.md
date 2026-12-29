# Tic Tac Toe Web Service

The Java 8 Payara service now runs as a Spring Boot 4 application on Java 25.
The Maven wrapper builds an executable JAR with embedded Tomcat. No database or Payara server is required.

## Build and run

Use JDK 25 and run these commands in PowerShell from the project root.

```powershell
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

For a standalone build, run `.\mvnw.cmd package` followed by
`java -jar target/tictactoe-springboot-0.0.1-SNAPSHOT.jar`.

Open the [service page](http://localhost:8080/) to monitor lobby and board updates.
[Actuator health](http://localhost:8080/actuator/health) should report `UP`.

## Demo with Postman

1. Import [postman/postman.json](postman/postman.json). The collection uses `http://localhost:8080` by default.
2. Open the service page and wait for the lobby connection. Run the collection in order.
   The first registration generates fresh UUIDs and a timestamp for each run.
3. After joining a room, the collection stores `roomid` and `roomGame`. Watch the lobby open, fill,
   and close. An outsider's move fails. The host and guest each make a valid move.
4. The standalone games demonstrate X winning, O winning, a draw, invalid turns, an occupied cell,
   attempts to replace a player, and a rejected move after a win. Check the history and pagination assertions.
5. Restart the service with the same data directory. Repeat the final game details and player history
   requests using the saved IDs, or compare [all games](http://localhost:8080/v1/games) before and after restart.

## HTTP API

| Method | Path | Result |
| --- | --- | --- |
| GET | `/v1/health` | Service status |
| GET | `/v1/configs` | Absolute storage directory and startup time in epoch milliseconds |
| POST | `/v1/players/register` | Player profile, HTTP 201 |
| GET | `/v1/players` | Registered players |
| GET | `/v1/players/{playerid}/games?page=1&size=10` | Newest games first, game numbers, opponent, player result and metadata |
| POST | `/v1/games/save` | Append a legal move, HTTP 200 |
| GET | `/v1/games` | All game summaries with players, start time, move count and result |
| GET | `/v1/games/{gameid}` or `/v1/game/{gameid}` | Moves ordered by `datesave` |
| GET | `/v1/rooms` | Active rooms |
| POST | `/v1/rooms` | Create a room, HTTP 201 |
| POST | `/v1/rooms/{roomid}/join` | Join and obtain the shared game ID |
| POST | `/v1/rooms/{roomid}/leave` | Close the room and retain game history |

Use JSON request bodies. Registration takes `playerid` and `name`. Room operations take `playerid`.
IDs are UUIDs. Names are limited to 50 characters and cannot contain commas or line breaks.
Omitting `size` returns all player games. Page numbers begin at 1.

Example first move for a standalone game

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

X moves first. The first move of each symbol binds it to one player for the game.
For a room game, supply the game ID returned by the join request. Only the host and guest can play.
The service checks player IDs supplied by the client. It does not authenticate players.

### Compatibility

Existing clients can use `/tictactoe-ws/api/v1` or `/api/v1` in place of `/v1`.
These legacy routes return HTTP 200 on registration, allow a move without `playerName`,
and retain the old pagination defaults for malformed query parameters.
The current `/v1` routes require a move name and return HTTP 400 for invalid pagination.
Game integrity checks apply on every route.

## Storage and configuration

[application.properties](src/main/resources/application.properties) defines the settings.
Set `TICTACTOE_DATA_DIR` to choose a writable records directory. The default is `./data`.
The app reads and writes within that directory and does not search for external Payara installations.

- New records use the original layout. Player names live in `<playerid>.profile`,
  game IDs in `<playerid>.txt`, and five-field CSV moves in `<gameid>.txt`.
  The reader also accepts six-field rows with a player name and seven-field rows with a trailing room code.
- Existing Spring Boot files in `players/` and `games/` remain readable. Games in the earlier
  pipe-delimited format continue to use that format when a move is appended.
- Room files live in `rooms/`. A closed room with a game leaves a `.closed` record so that its ID
  cannot be reused to bypass membership checks after a restart.

Use one running application instance per data directory. Join and move synchronization is local to the JVM.
To try legacy storage, point the app at a separate working copy of the records.
The automated tests use temporary synthetic data.

## Request flow

Spring MVC controllers bind requests to DTOs. Jakarta validation checks request fields before the
controller calls a service interface. The `@Service` implementation enforces the rules and uses
repository interfaces for persistence. Only the `@Repository` implementations access files.
Mappers translate between stored models and API DTOs. Spring injects dependencies through constructors.

`@RestControllerAdvice` returns JSON errors with a `msg` field. Invalid input, missing resources,
unsupported methods, and unsupported media types return 400, 404, 405, and 415 respectively.

STOMP clients connect to `/ws`, subscribe to `/topic/rooms` for lobby snapshots, and use
`/topic/games/{gameid}` for saved moves. Set `TICTACTOE_CORS_ORIGINS` to a comma-separated
list of allowed frontend origins for both HTTP and WebSocket requests.
