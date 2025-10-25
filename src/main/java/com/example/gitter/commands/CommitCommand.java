package com.example.gitter.commands;

import com.example.gitter.service.CommitService;
import com.example.gitter.service.StagingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Command implementation for creating commits.
 * Similar to 'git commit' command, creates commits with staged files or all files.
 */
@Component
public class CommitCommand implements GitterCommand {

    private static final String GITTER_DIR = ".gitter";

    @Autowired
    private CommitService commitService;

    @Autowired
    private StagingService stagingService;

    @Override
    public void execute(String[] args) throws Exception {
        // Parse command line arguments
        boolean commitAll = false;
        String message = null;

        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            if ("-a".equals(arg)) {
                commitAll = true;
            } else if ("-m".equals(arg)) {
                if (i + 1 >= args.length) {
                    throw new Exception("Error: -m flag requires a commit message");
                }
                message = args[i + 1];
                i++; // Skip the next argument as it's the message
            } else if (arg.startsWith("-m")) {
                // Handle -m"message" format
                message = arg.substring(2);
            } else {
                throw new Exception("Unknown argument: " + arg + ". Usage: gitter commit [-a] -m <message>");
            }
        }

        // Validate message
        if (message == null || message.trim().isEmpty()) {
            throw new Exception("Error: Commit message is required. Use -m flag to specify message.");
        }

        // Check if we're in a gitter repository
        Path currentDir = Paths.get(System.getProperty("user.dir"));
        Path gitterDir = currentDir.resolve(GITTER_DIR);
        
        if (!Files.exists(gitterDir)) {
            throw new Exception("Not a gitter repository. Run 'gitter init' first.");
        }

        // If commitAll is true, stage all files first
        if (commitAll) {
            int stagedCount = stagingService.stageAllFiles();
            if (stagedCount > 0) {
                System.out.println("Staged " + stagedCount + " file(s) for commit.");
            }
        }

        // Check if there are any changes to commit
        if (!hasChangesToCommit()) {
            throw new Exception("Error: No changes to commit. Working directory is clean.");
        }

        // Create the commit
        commitService.commit(commitAll, message.trim());
        
        System.out.println("Commit created successfully with message: \"" + message.trim() + "\"");
    }


    /**
     * Checks if there are any changes to commit
     */
    private boolean hasChangesToCommit() throws IOException {
        try {
            // Check if there are staged files
            var stagedFiles = stagingService.fetchFromIndex();
            return stagedFiles != null && !stagedFiles.isEmpty();
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public String help() {
        return "Create a commit with staged files or all files.\n" +
                "Usage: gitter commit [-a] -m <message>\n" +
                "\n" +
                "Options:\n" +
                "  -a        Stage all files in the current directory before committing\n" +
                "  -m <msg>  Specify the commit message (required)\n" +
                "\n" +
                "Examples:\n" +
                "  gitter commit -m \"Initial commit\"           # Commit staged files\n" +
                "  gitter commit -a -m \"Add all files\"         # Stage and commit all files\n" +
                "  gitter commit -m\"Quick message\"             # Alternative message format\n" +
                "\n" +
                "The commit message is mandatory and cannot be empty.\n" +
                "If no files are staged and -a is not used, the command will fail.\n" +
                "Use 'gitter add' to stage files before committing, or use -a to stage all files.";
    }
}
