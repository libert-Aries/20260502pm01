package com.qianshi.image.monitor;

import org.apache.commons.lang3.StringUtils;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.Date;

public class ErrorLogger {
    private final String logFilePath;
    private PrintWriter writer;
    private int errorCount = 0;

    public ErrorLogger(String outputDir) {
        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        this.logFilePath = outputDir + File.separator + "error_log_" + timestamp + ".txt";
        initWriter();
    }

    private void initWriter() {
        try {
            File logFile = new File(logFilePath);
            File parentDir = logFile.getParentFile();
            if (parentDir != null && !parentDir.exists()) {
                parentDir.mkdirs();
            }
            writer = new PrintWriter(new BufferedWriter(new FileWriter(logFile, true)));
            writer.println(StringUtils.repeat("=", 60));
            writer.println("图片批量处理错误日志");
            writer.println("生成时间: " + new Date());
            writer.println(StringUtils.repeat("=", 60));
            writer.println();
            writer.flush();
        } catch (IOException e) {
            System.err.println("无法创建错误日志文件: " + e.getMessage());
        }
    }

    public synchronized void logError(String filePath, String errorMessage) {
        errorCount++;
        String timestamp = new SimpleDateFormat("HH:mm:ss").format(new Date());
        String logMessage = String.format("[%s] %d. 文件: %s%n   错误: %s%n",
                timestamp, errorCount, filePath, errorMessage);
        
        System.out.println();
        System.err.println("处理失败: " + filePath);
        System.err.println("错误原因: " + errorMessage);
        
        if (writer != null) {
            writer.println(logMessage);
            writer.flush();
        }
    }

    public synchronized void logError(String filePath, Exception exception) {
        StringBuilder errorDetails = new StringBuilder();
        errorDetails.append(exception.getClass().getSimpleName())
                .append(": ")
                .append(exception.getMessage());
        
        StackTraceElement[] stackTrace = exception.getStackTrace();
        if (stackTrace.length > 0) {
            errorDetails.append(" (")
                    .append(stackTrace[0].getFileName())
                    .append(":")
                    .append(stackTrace[0].getLineNumber())
                    .append(")");
        }
        
        logError(filePath, errorDetails.toString());
    }

    public void close() {
        if (writer != null) {
            writer.println();
            writer.println(StringUtils.repeat("=", 60));
            writer.println("处理完成");
            writer.println("总错误数: " + errorCount);
            writer.println(StringUtils.repeat("=", 60));
            writer.close();
        }
    }

    public String getLogFilePath() {
        return logFilePath;
    }

    public int getErrorCount() {
        return errorCount;
    }
}
