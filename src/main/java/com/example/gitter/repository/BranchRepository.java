package com.example.gitter.repository;

import com.example.gitter.model.Branch;
import com.example.gitter.utils.JsonUtils;
import com.fasterxml.jackson.core.type.TypeReference;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class BranchRepository {
    
    private static final Path BRANCHES_FILE = Paths.get(".gitter/branches");
    
    /**
     * Saves a single branch by appending to the existing branches list
     * 
     * @param branch The branch object to save
     * @param commitHash The commit hash (unused, kept for compatibility)
     * @throws IOException if saving fails
     */
    public void save(Branch branch) throws IOException {
        if (branch == null) {
            throw new IllegalArgumentException("Branch cannot be null");
        }
        
        // Fetch all the branches
        List<Branch> branches = loadAll();
        
        // Add new branch
        branches.add(branch);
        
        JsonUtils.write(BRANCHES_FILE, branches);
    }
    
    /**
     * Updates the commit hash for an existing branch
     * 
     * @param branchName The name of the branch
     * @param commitHash The new commit hash
     * @throws IOException if updating fails
     */
    public void updateBranchCommit(String branchName, String commitHash) throws IOException {
        List<Branch> branches = loadAll();
        
        Optional<Branch> branch = branches.stream()
                .filter(b -> b.getName().equals(branchName))
                .findFirst();
        
        if (branch.isEmpty()) {
            throw new IOException("Branch '" + branchName + "' not found in repository");
        }
        
        branch.get().setCommitHash(commitHash);
        JsonUtils.write(BRANCHES_FILE, branches);
    }
    
    /**
     * Gets the commit hash for a branch
     * 
     * @param branchName The name of the branch
     * @return The commit hash associated with the branch
     * @throws IOException if reading fails
     */
    public String getBranchCommit(String branchName) throws IOException {
        if (branchName == null || branchName.trim().isEmpty()) {
            throw new IllegalArgumentException("Branch name cannot be null or empty");
        }
        
        List<Branch> branches = loadAll();
        
        Optional<Branch> branch = branches.stream()
                .filter(b -> b.getName().equals(branchName.trim()))
                .findFirst();
        
        if (branch.isEmpty()) {
            throw new IOException("Branch '" + branchName + "' does not exist");
        }
        
        return branch.get().getCommitHash();
    }
    
    /**
     * Checks if a branch exists
     * 
     * @param branchName The name of the branch
     * @return true if branch exists, false otherwise
     * @throws IOException if reading fails
     */
    public boolean exists(String branchName) throws IOException {
        if (branchName == null || branchName.trim().isEmpty()) {
            return false;
        }
        
        return findByBranchName(branchName) != null;
    }
    
    /**
     * Finds a branch by its name
     * 
     * @param branchName The name of the branch
     * @return Branch object if found, null otherwise
     * @throws IOException if reading fails
     */
    public Branch findByBranchName(String branchName) throws IOException {
        List<Branch> branches = loadAll();
        return branches.stream()
                .filter(branch -> branch.getName().equals(branchName.trim()))
                .findFirst()
                .orElse(null);
    }
    
    /**
     * Loads all branches from the branches file
     * 
     * @return List of all branches
     * @throws IOException if loading fails
     */
    public List<Branch> loadAll() throws IOException {
        return JsonUtils.read(
                BRANCHES_FILE, new TypeReference<List<Branch>>() {}, new ArrayList<>()
        );
    }
}
