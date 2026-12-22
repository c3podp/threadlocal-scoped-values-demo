# ThreadLocal Leaks and Scoped Values — Demo

Companion demo for the Bite-Size Java series: how a forgotten
`ThreadLocal.remove()` leaks one user's identity to the next request on a
pooled thread, and two fixes — `remove()` in `finally`, and Scoped Values
(final in Java 25, [JEP 506](https://openjdk.org/jeps/506)).

## What's inside

| Class | Pattern |
|---|---|
| `LeakyRequestHandler` | `ThreadLocal.set()` without `remove()` — guest inherits previous user |
| `FixedRequestHandler` | Same `ThreadLocal`, `remove()` in `finally` |
| `ScopedRequestHandler` | `ScopedValue.where(...).call(...)` — immutable, auto-unbound, no `remove()` to forget |

Tests use a single-thread executor to deterministically reproduce servlet
container thread-pool reuse: Alice's request, then a guest request on the
same pooled thread.

## Run

Requires JDK 25 (Scoped Values are final there; preview in 21–24).

```bash
./gradlew test
```

## Key points

- ThreadLocal is thread-safe by design; the danger is lifecycle — pooled
  threads outlive requests, and state set without cleanup bleeds across them.
- Guests/error paths that never `set()` are where leaks surface; logged-in
  users overwrite the stale value and mask the bug.
- Scoped Values bind an immutable value for the dynamic extent of one call;
  the binding disappears when the call returns. JEP 506 does not deprecate
  ThreadLocal — it replaces the request-context pattern.
