package com.example.context;

/**
 * Fix 1: same ThreadLocal, but remove() in a finally block so the pooled
 * thread carries nothing into the next request — even on exception.
 */
public class FixedRequestHandler {

    static final ThreadLocal<String> CURRENT_USER = new ThreadLocal<>();

    public String handle(String user) {
        try {
            if (user != null) {
                CURRENT_USER.set(user);
            }
            return orderOwner();
        } finally {
            CURRENT_USER.remove(); // non-negotiable, every time
        }
    }

    private String orderOwner() {
        String user = CURRENT_USER.get();
        return user == null ? "guest" : user;
    }
}
