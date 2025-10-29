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
                // Skip files in excluded directories
                if (!isExcludedPath(file)) {
                    allFiles.add(file);
                }
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) throws IOException {
                // Skip excluded directories and their subdirectories
                if (isExcludedDirectory(dir)) {
                    return FileVisitResult.SKIP_SUBTREE;
                }
                return FileVisitResult.CONTINUE;
            }
        });
        
        return allFiles;
    }

    /**
     * Checks if a path should be excluded from tracking
     * 
     * @param path The path to check
     * @return true if the path should be excluded, false otherwise
     */
    public static boolean isExcludedPath(Path path) {
        String pathStr = path.toString();
        return pathStr.contains(GITTER_DIR) || 
               pathStr.contains("/target/") || 
               pathStr.contains("\\target\\") ||
               isHiddenPath(path);
    }

    /**
     * Checks if a directory should be excluded from tracking
     * 
     * @param dir The directory to check
     * @return true if the directory should be excluded, false otherwise
     */
    public static boolean isExcludedDirectory(Path dir) {
        if (dir.getFileName() == null) {
            return false;
        }
        
        String dirName = dir.getFileName().toString();
        return dirName.equals(GITTER_DIR) || 
               dirName.equals("target") || 
               isHiddenDirectory(dir);
    }

    /**
     * Checks if a path is hidden (starts with .)
     * 
     * @param path The path to check
     * @return true if the path is hidden, false otherwise
     */
    public static boolean isHiddenPath(Path path) {
        Path fileName = path.getFileName();
        if (fileName == null) {
            return false;
        }
        return fileName.toString().startsWith(".");
    }

    /**
     * Checks if a directory is hidden (starts with .)
     * 
     * @param dir The directory to check
     * @return true if the directory is hidden, false otherwise
     */
    public static boolean isHiddenDirectory(Path dir) {
        return isHiddenPath(dir);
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
