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
        // U+202E, zero-width spaces): reflected into the page they can
        // visually reorder or hide text. The two joiners are kept:
        // U+200C (zero-width non-joiner) is part of correctly spelled
        // Persian/Arabic names, and U+200D (zero-width joiner) is what
        // holds multi-person emoji together — stripping either mangles
        // a real name instead of protecting the page.
        safeName = safeName.replaceAll("[\\p{Cf}&&[^\\u200C\\u200D]]+", "").trim();
        // Strip unpaired surrogates: a name carrying half of a
        // surrogate pair (a truncated emoji from a copied query
        // string, or a deliberately malformed one) has no valid
        // UTF-8 encoding, so reflecting it would put a replacement
        // character in the page/JSON and can break strict encoders
        // downstream. Whole pairs (real emoji) are untouched.
        safeName = safeName.replaceAll(
                "(?<![\\uD800-\\uDBFF])[\\uDC00-\\uDFFF]"
                        + "|[\\uD800-\\uDBFF](?![\\uDC00-\\uDFFF])", "").trim();
        // Collapse repeated internal whitespace ("Vinod   G" from a
        // copied query string) to single spaces, so the greeting and
        // any log line read cleanly. Java's \s does not match
        // non-breaking or other Unicode spaces (a name pasted from a
        // web page often carries U+00A0), so those are listed too.
        // Single spaces in real names are untouched.
        // U+2028/U+2029 (line/paragraph separators) are listed too:
        // they break lines in logs and pages like a newline, but
        // Java's \s and \p{Cntrl} both miss them.
        safeName = safeName.replaceAll("[\\s\\u00A0\\u2000-\\u200A\\u2028\\u2029\\u202F\\u205F\\u3000]+", " ").trim();
        // The trim matters at the edges: String.trim() does not remove
        // a leading/trailing non-breaking space, so without it the
        // collapse above would leave a plain space at each end and
        // the greeting would read "Hello,  Vinod !".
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
            // Trim again: the cut can land just after a space, and a
            // trailing space before the "!" reads as a typo.
            safeName = safeName.substring(0, end).trim();
        }
        return "Hello, " + safeName + "! Welcome to the GitOps demo.";
    }

    public String version() {
        return VERSION;
    }
}
