package com.qianshi.image.gui;

import com.qianshi.image.config.ImageFormat;
import com.qianshi.image.config.ProcessConfig;
import com.qianshi.image.config.WatermarkPosition;
import com.qianshi.image.monitor.ErrorLogger;
import com.qianshi.image.monitor.ProgressMonitor;
import com.qianshi.image.processor.ImageProcessor;
import com.qianshi.image.scanner.FileScanner;
import com.qianshi.image.scanner.ImageFileInfo;
import org.apache.commons.lang3.StringUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.filechooser.FileSystemView;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ImageProcessorGUI extends JFrame {

    private JTextField txtInputDir;
    private JTextField txtOutputDir;
    private JCheckBox chkRecursive;
    private JCheckBox chkEnableResize;
    private JSpinner spnMaxWidth;
    private JSpinner spnMaxHeight;
    private JCheckBox chkKeepRatio;
    private JComboBox<String> cboTargetFormat;
    private JCheckBox chkEnableWatermark;
    private JTextField txtWatermarkText;
    private JComboBox<String> cboWatermarkPosition;
    private JSpinner spnWatermarkMargin;
    private JSpinner spnWatermarkSize;
    private JComboBox<String> cboWatermarkFont;
    private JComboBox<String> cboWatermarkStyle;
    private JSpinner spnWatermarkOpacity;
    private JProgressBar progressBar;
    private JTextArea txtLog;
    private JButton btnStart;
    private JButton btnCancel;
    
    private ExecutorService executorService;
    private volatile boolean isProcessing = false;

    public ImageProcessorGUI() {
        initUI();
        executorService = Executors.newSingleThreadExecutor();
    }

    private void initUI() {
        setTitle("图片批量处理工具");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(650, 750);
        setMinimumSize(new Dimension(600, 700));
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel topPanel = createDirectoryPanel();
        JPanel centerPanel = createConfigPanel();
        JPanel bottomPanel = createProgressPanel();

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private JPanel createDirectoryPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "目录设置", 
                TitledBorder.LEFT, TitledBorder.TOP));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        panel.add(new JLabel("输入目录:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        txtInputDir = new JTextField();
        panel.add(txtInputDir, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        JButton btnInputBrowse = new JButton("浏览...");
        btnInputBrowse.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                browseDirectory(txtInputDir, "选择输入目录");
            }
        });
        panel.add(btnInputBrowse, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        panel.add(new JLabel("输出目录:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        txtOutputDir = new JTextField();
        panel.add(txtOutputDir, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        JButton btnOutputBrowse = new JButton("浏览...");
        btnOutputBrowse.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                browseDirectory(txtOutputDir, "选择输出目录");
            }
        });
        panel.add(btnOutputBrowse, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 3;
        chkRecursive = new JCheckBox("递归处理子文件夹", true);
        panel.add(chkRecursive, gbc);

        return panel;
    }

    private JPanel createConfigPanel() {
        JPanel panel = new JPanel(new GridLayout(3, 1, 10, 10));

        JPanel resizePanel = createResizePanel();
        JPanel formatPanel = createFormatPanel();
        JPanel watermarkPanel = createWatermarkPanel();

        panel.add(resizePanel);
        panel.add(formatPanel);
        panel.add(watermarkPanel);

        return panel;
    }

    private JPanel createResizePanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "尺寸设置", 
                TitledBorder.LEFT, TitledBorder.TOP));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 4;
        chkEnableResize = new JCheckBox("启用尺寸限制（超出则压缩）");
        chkEnableResize.setSelected(true);
        panel.add(chkEnableResize, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        gbc.weightx = 0;
        panel.add(new JLabel("最大宽度:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.3;
        spnMaxWidth = new JSpinner(new SpinnerNumberModel(1920, 1, 9999, 1));
        panel.add(spnMaxWidth, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        panel.add(new JLabel("  最大高度:"), gbc);

        gbc.gridx = 3;
        gbc.weightx = 0.3;
        spnMaxHeight = new JSpinner(new SpinnerNumberModel(1080, 1, 9999, 1));
        panel.add(spnMaxHeight, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 4;
        chkKeepRatio = new JCheckBox("保持原始宽高比", true);
        panel.add(chkKeepRatio, gbc);

        return panel;
    }

    private JPanel createFormatPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "格式转换", 
                TitledBorder.LEFT, TitledBorder.TOP));

        panel.add(new JLabel("目标格式:"));
        cboTargetFormat = new JComboBox<String>(new String[]{
                "保持原格式", "JPG", "PNG"
        });
        cboTargetFormat.setPreferredSize(new Dimension(150, 30));
        panel.add(cboTargetFormat);

        panel.add(new JLabel("  （JPG ↔ PNG 双向转换）"));

        return panel;
    }

    private JPanel createWatermarkPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "水印设置", 
                TitledBorder.LEFT, TitledBorder.TOP));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(3, 5, 3, 5);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 6;
        chkEnableWatermark = new JCheckBox("启用水印");
        chkEnableWatermark.setSelected(false);
        panel.add(chkEnableWatermark, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        gbc.weightx = 0;
        panel.add(new JLabel("水印文字:"), gbc);

        gbc.gridx = 1;
        gbc.gridwidth = 5;
        gbc.weightx = 1.0;
        txtWatermarkText = new JTextField("我的水印");
        panel.add(txtWatermarkText, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 2;
        gbc.gridx = 0;
        gbc.weightx = 0;
        panel.add(new JLabel("位置:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.2;
        cboWatermarkPosition = new JComboBox<String>(new String[]{
                "左上", "上中", "右上", "左中", "居中", "右中", "左下", "下中", "右下"
        });
        cboWatermarkPosition.setSelectedItem("右下");
        panel.add(cboWatermarkPosition, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        panel.add(new JLabel("  边距:"), gbc);

        gbc.gridx = 3;
        gbc.weightx = 0.1;
        spnWatermarkMargin = new JSpinner(new SpinnerNumberModel(20, 0, 500, 1));
        panel.add(spnWatermarkMargin, gbc);

        gbc.gridx = 4;
        gbc.weightx = 0;
        panel.add(new JLabel("  透明度:"), gbc);

        gbc.gridx = 5;
        gbc.weightx = 0.1;
        spnWatermarkOpacity = new JSpinner(new SpinnerNumberModel(0.7, 0.0, 1.0, 0.1));
        panel.add(spnWatermarkOpacity, gbc);

        gbc.gridy = 3;
        gbc.gridx = 0;
        gbc.weightx = 0;
        panel.add(new JLabel("字体:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.2;
        GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
        String[] fontNames = ge.getAvailableFontFamilyNames();
        cboWatermarkFont = new JComboBox<String>(fontNames);
        cboWatermarkFont.setSelectedItem("Microsoft YaHei");
        panel.add(cboWatermarkFont, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        panel.add(new JLabel("  样式:"), gbc);

        gbc.gridx = 3;
        gbc.weightx = 0.1;
        cboWatermarkStyle = new JComboBox<String>(new String[]{
                "普通", "粗体", "斜体", "粗斜体"
        });
        panel.add(cboWatermarkStyle, gbc);

        gbc.gridx = 4;
        gbc.weightx = 0;
        panel.add(new JLabel("  字号:"), gbc);

        gbc.gridx = 5;
        gbc.weightx = 0.1;
        spnWatermarkSize = new JSpinner(new SpinnerNumberModel(36, 8, 200, 1));
        panel.add(spnWatermarkSize, gbc);

        return panel;
    }

    private JPanel createProgressPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(5, 0, 0, 0));

        JPanel progressTopPanel = new JPanel(new BorderLayout(5, 5));
        progressBar = new JProgressBar();
        progressBar.setStringPainted(true);
        progressTopPanel.add(progressBar, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        btnStart = new JButton("开始处理");
        btnStart.setPreferredSize(new Dimension(100, 35));
        btnCancel = new JButton("取消");
        btnCancel.setPreferredSize(new Dimension(100, 35));
        btnCancel.setEnabled(false);

        btnStart.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                startProcessing();
            }
        });

        btnCancel.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cancelProcessing();
            }
        });

        buttonPanel.add(btnStart);
        buttonPanel.add(btnCancel);
        progressTopPanel.add(buttonPanel, BorderLayout.EAST);

        JPanel logPanel = new JPanel(new BorderLayout());
        logPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "处理日志", 
                TitledBorder.LEFT, TitledBorder.TOP));

        txtLog = new JTextArea();
        txtLog.setEditable(false);
        txtLog.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(txtLog);
        scrollPane.setPreferredSize(new Dimension(600, 150));
        logPanel.add(scrollPane, BorderLayout.CENTER);

        panel.add(progressTopPanel, BorderLayout.NORTH);
        panel.add(logPanel, BorderLayout.CENTER);

        return panel;
    }

    private void browseDirectory(JTextField textField, String title) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle(title);
        fileChooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        fileChooser.setFileSystemView(FileSystemView.getFileSystemView());

        String currentPath = textField.getText().trim();
        if (!currentPath.isEmpty()) {
            File currentDir = new File(currentPath);
            if (currentDir.exists() && currentDir.isDirectory()) {
                fileChooser.setCurrentDirectory(currentDir);
            }
        }

        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            textField.setText(fileChooser.getSelectedFile().getAbsolutePath());
        }
    }

    private void appendLog(String message) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                txtLog.append(message + "\n");
                txtLog.setCaretPosition(txtLog.getDocument().getLength());
            }
        });
    }

    private void startProcessing() {
        final ProcessConfig config = collectConfig();
        if (config == null) {
            return;
        }

        isProcessing = true;
        setComponentsEnabled(false);
        txtLog.setText("");
        progressBar.setValue(0);
        progressBar.setString("准备中...");

        executorService.execute(new Runnable() {
            @Override
            public void run() {
                processImages(config);
            }
        });
    }

    private void processImages(ProcessConfig config) {
        try {
            appendLog(StringUtils.repeat("=", 50));
            appendLog("开始处理图片...");
            appendLog("输入目录: " + config.getInputDir());
            appendLog("输出目录: " + config.getOutputDir());
            appendLog(StringUtils.repeat("=", 50));

            FileScanner scanner = new FileScanner(config);
            List<ImageFileInfo> imageFiles = scanner.scan();

            if (imageFiles.isEmpty()) {
                appendLog("未找到支持的图片文件（jpg, jpeg, png）");
                return;
            }

            appendLog("找到 " + imageFiles.size() + " 个图片文件");
            appendLog("");

            final GUIMonitor monitor = new GUIMonitor(imageFiles.size(), progressBar, this);
            ErrorLogger errorLogger = new ErrorLogger(config.getOutputDir());
            ImageProcessor processor = new ImageProcessor(config);

            for (ImageFileInfo fileInfo : imageFiles) {
                if (!isProcessing) {
                    appendLog("用户取消处理");
                    break;
                }

                try {
                    appendLog("处理中: " + fileInfo.getRelativePath() + File.separator + 
                            new File(fileInfo.getInputPath()).getName());
                    processor.processImage(fileInfo.getInputPath(), fileInfo.getOutputPath());
                    monitor.incrementSuccess();
                } catch (Exception e) {
                    errorLogger.logError(fileInfo.getInputPath(), e);
                    monitor.incrementFailed();
                    appendLog("处理失败: " + e.getMessage());
                }
            }

            errorLogger.close();

            appendLog("");
            appendLog(StringUtils.repeat("=", 50));
            appendLog("处理完成！");
            appendLog("总文件数: " + monitor.getTotalFiles());
            appendLog("成功: " + monitor.getSuccessFiles());
            appendLog("失败: " + monitor.getFailedFiles());
            appendLog("耗时: " + String.format("%.2f", monitor.getElapsedTime() / 1000.0) + " 秒");
            
            if (monitor.getFailedFiles() > 0) {
                appendLog("错误日志: " + errorLogger.getLogFilePath());
            }
            appendLog(StringUtils.repeat("=", 50));

        } catch (Exception e) {
            appendLog("处理过程中发生错误: " + e.getMessage());
            e.printStackTrace();
        } finally {
            SwingUtilities.invokeLater(new Runnable() {
                @Override
                public void run() {
                    setComponentsEnabled(true);
                    isProcessing = false;
                }
            });
        }
    }

    private void cancelProcessing() {
        isProcessing = false;
        btnCancel.setEnabled(false);
        appendLog("正在取消...");
    }

    private void setComponentsEnabled(boolean enabled) {
        txtInputDir.setEnabled(enabled);
        txtOutputDir.setEnabled(enabled);
        chkRecursive.setEnabled(enabled);
        chkEnableResize.setEnabled(enabled);
        spnMaxWidth.setEnabled(enabled && chkEnableResize.isSelected());
        spnMaxHeight.setEnabled(enabled && chkEnableResize.isSelected());
        chkKeepRatio.setEnabled(enabled);
        cboTargetFormat.setEnabled(enabled);
        chkEnableWatermark.setEnabled(enabled);
        txtWatermarkText.setEnabled(enabled && chkEnableWatermark.isSelected());
        cboWatermarkPosition.setEnabled(enabled && chkEnableWatermark.isSelected());
        spnWatermarkMargin.setEnabled(enabled && chkEnableWatermark.isSelected());
        spnWatermarkOpacity.setEnabled(enabled && chkEnableWatermark.isSelected());
        cboWatermarkFont.setEnabled(enabled && chkEnableWatermark.isSelected());
        cboWatermarkStyle.setEnabled(enabled && chkEnableWatermark.isSelected());
        spnWatermarkSize.setEnabled(enabled && chkEnableWatermark.isSelected());
        btnStart.setEnabled(enabled);
        btnCancel.setEnabled(!enabled);
    }

    private ProcessConfig collectConfig() {
        ProcessConfig config = new ProcessConfig();

        String inputDir = txtInputDir.getText().trim();
        if (inputDir.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请选择输入目录！", "错误", JOptionPane.ERROR_MESSAGE);
            return null;
        }
        File inputFile = new File(inputDir);
        if (!inputFile.exists() || !inputFile.isDirectory()) {
            JOptionPane.showMessageDialog(this, "输入目录不存在或不是有效目录！", "错误", JOptionPane.ERROR_MESSAGE);
            return null;
        }
        config.setInputDir(inputDir);

        String outputDir = txtOutputDir.getText().trim();
        if (outputDir.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请选择输出目录！", "错误", JOptionPane.ERROR_MESSAGE);
            return null;
        }
        config.setOutputDir(outputDir);

        config.setRecursive(chkRecursive.isSelected());

        if (chkEnableResize.isSelected()) {
            config.setMaxWidth((Integer) spnMaxWidth.getValue());
            config.setMaxHeight((Integer) spnMaxHeight.getValue());
        } else {
            config.setMaxWidth(-1);
            config.setMaxHeight(-1);
        }
        config.setKeepRatio(chkKeepRatio.isSelected());

        String format = (String) cboTargetFormat.getSelectedItem();
        if ("JPG".equals(format)) {
            config.setTargetFormat(ImageFormat.JPG);
        } else if ("PNG".equals(format)) {
            config.setTargetFormat(ImageFormat.PNG);
        } else {
            config.setTargetFormat(ImageFormat.ORIGINAL);
        }

        config.setEnableWatermark(chkEnableWatermark.isSelected());
        if (chkEnableWatermark.isSelected()) {
            config.setWatermarkText(txtWatermarkText.getText().trim());
            
            String pos = (String) cboWatermarkPosition.getSelectedItem();
            WatermarkPosition[] positions = {
                    WatermarkPosition.TOP_LEFT, WatermarkPosition.TOP_CENTER, WatermarkPosition.TOP_RIGHT,
                    WatermarkPosition.CENTER_LEFT, WatermarkPosition.CENTER, WatermarkPosition.CENTER_RIGHT,
                    WatermarkPosition.BOTTOM_LEFT, WatermarkPosition.BOTTOM_CENTER, WatermarkPosition.BOTTOM_RIGHT
            };
            int posIndex = cboWatermarkPosition.getSelectedIndex();
            if (posIndex >= 0 && posIndex < positions.length) {
                config.setWatermarkPosition(positions[posIndex]);
            }

            config.setWatermarkMargin((Integer) spnWatermarkMargin.getValue());

            String fontName = (String) cboWatermarkFont.getSelectedItem();
            String styleStr = (String) cboWatermarkStyle.getSelectedItem();
            int fontStyle = Font.PLAIN;
            if ("粗体".equals(styleStr)) fontStyle = Font.BOLD;
            else if ("斜体".equals(styleStr)) fontStyle = Font.ITALIC;
            else if ("粗斜体".equals(styleStr)) fontStyle = Font.BOLD | Font.ITALIC;
            int fontSize = (Integer) spnWatermarkSize.getValue();
            config.setWatermarkFont(new Font(fontName, fontStyle, fontSize));

            config.setWatermarkOpacity(((Double) spnWatermarkOpacity.getValue()).floatValue());
        }

        return config;
    }

    private static class GUIMonitor {
        private final ProgressMonitor monitor;
        private final JProgressBar progressBar;
        private final ImageProcessorGUI gui;

        public GUIMonitor(int totalFiles, JProgressBar progressBar, ImageProcessorGUI gui) {
            this.monitor = new ProgressMonitor(totalFiles);
            this.progressBar = progressBar;
            this.gui = gui;
        }

        public void incrementSuccess() {
            monitor.incrementSuccess();
            updateProgress();
        }

        public void incrementFailed() {
            monitor.incrementFailed();
            updateProgress();
        }

        private void updateProgress() {
            SwingUtilities.invokeLater(new Runnable() {
                @Override
                public void run() {
                    int percent = (int) ((double) monitor.getProcessedFiles() / monitor.getTotalFiles() * 100);
                    progressBar.setValue(percent);
                    progressBar.setString(monitor.getProcessedFiles() + "/" + monitor.getTotalFiles() + 
                            " (成功:" + monitor.getSuccessFiles() + " 失败:" + monitor.getFailedFiles() + ")");
                }
            });
        }

        public int getTotalFiles() { return monitor.getTotalFiles(); }
        public int getSuccessFiles() { return monitor.getSuccessFiles(); }
        public int getFailedFiles() { return monitor.getFailedFiles(); }
        public long getElapsedTime() { return monitor.getElapsedTime(); }
    }
}
