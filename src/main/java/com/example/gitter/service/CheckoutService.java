package com.example.gitter.service;

import com.example.gitter.model.Commit;
import com.example.gitter.model.StagedFile;
import com.example.gitter.repository.CommitRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
public class CheckoutService {
    
    @Autowired
    private BranchService branchService;
    
    @Autowired
    private HeadService headService;
    
    @Autowired
    private CommitRepository commitRepository;
    
    @Autowired
    private BlobService blobService;
    
    /**
     * Checks out to an existing branch
     * 
     * @param branchName The name of the branch to checkout
     * @throws IOException if checkout fails
     * @throws IllegalStateException if branch doesn't exist
     */
    public void checkoutBranch(String branchName) throws IOException {
        // Validate input
        if (branchName == null || branchName.trim().isEmpty()) {
            throw new IllegalArgumentException("Branch name cannot be null or empty");
        }
        
        String trimmedBranchName = branchName.trim();
        
        // Check if branch exists
        if (!branchService.branchExists(trimmedBranchName)) {
            throw new IllegalStateException("Branch '" + trimmedBranchName + "' does not exist");
        }
        
        // Get commit hash from branch
        String commitHash = branchService.getBranchCommit(trimmedBranchName);
        
        // Restore files from commit
        if (commitHash != null) {
            restoreFilesFromCommit(commitHash);
        }
        
        // Update HEAD to point to the new branch
        headService.setCurrentBranch(trimmedBranchName);
        
        System.out.println("Switched to branch '" + trimmedBranchName + "'");
    }
    
    /**
     * Creates a new branch and checks out to it
     * 
     * @param branchName The name of the new branch to create
     * @throws IOException if checkout fails
     * @throws IllegalStateException if branch already exists
     */
    public void checkoutNewBranch(String branchName) throws IOException {
        // Validate input
        if (branchName == null || branchName.trim().isEmpty()) {
            throw new IllegalArgumentException("Branch name cannot be null or empty");
        }
        
        String trimmedBranchName = branchName.trim();
        
        // Check if branch already exists
        if (branchService.branchExists(trimmedBranchName)) {
            throw new IllegalStateException("Branch '" + trimmedBranchName + "' already exists");
        }
        
        // Get current branch's commit hash to use as starting point
        String currentBranch = headService.getCurrentBranch();
        String currentCommitHash = null;
        
        try {
            currentCommitHash = branchService.getBranchCommit(currentBranch);
        } catch (IOException e) {
            // Current branch has no commits yet, new branch will start with null commit hash
            currentCommitHash = null;
        }
        
        // Create new branch with current commit hash
        branchService.save(trimmedBranchName, currentCommitHash);
        
        // Update HEAD to point to the new branch
        headService.setCurrentBranch(trimmedBranchName);
        
        System.out.println("Switched to new branch '" + trimmedBranchName + "'");
    }
    
    /**
     * Restores files from a commit to the working directory
     * 
     * @param commitHash The commit hash to restore from
     * @throws IOException if restoration fails
     */
    public void restoreFilesFromCommit(String commitHash) throws IOException {
        // Load commit
        Commit commit = commitRepository.load(commitHash);
        if (commit == null) {
            throw new IOException("Commit '" + commitHash + "' not found");
        }
        
        // Restore each file from the commit
        if (commit.getFiles() != null) {
            for (StagedFile stagedFile : commit.getFiles()) {
                restoreFile(stagedFile);
            }
        }
    }
    
    /**
     * Restores a single file from blob storage to working directory
     * 
     * @param stagedFile The staged file to restore
     * @throws IOException if restoration fails
     */
    private void restoreFile(StagedFile stagedFile) throws IOException {
        String fileName = stagedFile.getFileName();
        String blobHash = stagedFile.getBlobHash();
        
        // Get blob content
        byte[] content = blobService.getBlobContent(blobHash);
        
        // Write file to working directory
        Path filePath = Paths.get(fileName);
        
        // Ensure parent directories exist
        Path parentDir = filePath.getParent();
        if (parentDir != null && !Files.exists(parentDir)) {
            Files.createDirectories(parentDir);
        }
        
        Files.write(filePath, content);
    }
}
