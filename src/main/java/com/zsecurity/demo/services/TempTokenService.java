package com.zsecurity.demo.services;

import org.springframework.stereotype.Service;
import java.util.concurrent.ConcurrentHashMap;
import java.util.UUID;

@Service
public class TempTokenService {

    // Map<token, expiryTimestamp>
    private final ConcurrentHashMap<String, Long> tokens = new ConcurrentHashMap<>();

    // Create token valid for 45 seconds
    public String createTempToken(String userId) {
        String token = UUID.randomUUID().toString();
        long expiry = System.currentTimeMillis() + 45 * 1000; // 45 sec
        tokens.put(token, expiry);
        return token;
    }

    // Verify token and delete it (one-time use)
    public boolean verifyAndDeleteToken(String token) {
        Long expiry = tokens.get(token);
        if (expiry == null || System.currentTimeMillis() > expiry) {
            tokens.remove(token);
            return false;
        }
        tokens.remove(token);
        return true;
    }
}
