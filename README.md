# TicTacToe Spring Boot WS

Spring Boot 4 / Java 25 migration of the Java 8 TicTacToe WS. Data is stored in the directory configured by `tictactoe.data-dir` (default `./data`); set `TICTACTOE_DATA_DIR` to use another location. No database is required.

## Run

```powershell
$env:JAVA_HOME = 'C:\path\to\jdk-25'
.\mvnw.cmd spring-boot:run
```

Health check: `GET http://localhost:8080/actuator/health`.
The Postman collection is `postman/postman.json`.

## API

- `GET /v1/health`, `GET /v1/configs`
- `POST /v1/players/register`, `GET /v1/players`, `GET /v1/players/{playerid}/games?page=1&size=10`
- `POST /v1/games/save`, `GET /v1/games`, `GET /v1/games/{gameid}`
- `GET /v1/rooms`, `POST /v1/rooms`, `POST /v1/rooms/{roomid}/join`, `POST /v1/rooms/{roomid}/leave`

A move save validates alternating X/O turns, occupied cells, completed games, timestamps, and request fields. Room creation/join requires registered players. Errors use a consistent `{"msg":"..."}` response from centralized exception handling.

## Optional STOMP updates

Connect to /ws; subscribe to /topic/rooms for lobby changes and /topic/games/{gameid} for saved moves. The STOMP simple broker is enabled for the optional real-time bonus.

## Package structure

The project follows a layer-first layout like the trainer reference: top-level `controller`, `service`, `repository`, `mapper`, `entity`, `exception`, `config`, and `util` packages. DTOs are grouped by API direction and domain under `dto/request/{player,game,room}` and `dto/response/{player,game,room}`.
