package com.qianshi.image.monitor;

public class ProgressMonitor {
    private int totalFiles;
    private int processedFiles;
    private int successFiles;
    private int failedFiles;
    private long startTime;

    public ProgressMonitor(int totalFiles) {
        this.totalFiles = totalFiles;
        this.processedFiles = 0;
        this.successFiles = 0;
        this.failedFiles = 0;
        this.startTime = System.currentTimeMillis();
    }

    public synchronized void incrementSuccess() {
        processedFiles++;
        successFiles++;
        printProgress();
    }

    public synchronized void incrementFailed() {
        processedFiles++;
        failedFiles++;
        printProgress();
    }

    private void printProgress() {
        int percentage = (int) ((double) processedFiles / totalFiles * 100);
        long elapsedTime = System.currentTimeMillis() - startTime;
        double speed = processedFiles > 0 ? (double) elapsedTime / processedFiles / 1000.0 : 0;
        int remainingFiles = totalFiles - processedFiles;
        double estimatedRemaining = speed * remainingFiles;

        System.out.printf("\r进度: %d/%d (%d%%) | 成功: %d | 失败: %d | 预计剩余: %.1fs",
                processedFiles, totalFiles, percentage, successFiles, failedFiles, estimatedRemaining);
        if (processedFiles == totalFiles) {
            System.out.println();
        }
    }

    public int getTotalFiles() {
        return totalFiles;
    }

    public int getProcessedFiles() {
        return processedFiles;
    }

    public int getSuccessFiles() {
        return successFiles;
    }

    public int getFailedFiles() {
        return failedFiles;
    }

    public long getElapsedTime() {
        return System.currentTimeMillis() - startTime;
    }
}
