package com.qianshi.image.processor;

import com.qianshi.image.config.ImageFormat;
import com.qianshi.image.config.ProcessConfig;
import com.qianshi.image.config.WatermarkPosition;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class ImageProcessor {
    private final ProcessConfig config;

    public ImageProcessor(ProcessConfig config) {
        this.config = config;
    }

    public void processImage(String inputPath, String outputPath) throws IOException {
        File inputFile = new File(inputPath);
        BufferedImage image = ImageIO.read(inputFile);
        
        if (image == null) {
            throw new IOException("无法读取图片: " + inputPath);
        }

        BufferedImage processedImage = image;

        if (needResize(image)) {
            processedImage = resizeImage(processedImage);
        }

        if (config.isEnableWatermark() && config.getWatermarkText() != null && !config.getWatermarkText().isEmpty()) {
            processedImage = addWatermark(processedImage);
        }

        saveImage(processedImage, outputPath, inputPath);
    }

    private boolean needResize(BufferedImage image) {
        int width = image.getWidth();
        int height = image.getHeight();
        
        return (config.getMaxWidth() > 0 && width > config.getMaxWidth())
                || (config.getMaxHeight() > 0 && height > config.getMaxHeight());
    }

    private BufferedImage resizeImage(BufferedImage originalImage) {
        int originalWidth = originalImage.getWidth();
        int originalHeight = originalImage.getHeight();
        int targetWidth = originalWidth;
        int targetHeight = originalHeight;

        if (config.isKeepRatio()) {
            double widthRatio = 1.0;
            double heightRatio = 1.0;

            if (config.getMaxWidth() > 0 && originalWidth > config.getMaxWidth()) {
                widthRatio = (double) config.getMaxWidth() / originalWidth;
            }
            if (config.getMaxHeight() > 0 && originalHeight > config.getMaxHeight()) {
                heightRatio = (double) config.getMaxHeight() / originalHeight;
            }

            double ratio = Math.min(widthRatio, heightRatio);
            if (ratio < 1.0) {
                targetWidth = (int) (originalWidth * ratio);
                targetHeight = (int) (originalHeight * ratio);
            }
        } else {
            if (config.getMaxWidth() > 0) {
                targetWidth = config.getMaxWidth();
            }
            if (config.getMaxHeight() > 0) {
                targetHeight = config.getMaxHeight();
            }
        }

        BufferedImage resizedImage = new BufferedImage(targetWidth, targetHeight, originalImage.getType());
        Graphics2D g = resizedImage.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.drawImage(originalImage, 0, 0, targetWidth, targetHeight, null);
        g.dispose();

        return resizedImage;
    }

    private BufferedImage addWatermark(BufferedImage image) {
        int width = image.getWidth();
        int height = image.getHeight();

        BufferedImage watermarkedImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = watermarkedImage.createGraphics();
        g.drawImage(image, 0, 0, null);

        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setFont(config.getWatermarkFont());
        
        Color color = config.getWatermarkColor();
        int alpha = (int) (config.getWatermarkOpacity() * 255);
        g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha));

        FontMetrics metrics = g.getFontMetrics();
        String watermarkText = config.getWatermarkText();
        int textWidth = metrics.stringWidth(watermarkText);
        int textHeight = metrics.getHeight();
        int ascent = metrics.getAscent();

        Point position = calculateWatermarkPosition(width, height, textWidth, textHeight);

        g.drawString(watermarkText, position.x, position.y + ascent);
        g.dispose();

        return watermarkedImage;
    }

    private Point calculateWatermarkPosition(int imageWidth, int imageHeight, int textWidth, int textHeight) {
        int margin = config.getWatermarkMargin();
        WatermarkPosition position = config.getWatermarkPosition();
        int x, y;

        switch (position) {
            case TOP_LEFT:
                x = margin;
                y = margin;
                break;
            case TOP_CENTER:
                x = (imageWidth - textWidth) / 2;
                y = margin;
                break;
            case TOP_RIGHT:
                x = imageWidth - textWidth - margin;
                y = margin;
                break;
            case CENTER_LEFT:
                x = margin;
                y = (imageHeight - textHeight) / 2;
                break;
            case CENTER:
                x = (imageWidth - textWidth) / 2;
                y = (imageHeight - textHeight) / 2;
                break;
            case CENTER_RIGHT:
                x = imageWidth - textWidth - margin;
                y = (imageHeight - textHeight) / 2;
                break;
            case BOTTOM_LEFT:
                x = margin;
                y = imageHeight - textHeight - margin;
                break;
            case BOTTOM_CENTER:
                x = (imageWidth - textWidth) / 2;
                y = imageHeight - textHeight - margin;
                break;
            case BOTTOM_RIGHT:
            default:
                x = imageWidth - textWidth - margin;
                y = imageHeight - textHeight - margin;
                break;
        }

        return new Point(x, y);
    }

    private void saveImage(BufferedImage image, String outputPath, String inputPath) throws IOException {
        File outputFile = new File(outputPath);
        File parentDir = outputFile.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            parentDir.mkdirs();
        }

        String formatName = getFormatName(outputPath, inputPath);
        
        BufferedImage imageToSave = image;
        if ("jpg".equalsIgnoreCase(formatName) || "jpeg".equalsIgnoreCase(formatName)) {
            if (image.getType() == BufferedImage.TYPE_INT_ARGB) {
                imageToSave = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_RGB);
                Graphics2D g = imageToSave.createGraphics();
                g.setColor(Color.WHITE);
                g.fillRect(0, 0, image.getWidth(), image.getHeight());
                g.drawImage(image, 0, 0, null);
                g.dispose();
            }
        }

        ImageIO.write(imageToSave, formatName, outputFile);
    }

    private String getFormatName(String outputPath, String inputPath) {
        ImageFormat targetFormat = config.getTargetFormat();
        
        if (targetFormat == ImageFormat.JPG) {
            return "jpg";
        } else if (targetFormat == ImageFormat.PNG) {
            return "png";
        } else {
            String ext = getFileExtension(inputPath);
            if (ext.equalsIgnoreCase("png")) {
                return "png";
            }
            return "jpg";
        }
    }

    private String getFileExtension(String filePath) {
        int lastDot = filePath.lastIndexOf('.');
        if (lastDot > 0 && lastDot < filePath.length() - 1) {
            return filePath.substring(lastDot + 1).toLowerCase();
        }
        return "";
    }
}
