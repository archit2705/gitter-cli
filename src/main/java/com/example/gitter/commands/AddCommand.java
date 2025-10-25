package com.example.gitter.commands;

import com.example.gitter.service.StagingService;
import com.example.gitter.utils.FileUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.*;
import java.util.regex.Pattern;

/**
 * Command implementation for adding files to the staging area.
 * Similar to 'git add' command, stages files for commit.
 */
@Component
public class AddCommand implements GitterCommand {

    private static final String GITTER_DIR = ".gitter";

    @Autowired
    private StagingService stagingService;

    @Override
    public void execute(String[] args) throws Exception {
        // Check if we're in a gitter repository
        Path currentDir = Paths.get(System.getProperty("user.dir"));
        Path gitterDir = currentDir.resolve(GITTER_DIR);
        
        if (!Files.exists(gitterDir)) {
            throw new Exception("Not a gitter repository. Run 'gitter init' first.");
        }

        if (args.length == 0) {
            throw new Exception("No files specified. Usage: gitter add <files...>");
        }

        // Resolve target files based on arguments
        Set<Path> targetFiles = resolveTargetFiles(currentDir, args);
        
        if (targetFiles.isEmpty()) {
            System.out.println("No changes added to staging.");
            return;
        }

        // Convert paths to relative strings for staging service
        List<String> filePaths = targetFiles.stream()
                .map(file -> currentDir.relativize(file).toString().replace("\\", "/"))
                .collect(java.util.stream.Collectors.toList());

        // Stage the files
        int stagedCount = stagingService.stageFiles(filePaths);

        // Print summary
        if (stagedCount > 0) {
            System.out.println("Added " + stagedCount + " file(s) to staging area.");
        } else {
            System.out.println("No changes added to staging.");
        }
    }

    /**
     * Resolves target files based on command arguments.
     */
    private Set<Path> resolveTargetFiles(Path currentDir, String[] args) throws IOException {
        Set<Path> targetFiles = new HashSet<>();
        
        for (String arg : args) {
            if (".".equals(arg)) {
                // Add all files recursively (except .gitter/)
                targetFiles.addAll(FileUtils.getAllWorkingFiles(currentDir));
            } else if (arg.contains("*") || arg.contains("?")) {
                // Handle wildcard patterns
                addFilesByPattern(currentDir, arg, targetFiles);
            } else {
                // Direct file path
                Path filePath = currentDir.resolve(arg);
                if (Files.exists(filePath) && Files.isRegularFile(filePath)) {
                    targetFiles.add(filePath);
                }
            }
        }
        
        return targetFiles;
    }

    /**
     * Adds files matching a wildcard pattern.
     */
    private void addFilesByPattern(Path rootDir, String pattern, Set<Path> targetFiles) throws IOException {
        // Convert glob pattern to regex
        String regex = pattern.replace(".", "\\.")
                             .replace("*", ".*")
                             .replace("?", ".");
        
        Pattern compiledPattern = Pattern.compile(regex);
        
        Files.walkFileTree(rootDir, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                String fileName = file.getFileName().toString();
                if (compiledPattern.matcher(fileName).matches() && 
                    !FileUtils.isGitterPath(file)) {
                    targetFiles.add(file);
                }
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) throws IOException {
                if (FileUtils.isGitterDirectory(dir)) {
                    return FileVisitResult.SKIP_SUBTREE;
                }
                return FileVisitResult.CONTINUE;
            }
        });
    }

    @Override
    public String help() {
        return "Add files to the staging area.\n" +
                "Usage: gitter add <files...>\n" +
                "\n" +
                "Arguments:\n" +
                "  .              Add all files in the current directory and subdirectories\n" +
                "  <file>         Add a specific file\n" +
                "  <pattern>      Add files matching a wildcard pattern (e.g., *.py, *.java)\n" +
                "\n" +
                "Examples:\n" +
                "  gitter add .                    # Add all files\n" +
                "  gitter add src/Main.java        # Add specific file\n" +
                "  gitter add *.py                 # Add all Python files\n" +
                "  gitter add src/*.java *.md      # Add Java files in src/ and all Markdown files\n" +
                "\n" +
                "The command computes SHA-256 hashes of file contents and stores them as blobs.\n" +
                "Files that haven't changed since the last staging are skipped silently.\n" +
                "The .gitter directory is ignored.";
    }
}