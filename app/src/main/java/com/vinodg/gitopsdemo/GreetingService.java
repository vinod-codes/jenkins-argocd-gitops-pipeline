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
        // Strip control characters (newlines, tabs, escape codes):
        // the name is reflected into the HTML page and can end up in
        // log lines, where raw control characters enable log forging
        // and terminal-escape tricks. Ordinary names never contain
        // them, so removing them changes nothing for real callers.
        safeName = safeName.replaceAll("\\p{Cntrl}+", " ").trim();
        // Also strip Unicode format characters (bidi overrides such as
        // U+202E, zero-width joiners/spaces): reflected into the page
        // they can visually reorder or hide text. Real names do not
        // need them.
        safeName = safeName.replaceAll("\\p{Cf}+", "").trim();
        // Collapse repeated internal whitespace ("Vinod   G" from a
        // copied query string) to single spaces, so the greeting and
        // any log line read cleanly. Single spaces in real names are
        // untouched.
        safeName = safeName.replaceAll("\\s+", " ");
        if (safeName.isBlank()) {
            safeName = "World";
        }
        if (safeName.length() > MAX_NAME_LENGTH) {
            // Do not split a surrogate pair (e.g. an emoji) at the cap:
            // a lone surrogate renders as a replacement character.
            int end = MAX_NAME_LENGTH;
            if (Character.isHighSurrogate(safeName.charAt(end - 1))) {
                end--;
            }
            safeName = safeName.substring(0, end);
        }
        return "Hello, " + safeName + "! Welcome to the GitOps demo.";
    }

    public String version() {
        return VERSION;
    }
}
