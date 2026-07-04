package com.example.spms.service;

import com.example.spms.model.UserSession;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TokenService {
    private final SecureRandom secureRandom = new SecureRandom();
    private final Map<String, UserSession> sessions = new ConcurrentHashMap<>();

    public UserSession createSession(Map<String, Object> user) {
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        UserSession session = new UserSession(token, user);
        sessions.put(token, session);
        return session;
    }

    public UserSession getSession(String token) {
        return sessions.get(token);
    }

    public void remove(String token) {
        if (token != null) {
            sessions.remove(token);
        }
    }
}
