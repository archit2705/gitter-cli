package com.example.gitter.service;

import com.example.gitter.repository.HeadRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
public class HeadService {
    
    @Autowired
    private HeadRepository headRepository;
    
    /**
     * Gets the current branch name from the HEAD file
     * 
     * @return The current branch name
     * @throws IOException if reading the HEAD file fails
     */
    public String getCurrentBranch() throws IOException {
        return headRepository.getCurrentBranch();
    }
    
    /**
     * Sets the current branch name in the HEAD file
     * 
     * @param branchName The branch name to set
     * @throws IOException if writing to the HEAD file fails
     */
    public void setCurrentBranch(String branchName) throws IOException {
        headRepository.setCurrentBranch(branchName);
    }
    
    /**
     * Checks if the HEAD file exists
     * 
     * @return true if HEAD file exists, false otherwise
     */
    public boolean headExists() {
        return headRepository.exists();
    }
}
