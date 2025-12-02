package com.example.dataquality.dto;

import javax.validation.constraints.NotBlank;

public class FilePathRequest {
    @NotBlank(message = "File path is required")
    private String filePath;

    public FilePathRequest() {}

    public FilePathRequest(String filePath) {
        this.filePath = filePath;
    }

    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }
}
