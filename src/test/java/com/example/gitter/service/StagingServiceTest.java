package com.example.gitter.service;

import com.example.gitter.model.StagedFile;
import com.example.gitter.repository.StagingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StagingServiceTest {

    @Mock
    private StagingRepository stagingRepository;

    @Mock
    private BlobService blobService;

    @InjectMocks
    private StagingService stagingService;

    @BeforeEach
    void setUp() {
        // Setup code here
    }

    @Test
    void testStageFilesWithNullInput() throws Exception {
        // When
        int result = stagingService.stageFiles(null);

        // Then
        assertEquals(0, result);
    }

    @Test
    void testStageFilesWithEmptyList() throws Exception {
        // When
        int result = stagingService.stageFiles(new ArrayList<>());

        // Then
        assertEquals(0, result);
    }

    @Test
    void testStageAllFiles() throws Exception {
        // Given
        Map<String, StagedFile> existingFiles = new HashMap<>();
        when(stagingRepository.loadAsMap()).thenReturn(existingFiles);
        doNothing().when(stagingRepository).saveToStaging(any());

        // When
        int result = stagingService.stageAllFiles();

        // Then - should return some staged count
        assertTrue(result >= 0);
    }

    @Test
    void testClearStaging() throws Exception {
        // Given
        doNothing().when(stagingRepository).saveToStaging(any());

        // When
        stagingService.clearStaging();

        // Then - no exception should be thrown
        verify(stagingRepository).saveToStaging(any());
    }
}

