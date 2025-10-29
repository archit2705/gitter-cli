package com.example.gitter;

import com.example.gitter.enums.CommandType;
import com.example.gitter.commands.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class App implements CommandLineRunner{

    @Autowired
    private InitCommand initCommand;
    
    @Autowired
    private AddCommand addCommand;
    
    @Autowired
    private CommitCommand commitCommand;
    
    @Autowired
    private StatusCommand statusCommand;
    
    @Autowired
    private LogCommand logCommand;
    
    @Autowired
    private CheckoutCommand checkoutCommand;
    public static void main(String[] args) {
        SpringApplication.run(App.class, args);
    }

    @Override
    public void run(String... args) {
        // No command provided
        if (args.length < 2) {
            printUsageMessage();
            System.exit(0);
            return;
        }

        // Extract command name
        String commandName = args[1];
        CommandType commandType = CommandType.resolve(commandName);

        if (commandType == null) {
            System.out.println("Unknown command: " + commandName);
            System.out.println("Use 'gitter help' for usage information.");
            System.exit(1);
            return;
        }

        try {
            // Execute the resolved command using Spring-managed instances
            GitterCommand command = getCommandInstance(commandType);
            String[] commandArgs = new String[args.length - 2];
            System.arraycopy(args, 2, commandArgs, 0, args.length - 2);
            command.execute(commandArgs);
        } catch (Exception e) {
            System.out.println("Error executing command: " + e.getMessage());
            System.exit(1);
        }

        // Exit after command execution
        System.exit(0);
    }

    private GitterCommand getCommandInstance(CommandType commandType) {
        switch (commandType) {
            case INIT:
                return initCommand;
            case ADD:
                return addCommand;
            case COMMIT:
                return commitCommand;
            case STATUS:
                return statusCommand;
            case LOG:
                return logCommand;
            case CHECKOUT:
                return checkoutCommand;
            default:
                throw new IllegalArgumentException("Unknown command type: " + commandType);
        }
    }

    private void printUsageMessage() {
        System.out.println("Gitter - A Git-like CLI tool\n");
        System.out.println("Usage: gitter <command> [args]\n");
        System.out.println("Available commands:");
        for (CommandType commandType : CommandType.values()) {
            System.out.println("  " + commandType.getCommandName() + " - " + getCommandDescription(commandType));
        }
        System.out.println("\nUse 'gitter help' for more information about a specific command.");
    }

    private String getCommandDescription(CommandType commandType) {
        switch (commandType) {
            case INIT:
                return "Initialize a new Gitter repository";
            case ADD:
                return "Add files to the staging area";
            case COMMIT:
                return "Create a commit with staged files";
            case STATUS:
                return "Show the current state of the working directory";
            case LOG:
                return "Display commit history";
            case CHECKOUT:
                return "Switch to a branch or create a new branch";
            default:
                return "No description available";
        }
    }
}
