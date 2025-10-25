package com.example.gitter.commands;

import com.example.gitter.model.Commit;
import com.example.gitter.service.CommitService;
import com.example.gitter.service.HeadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Command implementation for displaying commit history.
 * Similar to 'git log' command, shows commit history for the current branch.
 */
@Component
public class LogCommand implements GitterCommand {

    private static final String GITTER_DIR = ".gitter";
    private static final int DEFAULT_COMMIT_LIMIT = 10;

    @Autowired
    private HeadService headService;

    @Autowired
    private CommitService commitService;

    @Override
    public void execute(String[] args) throws Exception {
        // Check if we're in a gitter repository
        Path currentDir = Paths.get(System.getProperty("user.dir"));
        Path gitterDir = currentDir.resolve(GITTER_DIR);
        
        if (!Files.exists(gitterDir)) {
            throw new Exception("Not a gitter repository. Run 'gitter init' first.");
        }

        // Parse arguments for commit limit
        int commitLimit = DEFAULT_COMMIT_LIMIT;
        if (args.length > 0) {
            try {
                commitLimit = Integer.parseInt(args[0]);
                if (commitLimit <= 0) {
                    throw new Exception("Commit limit must be a positive number");
                }
            } catch (NumberFormatException e) {
                throw new Exception("Invalid commit limit: " + args[0] + ". Must be a positive number.");
            }
        }

        try {
            // Get current branch
            String currentBranch = headService.getCurrentBranch();
            
            // Get commits from commit service
            List<Commit> commits = commitService.getAllCommitsForBranch(currentBranch, commitLimit);
            
            if (commits.isEmpty()) {
                System.out.println("No commits found on branch '" + currentBranch + "'.");
                return;
            }

            // Display commit log
            System.out.println("Commit history for branch '" + currentBranch + "':");
            System.out.println();
            
            for (int i = 0; i < commits.size(); i++) {
                Commit commit = commits.get(i);
                displayCommit(commit, i + 1);
                if (i < commits.size() - 1) {
                    System.out.println();
                }
            }
            
        } catch (IOException e) {
            throw new Exception("Failed to read repository data: " + e.getMessage(), e);
        }
    }

    /**
     * Displays a single commit in a formatted way
     */
    private void displayCommit(Commit commit, int index) {
        // Commit hash (first 8 characters)
        String shortHash = commit.getHash() != null ? 
            commit.getHash().substring(0, Math.min(8, commit.getHash().length())) : "unknown";
        
        // Format timestamp
        String formattedTime = formatTimestamp(commit.getTimestamp());
        
        // Display commit information
        System.out.println("commit " + shortHash);
        System.out.println("Author: " + (commit.getAuthor() != null ? commit.getAuthor() : "Unknown"));
        System.out.println("Date: " + formattedTime);
        System.out.println();
        System.out.println("    " + (commit.getMessage() != null ? commit.getMessage() : "No message"));
        
        // Show file changes if available
        if (commit.getFiles() != null && !commit.getFiles().isEmpty()) {
            System.out.println();
            System.out.println("    Files changed:");
            commit.getFiles().forEach(file -> {
                String fileName = file.getFileName() != null ? file.getFileName() : "unknown";
                System.out.println("    - " + fileName);
            });
        }
    }

    /**
     * Formats timestamp for display
     */
    private String formatTimestamp(String timestamp) {
        if (timestamp == null || timestamp.trim().isEmpty()) {
            return "Unknown date";
        }
        
        try {
            // Parse ISO-8601 timestamp
            Instant instant = Instant.parse(timestamp);
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEE MMM dd HH:mm:ss yyyy");
            return instant.atZone(java.time.ZoneId.systemDefault()).format(formatter);
        } catch (Exception e) {
            // If parsing fails, return the original timestamp
            return timestamp;
        }
    }

    @Override
    public String help() {
        return "Display commit history for the current branch.\n" +
                "Usage: gitter log [limit]\n" +
                "\n" +
                "Arguments:\n" +
                "  limit    Maximum number of commits to display (default: 10)\n" +
                "\n" +
                "Examples:\n" +
                "  gitter log           # Show last 10 commits\n" +
                "  gitter log 5         # Show last 5 commits\n" +
                "  gitter log 20        # Show last 20 commits\n" +
                "\n" +
                "The command displays:\n" +
                "  - Commit hash (shortened)\n" +
                "  - Author\n" +
                "  - Date and time\n" +
                "  - Commit message\n" +
                "  - Files changed in the commit\n" +
                "\n" +
                "Commits are displayed in reverse chronological order (newest first).";
    }
}
