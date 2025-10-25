package com.example.gitter.service;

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
                
                if (stagedFile == null) {
                    // File is untracked
                    untrackedFiles.add(relativePath);
                } else {
                    // File is tracked, check if it has changes
                    if (!compareHashes(currentHash, stagedFile.getBlobHash())) {
                        // File has changes
                        changesNotStagedForCommit.add("modified: " + relativePath);
                    }
                }
            } catch (IOException e) {
                // Skip files that can't be read
                continue;
            }
        }

        // Check for staged files that are different from working directory
        for (StagedFile stagedFile : stagedFiles) {
            String fileName = stagedFile.getFileName();
            Path filePath = currentDir.resolve(fileName);
            
            if (Files.exists(filePath)) {
                try {
                    byte[] fileBytes = Files.readAllBytes(filePath);
                    String currentHash = computeSHA256(fileBytes);
                    
                    if (!compareHashes(currentHash, stagedFile.getBlobHash())) {
                        // File is staged but different from working directory
                        changesToBeCommitted.add("modified: " + fileName);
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
