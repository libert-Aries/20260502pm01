package com.qianshi.image.config;

import java.awt.*;

public class ProcessConfig {
    private String inputDir;
    private String outputDir;
    private boolean recursive = true;
    
    private int maxWidth = -1;
    private int maxHeight = -1;
    private boolean keepRatio = true;
    
    private ImageFormat targetFormat = ImageFormat.ORIGINAL;
    
    private boolean enableWatermark = false;
    private String watermarkText;
    private WatermarkPosition watermarkPosition = WatermarkPosition.BOTTOM_RIGHT;
    private int watermarkMargin = 20;
    private Font watermarkFont = new Font("Microsoft YaHei", Font.PLAIN, 36);
    private Color watermarkColor = new Color(255, 255, 255, 180);
    private float watermarkOpacity = 0.7f;

    public String getInputDir() {
        return inputDir;
    }

    public void setInputDir(String inputDir) {
        this.inputDir = inputDir;
    }

    public String getOutputDir() {
        return outputDir;
    }

    public void setOutputDir(String outputDir) {
        this.outputDir = outputDir;
    }

    public boolean isRecursive() {
        return recursive;
    }

    public void setRecursive(boolean recursive) {
        this.recursive = recursive;
    }

    public int getMaxWidth() {
        return maxWidth;
    }

    public void setMaxWidth(int maxWidth) {
        this.maxWidth = maxWidth;
    }

    public int getMaxHeight() {
        return maxHeight;
    }

    public void setMaxHeight(int maxHeight) {
        this.maxHeight = maxHeight;
    }

    public boolean isKeepRatio() {
        return keepRatio;
    }

    public void setKeepRatio(boolean keepRatio) {
        this.keepRatio = keepRatio;
    }

    public ImageFormat getTargetFormat() {
        return targetFormat;
    }

    public void setTargetFormat(ImageFormat targetFormat) {
        this.targetFormat = targetFormat;
    }

    public boolean isEnableWatermark() {
        return enableWatermark;
    }

    public void setEnableWatermark(boolean enableWatermark) {
        this.enableWatermark = enableWatermark;
    }

    public String getWatermarkText() {
        return watermarkText;
    }

    public void setWatermarkText(String watermarkText) {
        this.watermarkText = watermarkText;
    }

    public WatermarkPosition getWatermarkPosition() {
        return watermarkPosition;
    }

    public void setWatermarkPosition(WatermarkPosition watermarkPosition) {
        this.watermarkPosition = watermarkPosition;
    }

    public int getWatermarkMargin() {
        return watermarkMargin;
    }

    public void setWatermarkMargin(int watermarkMargin) {
        this.watermarkMargin = watermarkMargin;
    }

    public Font getWatermarkFont() {
        return watermarkFont;
    }

    public void setWatermarkFont(Font watermarkFont) {
        this.watermarkFont = watermarkFont;
    }

    public Color getWatermarkColor() {
        return watermarkColor;
    }

    public void setWatermarkColor(Color watermarkColor) {
        this.watermarkColor = watermarkColor;
    }

    public float getWatermarkOpacity() {
        return watermarkOpacity;
    }

    public void setWatermarkOpacity(float watermarkOpacity) {
        this.watermarkOpacity = watermarkOpacity;
    }
}
