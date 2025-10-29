package com.example.gitter.service;

import com.example.gitter.model.StagedFile;
import com.example.gitter.repository.StagingRepository;
import com.example.gitter.utils.FileUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;

import static com.example.gitter.utils.HashUtils.computeSHA256;
import static com.example.gitter.utils.HashUtils.compareHashes;

@Service
public class StagingService {
    
    private static final String GITTER_DIR = ".gitter";
    private static final String BLOBS_DIR = "blobs";
    
    @Autowired
    private StagingRepository stagingRepository;

    @Autowired
    private BlobService blobService;

    /**
     * Stages a list of specific files
     *
     * @param filePaths List of file paths to stage
     * @return Number of files staged
     * @throws Exception if staging fails
     */
    public int stageFiles(List<String> filePaths) throws Exception {
        Path currentDir = Paths.get(System.getProperty("user.dir"));
        Path gitterDir = currentDir.resolve(GITTER_DIR);

        if (!Files.exists(gitterDir)) {
            throw new Exception("Not a gitter repository. Run 'gitter init' first.");
        }

        if (filePaths == null || filePaths.isEmpty()) {
            return 0;
        }

        // Load existing staged files as map for efficient lookup
        Map<String, StagedFile> stagedFileMap = stagingRepository.loadAsMap();

        // Process each file and update the map
        int stagedCount = 0;

        for (String filePath : filePaths) {
            Path file = currentDir.resolve(filePath);
            if (Files.exists(file) && Files.isRegularFile(file)) {
                StagedFile stagedFile = processFile(file, currentDir, gitterDir, stagedFileMap);
                if (stagedFile != null) {
                    // Update the map with the new staged file
                    stagedFileMap.put(stagedFile.getFileName(), stagedFile);
                    stagedCount++;
                }
            }
        }

        // Save updated index (merge with existing staged files)
        if (stagedCount > 0) {
            List<StagedFile> allStagedFiles = new ArrayList<>(stagedFileMap.values());
            stagingRepository.saveToStaging(allStagedFiles);
        }

        return stagedCount;
    }

    /**
     * Stages all files in the current directory (except .gitter/)
     *
     * @return Number of files staged
     * @throws Exception if staging fails
     */
    public int stageAllFiles() throws Exception {
        Path currentDir = Paths.get(System.getProperty("user.dir"));
        Path gitterDir = currentDir.resolve(GITTER_DIR);

        if (!Files.exists(gitterDir)) {
            throw new Exception("Not a gitter repository. Run 'gitter init' first.");
        }

        Set<Path> allFiles = FileUtils.getAllWorkingFiles(currentDir);

        if (allFiles.isEmpty()) {
            return 0;
        }

        // Load existing staged files as map for efficient lookup
        Map<String, StagedFile> stagedFileMap = stagingRepository.loadAsMap();

        // Process each file and update the map
        int stagedCount = 0;

        for (Path file : allFiles) {
            StagedFile stagedFile = processFile(file, currentDir, gitterDir, stagedFileMap);
            if (stagedFile != null) {
                // Update the map with the new staged file
                stagedFileMap.put(stagedFile.getFileName(), stagedFile);
                stagedCount++;
            }
        }

        // Save updated index (merge with existing staged files)
        if (stagedCount > 0) {
            List<StagedFile> allStagedFiles = new ArrayList<>(stagedFileMap.values());
            stagingRepository.saveToStaging(allStagedFiles);
        }

        return stagedCount;
    }

    /**
     * Fetches all staged files from the index
     * 
     * @return List of StagedFile objects from the index
     * @throws IOException if reading from index fails
     */
    public List<StagedFile> fetchFromIndex() throws IOException {
        return stagingRepository.getStaging();
    }



    /**
     * Processes a single file: computes hash, stores blob, and creates StagedFile.
     */
    private StagedFile processFile(Path file, Path rootDir, Path gitterDir, Map<String, StagedFile> stagedFileMap) throws Exception {
        try {
            // Read file contents
            byte[] fileBytes = Files.readAllBytes(file);
            
            // Compute SHA-256 hash
            String hash = computeSHA256(fileBytes);
            
            // Get relative path for index
            String relativePath = rootDir.relativize(file).toString().replace("\\", "/");
            
            // Check if file has changed by looking at existing staged files map
            StagedFile existingFile = stagedFileMap.get(relativePath);
            if (existingFile != null && compareHashes(hash, existingFile.getBlobHash())) {
                // No change, skip silently
                return null;
            }
            
            // Store blob if not already exists
            Path blobPath = gitterDir.resolve(BLOBS_DIR).resolve(hash);
            if (!Files.exists(blobPath)) {
                Files.createDirectories(blobPath.getParent());
                Files.write(blobPath, fileBytes);
            }
            
            // Create StagedFile object
            return StagedFile.builder()
                    .fileName(relativePath)
                    .blobHash(hash)
                    .build();
            
        } catch (IOException e) {
            throw new Exception("Failed to process file " + file + ": " + e.getMessage(), e);
        }
    }
    
    /**
     * Clears the staging area (removes all staged files)
     * 
     * @throws Exception if clearing fails
     */
    public void clearStaging() throws Exception {
        try {
            stagingRepository.saveToStaging(new ArrayList<>());
        } catch (IOException e) {
            throw new Exception("Failed to clear staging area: " + e.getMessage(), e);
        }
    }
}
