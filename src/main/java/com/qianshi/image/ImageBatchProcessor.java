package com.qianshi.image;

import com.qianshi.image.config.FontStyle;
import com.qianshi.image.config.ImageFormat;
import com.qianshi.image.config.ProcessConfig;
import com.qianshi.image.config.WatermarkPosition;
import com.qianshi.image.gui.ImageProcessorGUI;
import com.qianshi.image.monitor.ErrorLogger;
import com.qianshi.image.monitor.ProgressMonitor;
import com.qianshi.image.processor.ImageProcessor;
import com.qianshi.image.scanner.FileScanner;
import com.qianshi.image.scanner.ImageFileInfo;
import org.apache.commons.cli.CommandLine;
import org.apache.commons.cli.CommandLineParser;
import org.apache.commons.cli.DefaultParser;
import org.apache.commons.cli.HelpFormatter;
import org.apache.commons.cli.Option;
import org.apache.commons.cli.Options;
import org.apache.commons.cli.ParseException;
import org.apache.commons.lang3.StringUtils;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class ImageBatchProcessor {

    public static void main(String[] args) {
        if (args.length == 0) {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            EventQueue.invokeLater(new Runnable() {
                @Override
                public void run() {
                    new ImageProcessorGUI().setVisible(true);
                }
            });
            return;
        }

        Options options = createOptions();

        try {
            ProcessConfig config = parseArguments(args, options);
            executeProcessing(config);
        } catch (ParseException e) {
            System.err.println("参数解析错误: " + e.getMessage());
            System.err.println();
            printHelp(options);
            System.exit(1);
        } catch (Exception e) {
            System.err.println("处理过程中发生错误: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }

    private static Options createOptions() {
        Options options = new Options();

        options.addOption(Option.builder("i")
                .longOpt("input")
                .hasArg()
                .argName("目录")
                .desc("输入目录路径（必需）")
                .required()
                .build());

        options.addOption(Option.builder("o")
                .longOpt("output")
                .hasArg()
                .argName("目录")
                .desc("输出目录路径（必需）")
                .required()
                .build());

        options.addOption(Option.builder("w")
                .longOpt("max-width")
                .hasArg()
                .argName("像素")
                .desc("最大宽度（超出则压缩）")
                .build());

        options.addOption(Option.builder("h")
                .longOpt("max-height")
                .hasArg()
                .argName("像素")
                .desc("最大高度（超出则压缩）")
                .build());

        options.addOption(Option.builder("nr")
                .longOpt("no-ratio")
                .desc("不保持原始比例缩放")
                .build());

        options.addOption(Option.builder("f")
                .longOpt("format")
                .hasArg()
                .argName("格式")
                .desc("目标格式: jpg, png, original（默认保持原格式）")
                .build());

        options.addOption(Option.builder("R")
                .longOpt("no-recursive")
                .desc("不递归处理子文件夹")
                .build());

        options.addOption(Option.builder("wt")
                .longOpt("watermark-text")
                .hasArg()
                .argName("文字")
                .desc("水印文字内容（启用水印）")
                .build());

        options.addOption(Option.builder("wp")
                .longOpt("watermark-position")
                .hasArg()
                .argName("位置")
                .desc("水印位置: top-left, top-center, top-right, center-left, center, center-right, " +
                        "bottom-left, bottom-center, bottom-right（默认 bottom-right）")
                .build());

        options.addOption(Option.builder("wm")
                .longOpt("watermark-margin")
                .hasArg()
                .argName("像素")
                .desc("水印边距（默认 20）")
                .build());

        options.addOption(Option.builder("ws")
                .longOpt("watermark-size")
                .hasArg()
                .argName("字号")
                .desc("水印字体大小（默认 36）")
                .build());

        options.addOption(Option.builder("wf")
                .longOpt("watermark-font")
                .hasArg()
                .argName("字体名")
                .desc("水印字体名称（默认 Microsoft YaHei）")
                .build());

        options.addOption(Option.builder("wst")
                .longOpt("watermark-style")
                .hasArg()
                .argName("样式")
                .desc("水印字体样式: plain, bold, italic, bold-italic（默认 plain）")
                .build());

        options.addOption(Option.builder("wo")
                .longOpt("watermark-opacity")
                .hasArg()
                .argName("透明度")
                .desc("水印透明度 0.0-1.0（默认 0.7）")
                .build());

        options.addOption(Option.builder("help")
                .desc("显示帮助信息")
                .build());

        return options;
    }

    private static ProcessConfig parseArguments(String[] args, Options options) throws ParseException {
        CommandLineParser parser = new DefaultParser();
        CommandLine cmd = parser.parse(options, args);

        if (cmd.hasOption("help")) {
            printHelp(options);
            System.exit(0);
        }

        ProcessConfig config = new ProcessConfig();

        config.setInputDir(cmd.getOptionValue("input"));
        config.setOutputDir(cmd.getOptionValue("output"));

        if (cmd.hasOption("max-width")) {
            config.setMaxWidth(Integer.parseInt(cmd.getOptionValue("max-width")));
        }
        if (cmd.hasOption("max-height")) {
            config.setMaxHeight(Integer.parseInt(cmd.getOptionValue("max-height")));
        }

        if (cmd.hasOption("no-ratio")) {
            config.setKeepRatio(false);
        }

        if (cmd.hasOption("format")) {
            String format = cmd.getOptionValue("format").toLowerCase();
            switch (format) {
                case "jpg":
                case "jpeg":
                    config.setTargetFormat(ImageFormat.JPG);
                    break;
                case "png":
                    config.setTargetFormat(ImageFormat.PNG);
                    break;
                case "original":
                default:
                    config.setTargetFormat(ImageFormat.ORIGINAL);
                    break;
            }
        }

        if (cmd.hasOption("no-recursive")) {
            config.setRecursive(false);
        }

        if (cmd.hasOption("watermark-text")) {
            config.setEnableWatermark(true);
            config.setWatermarkText(cmd.getOptionValue("watermark-text"));
        }

        if (cmd.hasOption("watermark-position")) {
            String pos = cmd.getOptionValue("watermark-position").toLowerCase().replace("-", "_");
            try {
                config.setWatermarkPosition(WatermarkPosition.valueOf(pos.toUpperCase()));
            } catch (IllegalArgumentException e) {
                throw new ParseException("无效的水印位置: " + cmd.getOptionValue("watermark-position"));
            }
        }

        if (cmd.hasOption("watermark-margin")) {
            config.setWatermarkMargin(Integer.parseInt(cmd.getOptionValue("watermark-margin")));
        }

        String fontName = "Microsoft YaHei";
        int fontStyle = Font.PLAIN;
        int fontSize = 36;

        if (config.getWatermarkFont() != null) {
            fontName = config.getWatermarkFont().getName();
            fontStyle = config.getWatermarkFont().getStyle();
            fontSize = config.getWatermarkFont().getSize();
        }

        if (cmd.hasOption("watermark-font")) {
            fontName = cmd.getOptionValue("watermark-font");
        }

        if (cmd.hasOption("watermark-style")) {
            String style = cmd.getOptionValue("watermark-style").toLowerCase().replace("-", "_");
            try {
                FontStyle fontStyleEnum = FontStyle.valueOf(style.toUpperCase());
                switch (fontStyleEnum) {
                    case PLAIN:
                        fontStyle = Font.PLAIN;
                        break;
                    case BOLD:
                        fontStyle = Font.BOLD;
                        break;
                    case ITALIC:
                        fontStyle = Font.ITALIC;
                        break;
                    case BOLD_ITALIC:
                        fontStyle = Font.BOLD | Font.ITALIC;
                        break;
                }
            } catch (IllegalArgumentException e) {
                throw new ParseException("无效的字体样式: " + cmd.getOptionValue("watermark-style"));
            }
        }

        if (cmd.hasOption("watermark-size")) {
            fontSize = Integer.parseInt(cmd.getOptionValue("watermark-size"));
        }

        config.setWatermarkFont(new Font(fontName, fontStyle, fontSize));

        if (cmd.hasOption("watermark-opacity")) {
            float opacity = Float.parseFloat(cmd.getOptionValue("watermark-opacity"));
            if (opacity < 0 || opacity > 1) {
                throw new ParseException("透明度必须在 0.0 到 1.0 之间");
            }
            config.setWatermarkOpacity(opacity);
        }

        return config;
    }

    private static void executeProcessing(ProcessConfig config) {
        System.out.println(StringUtils.repeat("=", 60));
        System.out.println("图片批量处理工具");
        System.out.println(StringUtils.repeat("=", 60));
        System.out.println("输入目录: " + config.getInputDir());
        System.out.println("输出目录: " + config.getOutputDir());
        System.out.println("递归处理: " + (config.isRecursive() ? "是" : "否"));
        
        if (config.getMaxWidth() > 0 || config.getMaxHeight() > 0) {
            System.out.print("尺寸限制: ");
            if (config.getMaxWidth() > 0) {
                System.out.print("最大宽度 " + config.getMaxWidth() + "px");
            }
            if (config.getMaxHeight() > 0) {
                System.out.print((config.getMaxWidth() > 0 ? ", " : "") + "最大高度 " + config.getMaxHeight() + "px");
            }
            System.out.println(" (保持比例: " + (config.isKeepRatio() ? "是" : "否") + ")");
        }
        
        if (config.getTargetFormat() != ImageFormat.ORIGINAL) {
            System.out.println("格式转换: 转 " + config.getTargetFormat());
        }
        
        if (config.isEnableWatermark()) {
            System.out.println("水印文字: " + config.getWatermarkText());
            System.out.println("水印位置: " + config.getWatermarkPosition());
        }
        System.out.println(StringUtils.repeat("=", 60));
        System.out.println();

        System.out.println("正在扫描图片文件...");
        FileScanner scanner = new FileScanner(config);
        List<ImageFileInfo> imageFiles = scanner.scan();

        if (imageFiles.isEmpty()) {
            System.out.println("未找到支持的图片文件（jpg, jpeg, png）");
            return;
        }

        System.out.println("找到 " + imageFiles.size() + " 个图片文件");
        System.out.println();

        ErrorLogger errorLogger = new ErrorLogger(config.getOutputDir());
        ProgressMonitor progressMonitor = new ProgressMonitor(imageFiles.size());
        ImageProcessor processor = new ImageProcessor(config);

        for (ImageFileInfo fileInfo : imageFiles) {
            try {
                processor.processImage(fileInfo.getInputPath(), fileInfo.getOutputPath());
                progressMonitor.incrementSuccess();
            } catch (Exception e) {
                errorLogger.logError(fileInfo.getInputPath(), e);
                progressMonitor.incrementFailed();
            }
        }

        errorLogger.close();

        System.out.println();
        System.out.println(StringUtils.repeat("=", 60));
        System.out.println("处理完成！");
        System.out.println("总文件数: " + progressMonitor.getTotalFiles());
        System.out.println("成功: " + progressMonitor.getSuccessFiles());
        System.out.println("失败: " + progressMonitor.getFailedFiles());
        System.out.println("耗时: " + String.format("%.2f", progressMonitor.getElapsedTime() / 1000.0) + " 秒");
        
        if (progressMonitor.getFailedFiles() > 0) {
            System.out.println("错误日志: " + errorLogger.getLogFilePath());
        }
        System.out.println(StringUtils.repeat("=", 60));
    }

    private static void printHelp(Options options) {
        HelpFormatter formatter = new HelpFormatter();
        formatter.setWidth(100);
        
        System.out.println();
        System.out.println("用法:");
        System.out.println("  启动GUI界面:   java -jar image-processor.jar");
        System.out.println("  命令行模式:   java -jar image-processor.jar [选项]");
        System.out.println();
        System.out.println("示例:");
        System.out.println("  1. 启动图形界面（推荐）:");
        System.out.println("     java -jar image-processor.jar");
        System.out.println();
        System.out.println("  2. 批量压缩尺寸（保持比例）:");
        System.out.println("     java -jar image-processor.jar -i ./input -o ./output -w 1920 -h 1080");
        System.out.println();
        System.out.println("  3. 格式转换（PNG转JPG）:");
        System.out.println("     java -jar image-processor.jar -i ./input -o ./output -f jpg");
        System.out.println();
        System.out.println("  4. 添加文字水印（自定义字体）:");
        System.out.println("     java -jar image-processor.jar -i ./input -o ./output -wt \"我的水印\" ");
        System.out.println("        -wp bottom-right -wf \"Arial\" -wst bold -ws 48");
        System.out.println();
        System.out.println("  5. 综合应用（压缩+格式转换+水印）:");
        System.out.println("     java -jar image-processor.jar -i ./input -o ./output -w 1024 -f jpg ");
        System.out.println("        -wt \"版权所有\" -wf \"Microsoft YaHei\" -wst bold-italic");
        System.out.println();
        System.out.println("可用选项:");
        formatter.printHelp("java -jar image-processor.jar [选项]", "选项列表:", options, "", true);
        System.out.println();
    }
}
