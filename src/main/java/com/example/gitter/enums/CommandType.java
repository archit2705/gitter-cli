package com.example.gitter.enums;

import com.example.gitter.commands.*;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum CommandType {

    INIT("init", new InitCommand()),
    ADD("add", new AddCommand()),
    COMMIT("commit", new CommitCommand()),
    STATUS("status", new StatusCommand()),
    LOG("log", new LogCommand()),
    CHECKOUT("checkout", new CheckoutCommand());

    private final String commandName;
    private final GitterCommand command;

    /**
     * Resolves a command string to the corresponding CommandType enum.
     *
     * @param commandName the command name to resolve
     * @return the corresponding CommandType, or null if not found
     */
    public static CommandType resolve(String commandName) {
        for (CommandType commandType : values()) {
            if (commandType.commandName.equals(commandName)) {
                return commandType;
            }
        }
        return null;
    }


    /**
     * Gets a comma-separated list of all available command names.
     *
     * @return string containing all available commands
     */
    public static String getAvailableCommands() {
        StringBuilder sb = new StringBuilder();
        CommandType[] commands = values();
        for (int i = 0; i < commands.length; i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(commands[i].commandName);
        }
        return sb.toString();
    }
}