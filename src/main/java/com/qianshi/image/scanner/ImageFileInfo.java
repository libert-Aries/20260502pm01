package com.qianshi.image.scanner;

public class ImageFileInfo {
    private String inputPath;
    private String outputPath;
    private String relativePath;

    public ImageFileInfo(String inputPath, String outputPath, String relativePath) {
        this.inputPath = inputPath;
        this.outputPath = outputPath;
        this.relativePath = relativePath;
    }

    public String getInputPath() {
        return inputPath;
    }

    public void setInputPath(String inputPath) {
        this.inputPath = inputPath;
    }

    public String getOutputPath() {
        return outputPath;
    }

    public void setOutputPath(String outputPath) {
        this.outputPath = outputPath;
    }

    public String getRelativePath() {
        return relativePath;
    }

    public void setRelativePath(String relativePath) {
        this.relativePath = relativePath;
    }
}
