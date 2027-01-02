package com.vinodg.gitopsdemo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class GreetingServiceTest {

    private final GreetingService greetingService = new GreetingService();

    @Test
    void greetUsesProvidedName() {
        assertEquals("Hello, Vinod! Welcome to the GitOps demo.", greetingService.greet("Vinod"));
    }

    @Test
    void greetFallsBackToWorldForNull() {
        assertEquals("Hello, World! Welcome to the GitOps demo.", greetingService.greet(null));
    }

    @Test
    void greetFallsBackToWorldForBlank() {
        assertEquals("Hello, World! Welcome to the GitOps demo.", greetingService.greet("   "));
    }

    @Test
    void greetTrimsWhitespace() {
        assertEquals("Hello, Vinod! Welcome to the GitOps demo.", greetingService.greet("  Vinod  "));
    }

    @Test
    void greetCapsVeryLongNames() {
        String longName = "a".repeat(250);
        String greeting = greetingService.greet(longName);
        assertEquals("Hello, " + "a".repeat(100) + "! Welcome to the GitOps demo.", greeting);
    }

    @Test
    void greetCapDoesNotSplitSurrogatePair() {
        // 99 letters + an emoji (a surrogate pair) puts the high
        // surrogate exactly at the 100-char cap; it must be dropped
        // whole, not left as a lone surrogate.
        String greeting = greetingService.greet("a".repeat(99) + "\uD83D\uDE00xyz");
        assertEquals("Hello, " + "a".repeat(99) + "! Welcome to the GitOps demo.", greeting);
    }

    @Test
    void greetStripsControlCharacters() {
        // Newlines/escape codes in a reflected name would enable log
        // forging; they must not survive into the greeting.
        assertEquals("Hello, Vinod FAKE LOG LINE! Welcome to the GitOps demo.",
                greetingService.greet("Vinod\nFAKE LOG LINE"));
        assertEquals("Hello, World! Welcome to the GitOps demo.",
                greetingService.greet("\n\t\r"));
    }

    @Test
    void greetStripsBidiFormatCharacters() {
        // U+202E (right-to-left override) reflected into the page can
        // visually reorder the greeting; it must not survive.
        assertEquals("Hello, Vinod! Welcome to the GitOps demo.",
                greetingService.greet("Vin\u202Eod"));
    }

    @Test
    void greetCollapsesRepeatedInternalWhitespace() {
        assertEquals("Hello, Vinod G! Welcome to the GitOps demo.",
                greetingService.greet("  Vinod    G  "));
    }

    @Test
    void greetTreatsNonBreakingSpaceAsSpace() {
        // A name pasted from a web page often carries U+00A0 instead
        // of a plain space; Java's \s does not match it, so it must
        // be normalised explicitly or it survives into the greeting.
        assertEquals("Hello, Vinod G! Welcome to the GitOps demo.",
                greetingService.greet("Vinod\u00A0\u00A0G"));
    }

    @Test
    void greetTrimsNonBreakingSpacesAtTheEdges() {
        // String.trim() does not remove U+00A0, so a name copied with
        // non-breaking spaces around it must still greet cleanly,
        // without doubled spaces before the name or the "!".
        assertEquals("Hello, Vinod! Welcome to the GitOps demo.",
                greetingService.greet("\u00A0Vinod\u00A0"));
        assertEquals("Hello, World! Welcome to the GitOps demo.",
                greetingService.greet("\u00A0\u3000"));
    }

    @Test
    void greetKeepsJoinerCharactersInNames() {
        // U+200C (zero-width non-joiner) is part of correctly spelled
        // Persian/Arabic names and U+200D (zero-width joiner) holds
        // multi-person emoji together. Both are Unicode format
        // characters, but stripping them mangles real names, so they
        // survive while bidi overrides are still removed.
        assertEquals("Hello, \u0645\u06CC\u200C\u062E\u0648\u0627\u0647\u0645! Welcome to the GitOps demo.",
                greetingService.greet("\u0645\u06CC\u200C\u062E\u0648\u0627\u0647\u0645"));
        assertEquals("Hello, Vinod \u200D G! Welcome to the GitOps demo.",
                greetingService.greet("Vinod \u200D G"));
    }

    @Test
    void greetStripsUnpairedSurrogates() {
        // Half of a surrogate pair (a truncated emoji from a copied
        // query string) has no valid UTF-8 encoding and must not be
        // reflected; a whole pair (a real emoji) stays.
        assertEquals("Hello, Vinod! Welcome to the GitOps demo.",
                greetingService.greet("Vinod\uD83D"));
        assertEquals("Hello, Vinod! Welcome to the GitOps demo.",
                greetingService.greet("\uDC68Vinod"));
        assertEquals("Hello, Vinod \uD83D\uDC68! Welcome to the GitOps demo.",
                greetingService.greet("Vinod \uD83D\uDC68"));
    }

    @Test
    void greetTreatsLineAndParagraphSeparatorsAsSpace() {
        // U+2028/U+2029 break lines in logs and pages like a
        // newline, but Java's \s and \p{Cntrl} both miss them.
        assertEquals("Hello, Vinod G! Welcome to the GitOps demo.",
                greetingService.greet("Vinod\u2028G"));
        assertEquals("Hello, Vinod G! Welcome to the GitOps demo.",
                greetingService.greet("Vinod\u2029G"));
    }

    @Test
    void versionIsSet() {
        assertEquals("1.0.0", greetingService.version());
        assertTrue(GreetingService.VERSION.matches("\\d+\\.\\d+\\.\\d+"));
    }
}
