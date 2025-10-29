package com.example.gitter.service;

import com.example.gitter.model.Commit;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class ResetService {
    
    @Autowired
    private BranchService branchService;
    
    @Autowired
    private HeadService headService;
    
    @Autowired
    private CommitService commitService;
    
    @Autowired
    private CheckoutService checkoutService;
    
    private static final Pattern HEAD_PATTERN = Pattern.compile("HEAD~([0-9]+)");
    
    /**
     * Resets the current branch using HEAD~<int> format
     * 
     * @param headReference The HEAD reference (e.g., "HEAD~1", "HEAD~2")
     * @throws IOException if reset fails
     * @throws IllegalStateException if not enough commits exist
     */
    public void reset(String headReference) throws IOException {
        // Validate input
        if (headReference == null || headReference.trim().isEmpty()) {
            throw new IllegalArgumentException("HEAD reference cannot be null or empty");
        }
        
        String trimmedReference = headReference.trim();
        
        // Parse HEAD~<int> format
        Matcher matcher = HEAD_PATTERN.matcher(trimmedReference);
        if (!matcher.matches()) {
            throw new IllegalArgumentException("Invalid HEAD reference format. Expected HEAD~<int> (e.g., HEAD~1)");
        }
        
        int steps = Integer.parseInt(matcher.group(1));
        if (steps <= 0) {
            throw new IllegalArgumentException("Steps must be greater than 0");
        }
        
        // Get current branch from HEAD
        String currentBranch = headService.getCurrentBranch();
        
        // Get all commits and find the target commit
        String targetCommitHash = findTargetCommit(currentBranch, steps);
        
        // Update branch to point to the target commit
        branchService.updateBranchCommit(currentBranch, targetCommitHash);

        // restore files from the target commit
        checkoutService.restoreFilesFromCommit(targetCommitHash);

        System.out.println("Reset branch '" + currentBranch + "' to commit '" + targetCommitHash + "' (HEAD~" + steps + ")");
    }
    
    /**
     * Finds the target commit by going back N steps from the current commit
     * 
     * @param branchName The current branch
     * @param steps The number of steps to go back
     * @return The commit hash after going back N steps
     * @throws IOException if commit loading fails
     * @throws IllegalStateException if not enough commits exist
     */
    private String findTargetCommit(String branchName, int steps) throws IOException {

        List<Commit> allCommits = commitService.getAllCommitsForBranch(branchName, null);
        
        // Check if we have enough commits
        if (allCommits.size() <= steps) {
            throw new IllegalStateException("Not enough commits in branch '" + branchName + 
                "'. Branch has " + allCommits.size() + " commits, but trying to go back " + steps + " steps.");
        }
        
        // Traverse back N steps from the end of the list
        // The list is ordered from oldest to newest, so we start from the end
        int targetIndex = allCommits.size() - 1 - steps;
        
        Commit targetCommit = allCommits.get(targetIndex);
        return targetCommit.getHash();
    }
}
