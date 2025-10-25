package com.example.gitter.repository;

import com.example.gitter.model.StagedFile;
import com.example.gitter.utils.JsonUtils;
import com.fasterxml.jackson.core.type.TypeReference;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Repository
public class StagingRepository {

    private static final Path INDEX_PATH = Paths.get(".gitter/index");

    /**
     * Saves staged files to the index
     * 
     * @param stagedFiles List of staged files to save
     * @throws IOException if saving fails
     */
    public void saveToStaging(List<StagedFile> stagedFiles) throws IOException {
        JsonUtils.write(INDEX_PATH, stagedFiles);
    }

    /**
     * Fetches all staged files from the index
     * 
     * @return List of StagedFile objects from the index
     * @throws IOException if reading from index fails
     */
    public List<StagedFile> getStaging() throws IOException {
        return JsonUtils.read(
                INDEX_PATH, new TypeReference<List<StagedFile>>() {}, new ArrayList<>()
        );
    }

    /**
     * Fetches staged files as a map for efficient lookups
     * 
     * @return Map of filename to StagedFile for efficient querying
     * @throws IOException if reading from index fails
     */
    public Map<String, StagedFile> loadAsMap() throws IOException {
        List<StagedFile> entries = getStaging();
        return entries.stream()
                .collect(Collectors.toMap(StagedFile::getFileName, file -> file));
    }

    /**
     * Checks if a file exists in the staging area
     * 
     * @param fileName The filename to check
     * @return true if file exists in staging area, false otherwise
     * @throws IOException if reading from index fails
     */
    public boolean exists(String fileName) throws IOException {
        Map<String, StagedFile> stagedFileMap = loadAsMap();
        return stagedFileMap.containsKey(fileName);
    }
}
