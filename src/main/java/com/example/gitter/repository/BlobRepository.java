package com.example.gitter.repository;

import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Repository
public class BlobRepository {
    
    private static final Path BLOBS_DIR = Paths.get(".gitter/blobs");
    
    public boolean exists(String hash) {
        Path blobFile = BLOBS_DIR.resolve(hash);
        return Files.exists(blobFile);
    }

    public void saveBlob(String hash, byte[] content) throws IOException {
        // Ensure blobs directory exists
        if (!Files.exists(BLOBS_DIR)) {
            Files.createDirectories(BLOBS_DIR);
        }
        
        Path blobFile = BLOBS_DIR.resolve(hash);
        Files.write(blobFile, content);
    }
    
    /**
     * Gets the content of a blob by its hash
     * 
     * @param hash The hash of the blob
     * @return The content of the blob as byte array
     * @throws IOException if reading fails
     */
    public byte[] getBlobContent(String hash) throws IOException {
        Path blobFile = BLOBS_DIR.resolve(hash);
        if (!Files.exists(blobFile)) {
            throw new IOException("Blob '" + hash + "' does not exist");
        }
        
        return Files.readAllBytes(blobFile);
    }
}
