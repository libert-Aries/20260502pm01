package com.qianshi.image.scanner;

import com.qianshi.image.config.ImageFormat;
import com.qianshi.image.config.ProcessConfig;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class FileScanner {
    private static final String[] SUPPORTED_EXTENSIONS = {"jpg", "jpeg", "png"};

    private final ProcessConfig config;

    public FileScanner(ProcessConfig config) {
        this.config = config;
    }

    public List<ImageFileInfo> scan() {
        List<ImageFileInfo> imageFiles = new ArrayList<>();
        File inputDir = new File(config.getInputDir());

        if (!inputDir.exists()) {
            throw new IllegalArgumentException("输入目录不存在: " + config.getInputDir());
        }

        if (!inputDir.isDirectory()) {
            throw new IllegalArgumentException("输入路径不是目录: " + config.getInputDir());
        }

        scanDirectory(inputDir, "", imageFiles);
        return imageFiles;
    }

    private void scanDirectory(File directory, String relativePath, List<ImageFileInfo> imageFiles) {
        File[] files = directory.listFiles();

        if (files == null) {
            return;
        }

        for (File file : files) {
            if (file.isDirectory()) {
                if (config.isRecursive()) {
                    String newRelativePath = relativePath.isEmpty() 
                            ? file.getName() 
                            : relativePath + File.separator + file.getName();
                    scanDirectory(file, newRelativePath, imageFiles);
                }
            } else if (isSupportedImage(file)) {
                String inputPath = file.getAbsolutePath();
                String outputPath = buildOutputPath(file, relativePath);
                imageFiles.add(new ImageFileInfo(inputPath, outputPath, relativePath));
            }
        }
    }

    private boolean isSupportedImage(File file) {
        String fileName = file.getName().toLowerCase();
        for (String ext : SUPPORTED_EXTENSIONS) {
            if (fileName.endsWith("." + ext)) {
                return true;
            }
        }
        return false;
    }

    private String buildOutputPath(File inputFile, String relativePath) {
        String outputDir = config.getOutputDir();
        String fileName = inputFile.getName();
        String baseName = getBaseName(fileName);
        String targetExtension = getTargetExtension(fileName);

        StringBuilder outputPath = new StringBuilder(outputDir);
        if (!relativePath.isEmpty()) {
            outputPath.append(File.separator).append(relativePath);
        }
        outputPath.append(File.separator).append(baseName).append(".").append(targetExtension);

        return outputPath.toString();
    }

    private String getBaseName(String fileName) {
        int lastDot = fileName.lastIndexOf('.');
        if (lastDot > 0) {
            return fileName.substring(0, lastDot);
        }
        return fileName;
    }

    private String getTargetExtension(String originalFileName) {
        ImageFormat targetFormat = config.getTargetFormat();

        if (targetFormat == ImageFormat.JPG) {
            return "jpg";
        } else if (targetFormat == ImageFormat.PNG) {
            return "png";
        } else {
            String ext = getFileExtension(originalFileName);
            if (ext.equalsIgnoreCase("png")) {
                return "png";
            }
            return "jpg";
        }
    }

    private String getFileExtension(String fileName) {
        int lastDot = fileName.lastIndexOf('.');
        if (lastDot > 0 && lastDot < fileName.length() - 1) {
            return fileName.substring(lastDot + 1).toLowerCase();
        }
        return "";
    }
}
