package com.example.gitter.commands;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for AddCommand.
 * Note: Full integration tests require Spring Boot context.
 */
class AddCommandTest {

    @Test
    void testAddCommandStructure() {
        // Tests that AddCommand exists and has expected structure
        AddCommand addCommand = new AddCommand();
        
        // Verify the help method works
        String helpText = addCommand.help();
        assertTrue(helpText.contains("NAME"));
        assertTrue(helpText.contains("add"));
    }
}
