package com.example.gitter.service;

import com.example.gitter.model.Branch;
import com.example.gitter.repository.BranchRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;

@Service
public class BranchService {
    
    @Autowired
    private BranchRepository branchRepository;
    
    /**
     * Saves a single branch with validation and branch creation
     * 
     * @param branchName The name of the branch to create/save
     * @param commitHash The commit hash to associate with the branch (can be null)
     * @throws IOException if saving fails
     */
    public void save(String branchName, String commitHash) throws IOException {
        // Validate inputs
        if (branchName == null || branchName.trim().isEmpty()) {
            throw new IllegalArgumentException("Branch name cannot be null or empty");
        }
        
        // Check if branch already exists
        if (branchExists(branchName.trim())) {
            throw new IllegalStateException("Branch '" + branchName + "' already exists");
        }
        
        // Create branch object
        Branch branch = Branch.builder()
                .name(branchName.trim())
                .commitHash(commitHash != null ? commitHash.trim() : null)
                .build();
        
        // Save the branch
        branchRepository.save(branch);
    }
    
    /**
     * Updates the commit hash for an existing branch
     * 
     * @param branchName The name of the branch
     * @param commitHash The new commit hash
     * @throws IOException if updating fails
     */
    public void updateBranchCommit(String branchName, String commitHash) throws IOException {
        // Validate inputs
        if (branchName == null || branchName.trim().isEmpty()) {
            throw new IllegalArgumentException("Branch name cannot be null or empty");
        }
        if (commitHash == null || commitHash.trim().isEmpty()) {
            throw new IllegalArgumentException("Commit hash cannot be null or empty");
        }
        
        // Check if branch exists
        if (!branchExists(branchName.trim())) {
            throw new IllegalStateException("Branch '" + branchName + "' does not exist");
        }
        
        // Update the branch commit hash
        branchRepository.updateBranchCommit(branchName.trim(), commitHash.trim());
    }
    
    /**
     * Gets the commit hash for a branch
     * 
     * @param branchName The name of the branch
     * @return The commit hash associated with the branch
     * @throws IOException if reading fails
     */
    public String getBranchCommit(String branchName) throws IOException {
        return branchRepository.getBranchCommit(branchName);
    }
    
    /**
     * Checks if a branch exists
     * 
     * @param branchName The name of the branch
     * @return true if branch exists, false otherwise
     * @throws IOException if reading fails
     */
    public boolean branchExists(String branchName) throws IOException {
        return branchRepository.exists(branchName);
    }
    
    /**
     * Fetches all branches
     * 
     * @return List of all branches
     * @throws IOException if reading fails
     */
    public List<Branch> fetchAllBranches() throws IOException {
        return branchRepository.loadAll();
    }
    
    /**
     * Finds a branch by name
     * 
     * @param branchName The name of the branch
     * @return Branch object if found, null otherwise
     * @throws IOException if reading fails
     */
    public Branch findBranch(String branchName) throws IOException {
        return branchRepository.findByBranchName(branchName);
    }
}
