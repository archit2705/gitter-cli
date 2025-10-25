package com.example.gitter.repository;

import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Repository
public class HeadRepository {
    
    private static final Path HEAD_PATH = Paths.get(".gitter/HEAD");
    
    /**
     * Reads the current branch name from the HEAD file
     * 
     * @return The current branch name
     * @throws IOException if reading the HEAD file fails
     */
    public String getCurrentBranch() throws IOException {
        if (!Files.exists(HEAD_PATH)) {
            throw new IOException("HEAD file does not exist");
        }
        
        return Files.readString(HEAD_PATH).trim();
    }
    
    /**
     * Updates the current branch name in the HEAD file
     * 
     * @param branchName The branch name to set
     * @throws IOException if writing to the HEAD file fails
     */
    public void setCurrentBranch(String branchName) throws IOException {
        if (branchName == null || branchName.trim().isEmpty()) {
            throw new IllegalArgumentException("Branch name cannot be null or empty");
        }
        
        // Ensure .gitter directory exists
        Path gitterDir = HEAD_PATH.getParent();
        if (!Files.exists(gitterDir)) {
            Files.createDirectories(gitterDir);
        }
        
        Files.writeString(HEAD_PATH, branchName.trim());
    }
    
    /**
     * Checks if the HEAD file exists
     * 
     * @return true if HEAD file exists, false otherwise
     */
    public boolean exists() {
        return Files.exists(HEAD_PATH);
    }
}
