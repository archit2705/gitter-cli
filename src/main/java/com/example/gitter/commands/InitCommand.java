package com.example.gitter.commands;

import com.example.gitter.model.Branch;
import com.example.gitter.utils.JsonUtils;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Command implementation for initializing a new Gitter repository.
 * Creates the necessary directory structure and files for a new repository.
 */
@Component
public class InitCommand implements GitterCommand {

    private static final String GITTER_DIR = ".gitter";
    private static final String DEFAULT_BRANCH = "main";

    @Override
    public void execute(String[] args) throws Exception {
        Path currentDir = Paths.get(System.getProperty("user.dir"));
        Path gitterDir = currentDir.resolve(GITTER_DIR);

        // Check if .gitter directory already exists
        if (Files.exists(gitterDir)) {
            System.out.println("A Gitter repository already exists here in " + currentDir.toAbsolutePath() + ".");
            return;
        }

        try {
            // Create the main .gitter directory
            Files.createDirectories(gitterDir);

            // Create subdirectories
            createDirectoryStructure(gitterDir);

            // Create and initialize files
            initializeFiles(gitterDir);

            System.out.println("Initialized empty Gitter repository in " + currentDir.toAbsolutePath() + " on branch " + DEFAULT_BRANCH);

        } catch (IOException e) {
            throw new Exception("Failed to initialize Gitter repository in " + currentDir.toAbsolutePath() + ": " + e.getMessage(), e);
        }
    }

    /**
     * Creates the directory structure for the Gitter repository.
     *
     * @param gitterDir the main .gitter directory path
     * @throws IOException if directory creation fails
     */
    private void createDirectoryStructure(Path gitterDir) throws IOException {
        // Create subdirectories
        Files.createDirectories(gitterDir.resolve("blobs"));
        Files.createDirectories(gitterDir.resolve("commits"));
    }

    /**
     * Initializes the necessary files in the Gitter repository.
     *
     * @param gitterDir the main .gitter directory path
     * @throws IOException if file creation or writing fails
     */
    private void initializeFiles(Path gitterDir) throws IOException {
        // Initialize HEAD file with default branch
        Path headFile = gitterDir.resolve("HEAD");
        Files.writeString(headFile, DEFAULT_BRANCH);

        // Initialize branches file with default branch
        Path branchesFile = gitterDir.resolve("branches");
        List<Branch> initialBranches = new ArrayList<>();
        Branch defaultBranch = Branch.builder()
                .name(DEFAULT_BRANCH)
                .commitHash(null) // No commits yet
                .build();
        initialBranches.add(defaultBranch);
        JsonUtils.write(branchesFile, initialBranches);

        // Initialize index file with empty JSON array
        Path indexFile = gitterDir.resolve("index");
        Files.writeString(indexFile, "[]");

        // Create config file with default user and email
        Path configFile = gitterDir.resolve("config");
        String configJson = "{\n" +
                "  \"user\": \"user\",\n" +
                "  \"email\": \"user@example.com\"\n" +
                "}";
        Files.writeString(configFile, configJson);
    }

    @Override
    public String help() {
        return "Initialize a new Gitter repository in the current directory.\n" +
                "Usage: gitter init\n" +
                "This command creates a .gitter directory with the necessary structure:\n" +
                "  .gitter/\n" +
                "  ├── blobs/        # Object storage\n" +
                "  ├── commits/      # Commit objects\n" +
                "  ├── branches      # Branch references (JSON file)\n" +
                "  ├── HEAD          # Current branch reference\n" +
                "  ├── index         # Staging area (JSON file)\n" +
                "  └── config        # Repository configuration\n" +
                "\n" +
                "If a repository already exists, this command will not overwrite it.";
    }}
