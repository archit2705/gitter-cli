package com.example.gitter.commands;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for InitCommand.
 * Note: Full integration tests require Spring Boot context.
 */
class InitCommandTest {

    @Test
    void testInitCommandStructure() {
        // Tests that InitCommand exists and has expected structure
        InitCommand initCommand = new InitCommand();
        
        // Verify the help method works
        String helpText = initCommand.help();
        assertTrue(helpText.contains("NAME"));
        assertTrue(helpText.contains("init"));
    }
}

