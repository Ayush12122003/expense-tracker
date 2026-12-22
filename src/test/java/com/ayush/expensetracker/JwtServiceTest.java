package com.ayush.expensetracker;

import com.ayush.expensetracker.entity.Role;
import com.ayush.expensetracker.entity.User;
import com.ayush.expensetracker.security.JwtService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private static final String SECRET = "bXktc3VwZXItc2VjcmV0LWtleS1mb3ItZXhwZW5zZS10cmFja2VyLTEyMw==";

    @Test
    void generatesAndValidatesToken() {
        JwtService jwt = new JwtService(SECRET, 60_000);
        User u = new User("Ayush", "ayush@test.com", "x", Role.USER);
        String token = jwt.generateToken(u);
        assertEquals("ayush@test.com", jwt.extractUsername(token));
        assertTrue(jwt.isValid(token, u));
    }

    @Test
    void rejectsExpiredToken() throws Exception {
        JwtService jwt = new JwtService(SECRET, -1000);
        User u = new User("Ayush", "ayush@test.com", "x", Role.USER);
        assertFalse(jwt.isValid(jwt.generateToken(u), u));
    }
}
