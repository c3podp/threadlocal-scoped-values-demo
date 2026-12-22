package com.example.context;

/**
 * The bug: current user stored in a ThreadLocal, set for logged-in users,
 * never removed. With a thread pool, the next request on the same thread —
 * especially a guest, who never sets a user — inherits the previous user.
 */
public class LeakyRequestHandler {

    static final ThreadLocal<String> CURRENT_USER = new ThreadLocal<>();

    /** Simulates handling one request. {@code user == null} means guest. */
    public String handle(String user) {
        if (user != null) {
            CURRENT_USER.set(user);
        }
        // BUG: no CURRENT_USER.remove() when the request ends.
        return orderOwner();
    }

    private String orderOwner() {
        String user = CURRENT_USER.get();
        return user == null ? "guest" : user;
    }
}
