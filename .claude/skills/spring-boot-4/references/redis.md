# Redis (extracts)

Redis holds conversations, sessions and counters, without persistence (ADR 0003). It is not a cache here.

## Rate limiting
Use one Lua script that sets the counter and its expiry atomically. Separate INCR and EXPIRE calls can leave a
counter without TTL, which blocks the caller forever. This is a fixed window: bursts across expiry are possible.
Derive the key from the trusted principal and operation, never from arbitrary client input.
Test simultaneous requests, expiry, isolation and unavailable Redis against a real Redis.

## Failure policy when Redis is unavailable
| Usage | Policy |
|---|---|
| Session, authorization | Never grant access because Redis failed |
| Security rate limit | Fail closed |
| Deletion at the end of a conversation | Never ignore the failure: report it without content and retry; the TTL is the safety net |

## Gotchas
- A key without TTL.
- Java serialization: use JSON. Jackson 3 serializer is `GenericJacksonJsonRedisSerializer`, default typing off;
  prefer an explicit type over enabling default typing.
- Jackson 3 handles `java.time` natively: no `JavaTimeModule`. Customize through `JsonMapper`.
- Spring Session keys are `spring.session.data.redis.*` on Boot 4.
- Assuming Redis and the database commit atomically together: they do not.
