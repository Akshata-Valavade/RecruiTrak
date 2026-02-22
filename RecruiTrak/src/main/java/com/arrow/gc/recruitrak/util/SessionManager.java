
package com.arrow.gc.recruitrak.util;

import java.util.HashMap;
import java.util.Map;

public class SessionManager {

    // Map to associate tokens with user details

    private static final Map<String, String> sessionTokens = new HashMap<>();

    public static void addSession(String token, String globalId) {
        sessionTokens.put(token, globalId);
    }

    public static String getUserByToken(String token) {
        return sessionTokens.get(token);
    }

    public static void removeSession(String token) {
        sessionTokens.remove(token);
    }
}
