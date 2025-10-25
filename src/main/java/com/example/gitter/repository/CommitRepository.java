package com.example.gitter.repository;

import com.example.gitter.model.Commit;
import com.example.gitter.utils.HashUtils;
import com.example.gitter.utils.JsonUtils;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Repository
public class CommitRepository {
    
    private static final Path COMMITS_DIR = Paths.get(".gitter/commits");
    
    /**
     * Saves a commit to the repository
     * 
     * @param commit The commit to save
     * @throws IOException if saving fails
     * @throws Exception if hashing fails
     */
    public void save(Commit commit) throws IOException, Exception {
        // Ensure commits directory exists
        if (!Files.exists(COMMITS_DIR)) {
            Files.createDirectories(COMMITS_DIR);
        }
        
        // Convert commit to JSON bytes
        byte[] content = JsonUtils.toJsonBytes(commit);
        
        // Generate hash for the commit content
        String hash = HashUtils.computeSHA256(content);
        
        // Save commit with hash as filename
        Path commitFile = COMMITS_DIR.resolve(hash);
        Files.write(commitFile, content);
    }
    
    /**
     * Checks if a commit with the given hash exists
     * 
     * @param hash The commit hash to check
     * @return true if commit exists, false otherwise
     */
    public boolean exists(String hash) {
        Path commitFile = COMMITS_DIR.resolve(hash);
        return Files.exists(commitFile);
    }
    
    /**
     * Loads a commit by its hash
     * 
     * @param hash The commit hash
     * @return Commit object if found, null otherwise
     * @throws IOException if loading fails
     */
    public Commit load(String hash) throws IOException {
        Path commitFile = COMMITS_DIR.resolve(hash);
        if (!Files.exists(commitFile)) {
            return null;
        }
        
        byte[] content = Files.readAllBytes(commitFile);
        return JsonUtils.fromJsonBytes(content, Commit.class);
    }
}
