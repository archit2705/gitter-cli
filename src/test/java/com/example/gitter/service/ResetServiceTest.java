package com.example.gitter.service;

import com.example.gitter.model.Commit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ResetServiceTest {

    @Mock
    private BranchService branchService;

    @Mock
    private HeadService headService;

    @Mock
    private CommitService commitService;

    @Mock
    private CheckoutService checkoutService;

    @InjectMocks
    private ResetService resetService;

    @BeforeEach
    void setUp() {
        // Setup
    }

    @Test
    void testResetThrowsExceptionForInvalidFormat() {
        // When/Then
        assertThrows(IllegalArgumentException.class, () -> {
            resetService.reset("INVALID");
        });
    }

    @Test
    void testResetThrowsExceptionForZeroSteps() {
        // When/Then
        assertThrows(IllegalArgumentException.class, () -> {
            resetService.reset("HEAD~0");
        });
    }

    @Test
    void testResetThrowsExceptionForNotEnoughCommits() throws IOException {
        // Given
        when(headService.getCurrentBranch()).thenReturn("main");
        List<Commit> commits = new ArrayList<>();
        when(commitService.getAllCommitsForBranch("main", null)).thenReturn(commits);

        // When/Then
        assertThrows(IllegalStateException.class, () -> {
            resetService.reset("HEAD~1");
        });
    }

    @Test
    void testResetWithValidInput() throws IOException {
        // Given
        when(headService.getCurrentBranch()).thenReturn("main");
        
        // Create test commits
        List<Commit> commits = new ArrayList<>();
        Commit commit1 = Commit.builder()
                .hash("hash1")
                .message("Commit 1")
                .parent(null)
                .build();
        Commit commit2 = Commit.builder()
                .hash("hash2")
                .message("Commit 2")
                .parent("hash1")
                .build();
        commits.add(commit1);
        commits.add(commit2);
        
        when(commitService.getAllCommitsForBranch("main", null)).thenReturn(commits);
        doNothing().when(branchService).updateBranchCommit(anyString(), anyString());
        doNothing().when(checkoutService).restoreFilesFromCommit(anyString());

        // When
        resetService.reset("HEAD~1");

        // Then
        verify(branchService).updateBranchCommit("main", "hash1");
        verify(checkoutService).restoreFilesFromCommit("hash1");
    }
}

