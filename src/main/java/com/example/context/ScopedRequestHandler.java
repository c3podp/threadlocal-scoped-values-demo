package com.example.context;

/**
 * Fix 2: Scoped Values (final in Java 25, JEP 506). The binding is immutable
 * and exists only for the dynamic extent of run()/call() — there is no
 * remove() to forget, so a pooled thread can never inherit a stale user.
 */
public class ScopedRequestHandler {

    private static final ScopedValue<String> CURRENT_USER = ScopedValue.newInstance();

    public String handle(String user) {
        if (user == null) {
            return orderOwner(); // guest: nothing bound
        }
        return ScopedValue.where(CURRENT_USER, user).call(this::orderOwner);
    }

    private String orderOwner() {
        return CURRENT_USER.orElse("guest");
    }

    /** Visible for tests: is a user bound on this thread right now? */
    static boolean isBound() {
        return CURRENT_USER.isBound();
    }
}
