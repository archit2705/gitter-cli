package com.example.gitter.service;

import com.example.gitter.model.Branch;
import com.example.gitter.model.Commit;
import com.example.gitter.model.StagedFile;
import com.example.gitter.repository.CommitRepository;
import com.example.gitter.utils.HashUtils;
import com.example.gitter.utils.JsonUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class CommitService {

    @Autowired
    private StagingService stagingService;

    @Autowired
    private CommitRepository commitRepository;

    @Autowired
    private HeadService headService;

    @Autowired
    private BranchService branchService;

    private static final String HARDCODED_AUTHOR = "User";

    /**
     * Creates a commit with staged files
     * 
     * @param commitAll Boolean flag - if false, checks if staged files exist
     * @param message Commit message (mandatory)
     * @throws IOException if fetching staged files or saving commit fails
     * @throws Exception if hashing fails
     * @throws IllegalStateException if commitAll is false and no staged files exist
     */
    public void commit(boolean commitAll, String message) throws IOException, Exception {
        if (message == null || message.trim().isEmpty()) {
            throw new IllegalArgumentException("Commit message is mandatory");
        }

        // If commitAll is true, stage all files first
        if (commitAll) {
            stagingService.stageAllFiles();
        }

        // Fetch staged files from staging service (after potentially staging all files)
        List<StagedFile> stagedFiles = stagingService.fetchFromIndex();

        // If commitAll is false, check if staged files exist
        if (!commitAll) {
            if (stagedFiles == null || stagedFiles.isEmpty()) {
                throw new IllegalStateException("No staged files found. Use commitAll=true to commit empty changes or stage files first.");
            }
        }

        // Get current branch from HEAD
        String currentBranch = headService.getCurrentBranch();
        
        // Get current commit ID as parent
        String parentCommitHash = null;
        try {
            parentCommitHash = branchService.getBranchCommit(currentBranch);
        } catch (IOException e) {
            // Branch doesn't exist or has no commit yet, parent will be null
            parentCommitHash = null;
        }

        // Create commit object
        Commit commit = Commit.builder()
                .files(stagedFiles)
                .message(message)
                .parent(parentCommitHash)
                .timestamp(Instant.now().toString())
                .author(HARDCODED_AUTHOR)
                .build();

        // Save commit via repository and get the computed hash
        String newCommitHash = HashUtils.computeSHA256(JsonUtils.toJsonBytes(commit));
        commit.setHash(newCommitHash);
        commitRepository.save(commit);
        
        try {
            // Update branch with the correct commit hash
            branchService.updateBranchCommit(currentBranch, newCommitHash);
        } finally {
            // Always clear the staging area, even if commit fails
            stagingService.clearStaging();
        }
    }
    
    /**
     * Gets all commits from the repository using recursive traversal
     * 
     * @param branchName The name of the branch
     * @param limit Maximum number of commits to return (default: 10)
     * @return List of all commits
     * @throws IOException if loading fails
     */
    public List<Commit> getAllCommitsForBranch(String branchName, Integer limit) throws IOException {
        List<Commit> allCommits = new ArrayList<>();
        
        // Get the specific branch
        Branch branch = branchService.findBranch(branchName);
        if (branch == null) {
            throw new IOException("Branch '" + branchName + "' not found");
        }
        
        // Get the commit hash for the specific branch
        String branchCommitHash = branch.getCommitHash();
        if (branchCommitHash == null) {
            // Branch exists but has no commits yet
            return allCommits;
        }
        
        // Traverse commits starting from this branch
        Set<String> visitedHashes = new HashSet<>();
        traverseCommitsRecursively(branchCommitHash, allCommits, visitedHashes);

        // Apply limit if specified
        if (limit != null && limit > 0) {
            return allCommits.stream()
                    .limit(limit)
                    .collect(java.util.stream.Collectors.toList());
        }
        
        
        return allCommits;
    }
    
    /**
     * Recursively traverses commits starting from a given commit hash
     * 
     * @param commitHash The starting commit hash
     * @param allCommits List to collect all commits
     * @param visitedHashes Set to track visited commit hashes (avoid duplicates)
     * @throws IOException if loading fails
     */
    private void traverseCommitsRecursively(String commitHash, List<Commit> allCommits, Set<String> visitedHashes) throws IOException {
        if (commitHash == null || commitHash.trim().isEmpty() || visitedHashes.contains(commitHash)) {
            return;
        }
        
        // Load the commit
        Commit commit = commitRepository.load(commitHash);
        if (commit == null) {
            return; // Commit doesn't exist, return
        }
        
        // Mark as visited
        visitedHashes.add(commitHash);
        
        // Add to the list
        allCommits.add(commit);
        
        // Recursively traverse parent commits
        String parentHash = commit.getParent();
        if (parentHash != null && !parentHash.trim().isEmpty()) {
            traverseCommitsRecursively(parentHash.trim(), allCommits, visitedHashes);
        }
    }
    
    /**
     * Gets a commit by its hash
     * 
     * @param hash The commit hash
     * @return Commit object if found, null otherwise
     * @throws IOException if loading fails
     */
    public Commit getCommitByHash(String hash) throws IOException {
        return commitRepository.load(hash);
    }
}
