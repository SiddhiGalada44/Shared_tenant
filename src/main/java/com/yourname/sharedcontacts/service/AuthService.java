package com.yourname.sharedcontacts.service;

import com.yourname.sharedcontacts.util.JwtUtil;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class AuthService {

    private final JwtUtil jwtUtil;
    
    // In-memory users for demo: username -> [password, role, tenantId]
    private static final Map<String, String[]> MOCK_USERS = new HashMap<>();
    
    static {
        MOCK_USERS.put("admin_a", new String[]{"pass123", "ROLE_ADMIN", "tenant-A"});
        MOCK_USERS.put("user_a", new String[]{"pass123", "ROLE_MEMBER", "tenant-A"});
        MOCK_USERS.put("admin_b", new String[]{"pass123", "ROLE_ADMIN", "tenant-B"});
    }

    public AuthService(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    public String login(String username, String password) {
        if (MOCK_USERS.containsKey(username)) {
            String[] userDetails = MOCK_USERS.get(username);
            if (userDetails[0].equals(password)) {
                return jwtUtil.generateToken(username, userDetails[1], userDetails[2]);
            }
        }
        throw new RuntimeException("Invalid username or password");
    }
}
