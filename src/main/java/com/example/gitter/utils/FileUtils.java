package com.example.gitter.utils;

import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.HashSet;
import java.util.Set;

/**
 * Utility class for common file operations in the gitter repository.
 */
public class FileUtils {
    
    private static final String GITTER_DIR = ".gitter";

    /**
     * Gets all files in the working directory (excluding .gitter/)
     * 
     * @param currentDir The current working directory
     * @return Set of all file paths in the working directory
     * @throws IOException if file traversal fails
     */
    public static Set<Path> getAllWorkingFiles(Path currentDir) throws IOException {
        Set<Path> allFiles = new HashSet<>();
        
        Files.walkFileTree(currentDir, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                // Skip .gitter directory
                if (!file.toString().contains(GITTER_DIR)) {
                    allFiles.add(file);
                }
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) throws IOException {
                // Skip .gitter directory
                if (dir.getFileName().toString().equals(GITTER_DIR)) {
                    return FileVisitResult.SKIP_SUBTREE;
                }
                return FileVisitResult.CONTINUE;
            }
        });
        
        return allFiles;
    }

    /**
     * Checks if a path is within the .gitter directory
     * 
     * @param path The path to check
     * @return true if the path is within .gitter directory, false otherwise
     */
    public static boolean isGitterPath(Path path) {
        return path.toString().contains(GITTER_DIR);
    }

    /**
     * Checks if a directory is the .gitter directory
     * 
     * @param dir The directory to check
     * @return true if the directory is .gitter, false otherwise
     */
    public static boolean isGitterDirectory(Path dir) {
        return dir.getFileName() != null && dir.getFileName().toString().equals(GITTER_DIR);
    }
}
