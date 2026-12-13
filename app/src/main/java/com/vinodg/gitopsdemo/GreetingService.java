package com.vinodg.gitopsdemo;

import org.springframework.stereotype.Service;

/**
 * Small piece of business logic kept separate from the HTTP layer so it can
 * be unit tested without starting a server.
 */
@Service
public class GreetingService {

    public static final String VERSION = "1.0.0";

    /**
     * Longest name reflected in a greeting. The name comes straight from
     * a query parameter, so without a cap a caller could make the API
     * echo arbitrarily large responses (and log lines).
     */
    static final int MAX_NAME_LENGTH = 100;

    public String greet(String name) {
        String safeName = (name == null || name.isBlank()) ? "World" : name.trim();
        if (safeName.length() > MAX_NAME_LENGTH) {
            safeName = safeName.substring(0, MAX_NAME_LENGTH);
        }
        return "Hello, " + safeName + "! Welcome to the GitOps demo.";
    }

    public String version() {
        return VERSION;
    }
}
