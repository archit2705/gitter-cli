package com.example.gitter.service;

import com.example.gitter.model.Commit;
import com.example.gitter.model.StagedFile;
import com.example.gitter.repository.StagingRepository;
import com.example.gitter.utils.FileUtils;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

import static com.example.gitter.utils.HashUtils.computeSHA256;
import static com.example.gitter.utils.HashUtils.compareHashes;

@Service
public class StatusService {
    
    private static final String GITTER_DIR = ".gitter";
    
    @Autowired
    private StagingRepository stagingRepository;
    
    @Autowired
    private HeadService headService;
    
    @Autowired
    private BranchService branchService;
    
    @Autowired
    private CommitService commitService;

    /**
     * Analyzes the current repository status and returns categorized file information
     * 
     * @return StatusResult containing categorized files
     * @throws Exception if analysis fails
     */
    public StatusResult getRepositoryStatus() throws Exception {
        Path currentDir = Paths.get(System.getProperty("user.dir"));
        Path gitterDir = currentDir.resolve(GITTER_DIR);
        
        if (!Files.exists(gitterDir)) {
            throw new Exception("Not a gitter repository. Run 'gitter init' first.");
        }

        // Get all files in working directory
        Set<Path> workingFiles = FileUtils.getAllWorkingFiles(currentDir);
        
        // Get staged files from staging repository
        List<StagedFile> stagedFiles = stagingRepository.getStaging();
        Map<String, StagedFile> stagedFileMap = stagedFiles.stream()
                .collect(Collectors.toMap(StagedFile::getFileName, file -> file));

        // Get last commit for comparison
        Map<String, StagedFile> lastCommitFiles = getLastCommitFiles();

        // Categorize files
        List<String> untrackedFiles = new ArrayList<>();
        List<String> changesToBeCommitted = new ArrayList<>();
        List<String> changesNotStagedForCommit = new ArrayList<>();

        for (Path file : workingFiles) {
            String relativePath = currentDir.relativize(file).toString().replace("\\", "/");
            
            try {
                // Read file content and compute hash
                byte[] fileBytes = Files.readAllBytes(file);
                String currentHash = computeSHA256(fileBytes);
                
                StagedFile stagedFile = stagedFileMap.get(relativePath);
                StagedFile lastCommitFile = lastCommitFiles.get(relativePath);
                
                if (stagedFile == null) {
                    // File is not staged
                    if (lastCommitFile == null) {
                        // File is untracked (not in last commit either)
                        untrackedFiles.add(relativePath);
                    } else {
                        // File exists in last commit but not staged - check if modified
                        if (!compareHashes(currentHash, lastCommitFile.getBlobHash())) {
                            changesNotStagedForCommit.add("modified: " + relativePath);
                        }
                        // If file matches last commit, it's clean - don't show it
                    }
                } else {
                    // File is staged, check if it has changes from working directory
                    if (!compareHashes(currentHash, stagedFile.getBlobHash())) {
                        // File has changes in working directory
                        changesNotStagedForCommit.add("modified: " + relativePath);
                    }
                    // If staged file matches working directory, it will be handled in the staged files loop
                }
            } catch (IOException e) {
                // Skip files that can't be read
                continue;
            }
        }

        // Check for staged files - categorize based on comparison with last commit
        for (StagedFile stagedFile : stagedFiles) {
            String fileName = stagedFile.getFileName();
            Path filePath = currentDir.resolve(fileName);
            StagedFile lastCommitFile = lastCommitFiles.get(fileName);
            
            if (Files.exists(filePath)) {
                try {
                    byte[] fileBytes = Files.readAllBytes(filePath);
                    String currentHash = computeSHA256(fileBytes);
                    
                    if (!compareHashes(currentHash, stagedFile.getBlobHash())) {
                        // File is staged but different from working directory
                        changesToBeCommitted.add("modified: " + fileName);
                    } else {
                        // File is staged and matches working directory
                        if (lastCommitFile == null) {
                            // File is new (not in last commit)
                            changesToBeCommitted.add("new file: " + fileName);
                        } else if (!compareHashes(stagedFile.getBlobHash(), lastCommitFile.getBlobHash())) {
                            // File is staged and different from last commit
                            changesToBeCommitted.add("modified: " + fileName);
                        }
                        // If file matches both working directory AND last commit, don't show it
                        // This means the file is already committed and unchanged
                    }
                } catch (IOException e) {
                    // Skip files that can't be read
                    continue;
                }
            } else {
                // File is staged but doesn't exist in working directory (deleted)
                changesToBeCommitted.add("deleted: " + fileName);
            }
        }

        return new StatusResult(untrackedFiles, changesToBeCommitted, changesNotStagedForCommit);
    }

    /**
     * Gets the files from the last commit for comparison
     * 
     * @return Map of filename to StagedFile from the last commit
     */
    private Map<String, StagedFile> getLastCommitFiles() {
        try {
            // Get current branch
            String currentBranch = headService.getCurrentBranch();
            
            // Get the latest commit hash for this branch
            String latestCommitHash = branchService.getBranchCommit(currentBranch);
            
            if (latestCommitHash == null) {
                // No commits yet, return empty map
                return new HashMap<>();
            }
            
            // Get the commit details
            Commit latestCommit = commitService.getCommitByHash(latestCommitHash);
            
            if (latestCommit == null || latestCommit.getFiles() == null) {
                // Commit not found or has no files, return empty map
                return new HashMap<>();
            }
            
            // Convert to map for efficient lookup
            return latestCommit.getFiles().stream()
                    .collect(Collectors.toMap(StagedFile::getFileName, file -> file));
                    
        } catch (Exception e) {
            // If we can't get the last commit, return empty map
            // This handles cases like first commit, corrupted data, etc.
            return new HashMap<>();
        }
    }

    /**
     * Result class containing categorized file information
     */
    @Data
    @AllArgsConstructor
    public static class StatusResult {
        private final List<String> untrackedFiles;
        private final List<String> changesToBeCommitted;
        private final List<String> changesNotStagedForCommit;

        public boolean isClean() {
            return untrackedFiles.isEmpty() && 
                   changesToBeCommitted.isEmpty() && 
                   changesNotStagedForCommit.isEmpty();
        }
    }
}
