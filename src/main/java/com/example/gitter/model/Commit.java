package com.example.gitter.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Commit {
    private String hash;
    private List<StagedFile> files;
    private String message;
    private String parent;
    private String timestamp; // passed externally
    private String author;
}
