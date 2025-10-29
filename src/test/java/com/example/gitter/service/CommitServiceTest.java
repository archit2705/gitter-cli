package com.example.gitter.service;

import com.example.gitter.model.Commit;
import com.example.gitter.model.StagedFile;
import com.example.gitter.repository.CommitRepository;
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
class CommitServiceTest {

    @Mock
    private StagingService stagingService;

    @Mock
    private CommitRepository commitRepository;

    @Mock
    private HeadService headService;

    @Mock
    private BranchService branchService;

    @InjectMocks
    private CommitService commitService;

    @BeforeEach
    void setUp() {
        // Setup
    }

    @Test
    void testCommitThrowsExceptionForEmptyMessage() {
        // When/Then
        assertThrows(IllegalArgumentException.class, () -> {
            commitService.commit(false, "");
        });
    }

    @Test
    void testCommitThrowsExceptionForNullMessage() {
        // When/Then
        assertThrows(IllegalArgumentException.class, () -> {
            commitService.commit(false, null);
        });
    }

    @Test
    void testCommitWithNoStagedFiles() throws Exception {
        // Given
        List<StagedFile> stagedFiles = new ArrayList<>();
        when(stagingService.fetchFromIndex()).thenReturn(stagedFiles);

        // When/Then
        assertThrows(IllegalStateException.class, () -> {
            commitService.commit(false, "test");
        });
    }

    @Test
    void testGetCommitByHash() throws IOException {
        // Given
        String commitHash = "test-hash";
        Commit expectedCommit = createTestCommit(commitHash, new ArrayList<>());
        when(commitRepository.load(commitHash)).thenReturn(expectedCommit);

        // When
        Commit result = commitService.getCommitByHash(commitHash);

        // Then
        assertNotNull(result);
        assertEquals(commitHash, result.getHash());
    }

    @Test
    void testGetCommitByHashReturnsNullWhenNotFound() throws IOException {
        // Given
        String commitHash = "non-existent-hash";
        when(commitRepository.load(commitHash)).thenReturn(null);

        // When
        Commit result = commitService.getCommitByHash(commitHash);

        // Then
        assertNull(result);
    }

    // Helper methods
    private Commit createTestCommit(String hash, List<StagedFile> files) {
        return Commit.builder()
                .hash(hash)
                .message("Test commit")
                .author("Test User")
                .timestamp("2025-01-01T00:00:00Z")
                .parent(null)
                .files(files)
                .build();
    }
}

