package com.example.context;

import org.junit.jupiter.api.Test;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * A single-thread executor deterministically reproduces thread-pool reuse:
 * every request runs on the same pooled thread, exactly like a servlet
 * container reusing a worker thread.
 */
class ContextLeakTest {

    @Test
    void leakyHandlerGuestInheritsPreviousUser() throws Exception {
        LeakyRequestHandler handler = new LeakyRequestHandler();
        try (ExecutorService pool = Executors.newSingleThreadExecutor()) {
            assertEquals("alice", pool.submit(() -> handler.handle("alice")).get());
            // Guest never sets a user — but the sticky note still says alice.
            assertEquals("alice", pool.submit(() -> handler.handle(null)).get(),
                    "BUG REPRODUCED: guest sees previous user's identity");
        }
    }

    @Test
    void fixedHandlerGuestStaysGuest() throws Exception {
        FixedRequestHandler handler = new FixedRequestHandler();
        try (ExecutorService pool = Executors.newSingleThreadExecutor()) {
            assertEquals("alice", pool.submit(() -> handler.handle("alice")).get());
            assertEquals("guest", pool.submit(() -> handler.handle(null)).get());
            assertEquals("bob", pool.submit(() -> handler.handle("bob")).get());
            assertEquals("guest", pool.submit(() -> handler.handle(null)).get());
        }
    }

    @Test
    void scopedHandlerGuestStaysGuestAndUnbindsAutomatically() throws Exception {
        ScopedRequestHandler handler = new ScopedRequestHandler();
        try (ExecutorService pool = Executors.newSingleThreadExecutor()) {
            assertEquals("alice", pool.submit(() -> handler.handle("alice")).get());
            assertEquals("guest", pool.submit(() -> handler.handle(null)).get());
            // No remove() exists — binding is gone once call() returns.
            assertFalse(pool.submit(ScopedRequestHandler::isBound).get());
        }
    }

    @Test
    void scopedValueIsImmutableWithinScope() {
        ScopedValue<String> user = ScopedValue.newInstance();
        String seen = ScopedValue.where(user, "alice").call(() ->
                // Rebinding creates a nested scope; outer binding is untouched.
                ScopedValue.where(user, "bob").call(user::get) + "/" + user.get());
        assertEquals("bob/alice", seen);
    }
}
