# Entity-Relationship Diagram

## Diagram (Mermaid)

```mermaid
erDiagram
    USER ||--o| STUDENT_PROFILE : has
    USER ||--o{ USER_SKILL : lists
    SKILL ||--o{ USER_SKILL : "referenced by"
    USER ||--o{ COURSE_REQUEST : "sends as requester"
    USER ||--o{ COURSE_REQUEST : "receives as teacher"
    SKILL ||--o{ COURSE_REQUEST : "requested for"
    COURSE_REQUEST ||--o| SESSION : "scheduled into"
    SESSION ||--o{ CHAT_MESSAGE : "may relate to"
    USER ||--o{ CHAT_MESSAGE : "sends/receives"
    USER ||--o{ NOTIFICATION : receives
    SESSION ||--o{ RATING : "rated after"
    USER ||--o{ RATING : "rates/is rated"
    SESSION ||--o{ CERTIFICATE : "issued from"
    USER ||--o{ CERTIFICATE : "issued to"
    USER ||--o| LEADERBOARD : "has entry"
    USER ||--o{ AUDIT_LOG : "acts in"
    USER ||--o{ REFRESH_TOKEN : owns

    USER {
        bigint id PK
        varchar full_name
        varchar email UK
        varchar password
        varchar role
        boolean is_active
    }
    STUDENT_PROFILE {
        bigint id PK
        bigint user_id FK
        varchar college
        varchar department
        int total_points
    }
    SKILL {
        bigint id PK
        varchar name UK
        varchar category
    }
    USER_SKILL {
        bigint id PK
        bigint user_id FK
        bigint skill_id FK
        varchar type
        varchar proficiency_level
    }
    COURSE_REQUEST {
        bigint id PK
        bigint requester_id FK
        bigint teacher_id FK
        bigint skill_id FK
        varchar status
    }
    SESSION {
        bigint id PK
        bigint request_id FK
        datetime scheduled_at
        varchar status
    }
    CHAT_MESSAGE {
        bigint id PK
        bigint sender_id FK
        bigint receiver_id FK
        bigint session_id FK
    }
    NOTIFICATION {
        bigint id PK
        bigint user_id FK
        varchar type
        boolean is_read
    }
    RATING {
        bigint id PK
        bigint session_id FK
        bigint rater_id FK
        bigint ratee_id FK
        int score
    }
    CERTIFICATE {
        bigint id PK
        bigint user_id FK
        bigint session_id FK
        varchar certificate_code UK
    }
    LEADERBOARD {
        bigint id PK
        bigint user_id FK
        int points
        int rank_position
    }
    AUDIT_LOG {
        bigint id PK
        bigint user_id FK
        varchar action
    }
    REFRESH_TOKEN {
        bigint id PK
        bigint user_id FK
        varchar token UK
    }
```

## Notes

- `USER` → `STUDENT_PROFILE` is 1:1, created automatically at registration.
- `USER_SKILL` is the many-to-many join between `USER` and `SKILL`, disambiguated
  by `type` (`TEACH` / `LEARN`) — the same (user, skill) pair can appear twice,
  once per type, via a unique constraint on `(user_id, skill_id, type)`.
- `COURSE_REQUEST` has two FKs to `USER` (`requester_id`, `teacher_id`).
- `SESSION` is 1:1 with `COURSE_REQUEST` — one session per accepted request.
- `RATING` is unique per `(session_id, rater_id)` — each participant rates the
  other once per session.
- `LEADERBOARD` is a denormalized, periodically-recomputed cache of points/
  rank per user, kept separate from `STUDENT_PROFILE.total_points` for query
  performance on the rankings page.
