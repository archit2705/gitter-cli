package com.example.gitter.commands;

public interface GitterCommand {
    /**
     * Executes the command with the provided arguments.
     *
     * @param args the command line arguments passed to this command
     * @throws Exception if an error occurs during command execution
     */
    void execute(String[] args) throws Exception;

    /**
     * Returns help text describing how to use this command.
     *
     * @return a string containing usage information and examples
     */
    String help();

}
