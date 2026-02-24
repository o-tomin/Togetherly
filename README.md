# Togetherly

A real-time messaging service backend built with **Kotlin**, **Spring Boot**, and **Clean Architecture** (Hexagonal / Ports & Adapters). Supports 1-to-1 and group chats, text and media messages, read receipts, online presence, and real-time delivery via WebSocket.

---

## Tech Stack

| Technology | Version | Purpose |
|---|---|---|
| Kotlin | 2.1.10 | Primary language |
| Spring Boot | 3.4.3 | Application framework |
| Spring Data JPA | — | Database access |
| Spring WebSocket | — | Real-time messaging (STOMP over SockJS) |
| Spring Security | — | Authentication & authorization |
| Kotlinx Coroutines | 1.10.1 | Asynchronous processing |
| Jackson Kotlin | — | JSON serialization |
| H2 | — | In-memory database (dev) |
| PostgreSQL | — | Production database |
| Gradle | 9.2.0 | Build system |
| JUnit 5 | — | Testing framework |

---

## Architecture

The project follows **Hexagonal Architecture** (Ports & Adapters) with strict dependency rules:

```
┌──────────────────────────────────────────────────────────────┐
│                     Presentation Layer                       │
│         REST Controllers  ·  WebSocket Controllers           │
│         Request/Response DTOs  ·  API Mappers                │
├──────────────────────────────────────────────────────────────┤
│                     Application Layer                        │
│      Use Cases (Inbound Ports)  ·  Service Implementations   │
│      Command/Result DTOs  ·  Outbound Ports                  │
├──────────────────────────────────────────────────────────────┤
│                       Domain Layer                           │
│   Entities  ·  Value Objects  ·  Domain Events  ·  Exceptions│
│   Repository Interfaces  ·  Domain Service Interfaces        │
├──────────────────────────────────────────────────────────────┤
│                    Infrastructure Layer                       │
│    JPA Entities & Repos  ·  Persistence Mappers & Adapters   │
│    WebSocket Config  ·  Security  ·  External Adapters       │
└──────────────────────────────────────────────────────────────┘
```

**Dependency rule:** Inner layers never depend on outer layers. The domain layer has zero framework dependencies — it is pure Kotlin.

---

## Project Structure

The project is split into **5 Gradle modules** that enforce layer boundaries at compile time:

```
Togetherly/
├── settings.gradle.kts                      # Module includes
├── build.gradle.kts                         # Shared Kotlin/JVM config
│
├── domain/                                  # No framework dependencies
│   └── src/main/kotlin/org/togetherly/domain/
│       ├── model/
│       │   ├── user/                        # User, UserId, UserStatus
│       │   ├── chat/                        # Chat, ChatId, ChatType, ChatMember, MemberRole
│       │   └── message/                     # Message, MessageId, MessageContent, MessageStatus,
│       │                                    #   MediaType, ReadReceipt
│       ├── port/outbound/                   # Repository & infrastructure port interfaces
│       ├── service/                         # Domain service interfaces
│       ├── event/                           # Domain events (sealed interface)
│       └── exception/                       # Domain exceptions (sealed class)
│
├── application/                             # Depends on: domain
│   └── src/main/kotlin/org/togetherly/application/
│       ├── dto/                             # Command & result data classes
│       │   ├── user/
│       │   ├── chat/
│       │   └── message/
│       ├── port/
│       │   ├── inbound/                     # Use case interfaces
│       │   │   ├── user/                    # Register, GetProfile, UpdateStatus
│       │   │   ├── chat/                    # CreateDirect, CreateGroup, AddMember,
│       │   │   │                            #   RemoveMember, GetUserChats, GetChatDetails
│       │   │   └── message/                 # SendMessage, GetChatMessages,
│       │   │                                #   MarkDelivered, MarkRead
│       │   └── outbound/                    # EventPublisherPort, ClockPort
│       └── service/                         # Use case implementations (@Service)
│           ├── user/
│           ├── chat/
│           └── message/
│
├── presentation/                            # Depends on: application, domain
│   └── src/main/kotlin/org/togetherly/presentation/
│       ├── rest/
│       │   ├── controller/                  # UserController, ChatController, MessageController
│       │   ├── dto/request/                 # API request bodies
│       │   ├── dto/response/                # API response bodies
│       │   ├── mapper/                      # Request/Response ↔ Application DTO mappers
│       │   └── advice/                      # GlobalExceptionHandler
│       └── websocket/
│           ├── controller/                  # STOMP message handlers
│           └── dto/                         # WebSocket payloads
│
├── infrastructure/                          # Depends on: domain, application
│   └── src/main/kotlin/org/togetherly/infrastructure/
│       ├── persistence/
│       │   ├── entity/                      # JPA entities
│       │   ├── repository/                  # Spring Data JpaRepository interfaces
│       │   ├── mapper/                      # Domain ↔ JPA entity mappers
│       │   └── adapter/                     # Repository port implementations
│       ├── websocket/
│       │   ├── config/                      # STOMP/WebSocket configuration
│       │   ├── handler/                     # Event listeners → WebSocket broadcast
│       │   └── interceptor/                 # JWT auth for STOMP connections
│       ├── security/                        # SecurityConfig, JWT filter & provider
│       ├── adapter/                         # External service stubs (media, notifications,
│       │                                    #   presence, event publisher, clock)
│       └── config/                          # Jackson, CORS configuration
│
└── app/                                     # Depends on: all modules
    └── src/main/
        ├── kotlin/org/togetherly/
        │   └── TogetherlyApplication.kt     # Spring Boot entry point
        └── resources/                       # application.yml, profiles
```

### Module Dependencies

| Module | Depends On | Key Libraries |
|---|---|---|
| `domain` | — | Pure Kotlin (no framework dependencies) |
| `application` | `domain` | Spring Context, Kotlinx Coroutines |
| `presentation` | `application`, `domain` | Spring Web, WebSocket, Validation, Security |
| `infrastructure` | `domain`, `application` | Spring Data JPA, Security, WebSocket, Jackson |
| `app` | all modules | Spring Boot (produces bootable JAR) |

---

## Domain Model

### User

| Field | Type | Description |
|---|---|---|
| `id` | `UserId` (UUID) | Unique identifier |
| `username` | `String` | Unique username (3–30 chars) |
| `displayName` | `String` | Display name (1–50 chars) |
| `avatarUrl` | `String?` | Profile picture URL |
| `status` | `UserStatus` | `ONLINE`, `OFFLINE`, or `AWAY` |
| `lastSeenAt` | `Instant?` | Last activity timestamp |
| `createdAt` | `Instant` | Registration timestamp |

### Chat

| Field | Type | Description |
|---|---|---|
| `id` | `ChatId` (UUID) | Unique identifier |
| `type` | `ChatType` | `DIRECT` or `GROUP` |
| `name` | `String?` | Group name (null for direct chats) |
| `avatarUrl` | `String?` | Group avatar (null for direct chats) |
| `members` | `List<ChatMember>` | Chat participants with roles |
| `createdBy` | `UserId` | Creator's ID |
| `createdAt` | `Instant` | Creation timestamp |

**ChatMember** contains `userId`, `chatId`, `role` (`OWNER` / `ADMIN` / `MEMBER`), and `joinedAt`.

### Message

| Field | Type | Description |
|---|---|---|
| `id` | `MessageId` (UUID) | Unique identifier |
| `chatId` | `ChatId` | Target chat |
| `senderId` | `UserId` | Sender |
| `content` | `MessageContent` | Text or Media (sealed class) |
| `status` | `MessageStatus` | `SENT`, `DELIVERED`, or `READ` |
| `sentAt` | `Instant` | When sent |
| `deliveredAt` | `Instant?` | When delivered |
| `readReceipts` | `List<ReadReceipt>` | Per-user read confirmations |

**MessageContent** is a sealed class:
- `Text(body: String)` — plain text message
- `Media(mediaType, url, fileName, fileSizeBytes, caption?)` — media attachment (`IMAGE`, `VIDEO`, `AUDIO`, `DOCUMENT`)

### Domain Events

All events implement `DomainEvent` with an `occurredAt: Instant` field:

| Event | Payload |
|---|---|
| `ChatCreatedEvent` | chatId, chatType, createdBy |
| `MemberJoinedChatEvent` | chatId, userId |
| `MemberLeftChatEvent` | chatId, userId |
| `MessageSentEvent` | messageId, chatId, senderId |
| `MessageDeliveredEvent` | messageId, recipientId |
| `MessageReadEvent` | messageId, readerId |
| `UserStatusChangedEvent` | userId, newStatus |

Events are published through `EventPublisherPort` (backed by Spring's `ApplicationEventPublisher`) and consumed by WebSocket handlers for real-time broadcast.

---

## REST API

All endpoints except `/api/auth/**` and `/ws/**` require a JWT token in the `Authorization: Bearer <token>` header.

### Users

| Method | Path | Description | Request Body | Response |
|---|---|---|---|---|
| `POST` | `/api/users` | Register a new user | `{ "username": "...", "displayName": "..." }` | `201` UserResponse |
| `GET` | `/api/users/{userId}` | Get user profile | — | `200` UserResponse |

**UserResponse:**
```json
{
  "id": "uuid",
  "username": "john",
  "displayName": "John Doe",
  "avatarUrl": null,
  "status": "OFFLINE",
  "lastSeenAt": null
}
```

### Chats

| Method | Path | Description | Request Body | Response |
|---|---|---|---|---|
| `POST` | `/api/chats/direct/{otherUserId}` | Create 1-to-1 chat | — | `201` ChatResponse |
| `POST` | `/api/chats/group` | Create group chat | `{ "name": "...", "initialMemberIds": [...] }` | `201` ChatResponse |
| `GET` | `/api/chats` | List authenticated user's chats | — | `200` List\<ChatResponse\> |
| `GET` | `/api/chats/{chatId}` | Get chat details with members | — | `200` ChatDetailResponse |
| `POST` | `/api/chats/{chatId}/members` | Add member (admin only) | `{ "userId": "..." }` | `204` |
| `DELETE` | `/api/chats/{chatId}/members/{memberId}` | Remove member (admin only) | — | `204` |

**ChatResponse:**
```json
{
  "id": "uuid",
  "type": "GROUP",
  "name": "Project Team",
  "avatarUrl": null,
  "memberCount": 5,
  "createdAt": "2026-02-22T10:00:00Z"
}
```

**ChatDetailResponse:**
```json
{
  "id": "uuid",
  "type": "GROUP",
  "name": "Project Team",
  "avatarUrl": null,
  "members": [
    {
      "userId": "uuid",
      "displayName": "John",
      "role": "OWNER",
      "joinedAt": "2026-02-22T10:00:00Z"
    }
  ],
  "createdAt": "2026-02-22T10:00:00Z"
}
```

### Messages

| Method | Path | Description | Request Body | Response |
|---|---|---|---|---|
| `POST` | `/api/chats/{chatId}/messages` | Send a message | SendMessageRequest | `201` MessageResponse |
| `GET` | `/api/chats/{chatId}/messages?limit=50&before={messageId}` | List messages (cursor pagination) | — | `200` List\<MessageResponse\> |
| `PATCH` | `/api/chats/{chatId}/messages/{messageId}/delivered` | Mark as delivered | — | `204` |
| `PATCH` | `/api/chats/{chatId}/messages/{messageId}/read` | Mark as read | — | `204` |

**SendMessageRequest** (text):
```json
{ "textBody": "Hello!" }
```

**SendMessageRequest** (media):
```json
{
  "mediaUrl": "https://...",
  "mediaType": "IMAGE",
  "fileName": "photo.jpg",
  "fileSizeBytes": 204800,
  "caption": "Check this out"
}
```

**MessageResponse:**
```json
{
  "id": "uuid",
  "chatId": "uuid",
  "senderId": "uuid",
  "contentType": "TEXT",
  "textBody": "Hello!",
  "mediaType": null,
  "mediaUrl": null,
  "fileName": null,
  "caption": null,
  "status": "SENT",
  "sentAt": "2026-02-22T10:05:00Z",
  "deliveredAt": null,
  "readByCount": 0
}
```

### Error Responses

All errors return a consistent format:

```json
{
  "status": 404,
  "error": "Not Found",
  "message": "User not found: <id>",
  "timestamp": "2026-02-22T10:00:00Z"
}
```

| HTTP Status | Domain Exceptions |
|---|---|
| `400 Bad Request` | InvalidMessageContent, MessageTooLong, FileTooLarge, InvalidGroupName |
| `403 Forbidden` | NotChatMember, InsufficientChatPermission, CannotRemoveChatOwner |
| `404 Not Found` | UserNotFound, ChatNotFound, MessageNotFound |
| `409 Conflict` | UsernameAlreadyExists, DirectChatAlreadyExists |

---

## WebSocket API

### Connection

Connect via STOMP over SockJS at `/ws`:

```
ws://localhost:8080/ws
```

Include the JWT token in the STOMP CONNECT frame headers:

```
Authorization: Bearer <token>
```

### STOMP Broker Destinations

**Subscribe to receive real-time updates:**

| Destination | Payload | Description |
|---|---|---|
| `/topic/chat/{chatId}/messages` | `{ messageId, senderId }` | New message in chat |
| `/topic/message/{messageId}/status` | `{ status, recipientId/readerId }` | Delivery/read status update |
| `/topic/presence/{userId}` | `{ userId, status }` | User online status change |

### Send Messages via WebSocket

All destinations are prefixed with `/app`:

| Destination | Payload | Description |
|---|---|---|
| `/app/chat/{chatId}/send` | `{ textBody?, mediaUrl?, mediaType?, ... }` | Send a message |
| `/app/message/{messageId}/delivered` | — | Mark message as delivered |
| `/app/message/{messageId}/read` | — | Mark message as read |
| `/app/presence/update` | `"ONLINE"` / `"OFFLINE"` / `"AWAY"` | Update presence status |

---

## Getting Started

### Prerequisites

- **JDK 17+** (e.g., Amazon Corretto, Eclipse Temurin)
- **Gradle 9.2+** (included via wrapper)
- **PostgreSQL** (production only — H2 is used for development)

### Run in Development Mode

```bash
./gradlew :app:bootRun
```

The application starts on `http://localhost:8080` with:
- **H2 in-memory database** (auto-creates schema)
- **H2 Console** at `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:togetherly`, user: `sa`, no password)
- **WebSocket endpoint** at `ws://localhost:8080/ws`
- **Debug logging** enabled

### Build

```bash
./gradlew build
```

### Run Tests

```bash
./gradlew test
```

### Production Configuration

Set the following environment variables:

| Variable | Description |
|---|---|
| `DB_USERNAME` | PostgreSQL username |
| `DB_PASSWORD` | PostgreSQL password |

Activate the `prod` profile:

```bash
java -jar app/build/libs/app-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod
```

This connects to `jdbc:postgresql://localhost:5432/togetherly` and uses `validate` DDL mode (schema must exist).

---

## Key Design Decisions

### Type-Safe IDs

`UserId`, `ChatId`, and `MessageId` are Kotlin `@JvmInline value class` wrappers around `UUID`. This provides compile-time safety at zero runtime cost — you cannot accidentally pass a `ChatId` where a `UserId` is expected.

### Sealed Classes

- **`MessageContent`** — guarantees exhaustive `when` matching. Adding a new content type (e.g., `Location`) forces all branches to be updated at compile time.
- **`DomainException`** — closed hierarchy of all domain errors, mapped to HTTP status codes by `GlobalExceptionHandler`.
- **`DomainEvent`** — sealed interface for all domain events with a guaranteed `occurredAt` timestamp.

### Separate Domain and JPA Entities

Domain entities (`User`, `Chat`, `Message`) are pure Kotlin data classes with no JPA annotations. Infrastructure JPA entities (`UserJpaEntity`, etc.) are separate classes with `@Entity` annotations. Mappers bridge between them. This means the domain layer can be tested without any database.

### Coroutines with Blocking JPA

Repository port interfaces use `suspend` functions. The adapters bridge to blocking JPA calls via `withContext(Dispatchers.IO)`. When migrating to R2DBC or another reactive driver, only the adapter layer changes.

### Event-Driven WebSocket

Application services publish domain events via `EventPublisherPort` → `SpringEventPublisherAdapter` → Spring `ApplicationEventPublisher`. Infrastructure `@EventListener` methods in `ChatWebSocketHandler` and `PresenceWebSocketHandler` consume events and broadcast to WebSocket subscribers via `SimpMessagingTemplate`. This fully decouples the application layer from WebSocket concerns.

### Stub Implementations

The following are stub implementations ready to be replaced:

| Component | Stub Behavior | Production Replacement |
|---|---|---|
| `JwtTokenProvider` | Prefixed string tokens | Real JWT library (e.g., jjwt, nimbus-jose) |
| `MediaStorageAdapter` | Returns fake URLs | AWS S3, MinIO, or cloud storage SDK |
| `NotificationAdapter` | Logs to console | Firebase Cloud Messaging, APNs |
| `UserPresenceAdapter` | In-memory `ConcurrentHashMap` | Redis |

---

## Database Schema

Auto-generated by Hibernate in dev mode (`ddl-auto: create-drop`). Tables:

| Table | Primary Key | Key Columns |
|---|---|---|
| `users` | `id` (UUID) | username (unique), displayName, status, lastSeenAt, createdAt |
| `chats` | `id` (UUID) | type, name, avatarUrl, createdBy, createdAt |
| `chat_members` | `id` (BIGINT, auto) | userId, chat_id (FK), role, joinedAt |
| `messages` | `id` (UUID) | chatId, senderId, contentType, textBody, mediaType, mediaUrl, fileName, fileSizeBytes, caption, status, sentAt, deliveredAt |
| `read_receipts` | `id` (BIGINT, auto) | messageId, userId (unique together), readAt |
