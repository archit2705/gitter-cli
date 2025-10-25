package com.example.gitter.service;

import com.example.gitter.repository.BlobRepository;
import com.example.gitter.utils.HashUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
public class BlobService {

    @Autowired
    private BlobRepository blobRepository;


    /* create hash for a file and returns the hash
     */

    public String createBlobForFile(Path file) throws Exception {
        byte[] content = Files.readAllBytes(file);
        String hash = HashUtils.computeSHA256(content);
        if (!blobRepository.exists(hash)) {
            blobRepository.saveBlob(hash, content);
        }
        return hash;
    }

    /**
     * Gets the content of a blob by its hash
     * 
     * @param blobHash The hash of the blob
     * @return The content of the blob as byte array
     * @throws IOException if blob doesn't exist or reading fails
     */
    public byte[] getBlobContent(String blobHash) throws IOException {
        if (blobHash == null || blobHash.trim().isEmpty()) {
            throw new IllegalArgumentException("Blob hash cannot be null or empty");
        }
        
        if (!blobRepository.exists(blobHash)) {
            throw new IOException("Blob '" + blobHash + "' does not exist");
        }
        
        return blobRepository.getBlobContent(blobHash);
    }
}
