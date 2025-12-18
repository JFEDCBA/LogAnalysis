package com.jc.loganalysis;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.web.WebView;
import com.jc.loganalysis.LLMService; // 确保这里引入了您的 Service
import javafx.stage.FileChooser;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;


public class HelloController {

    @FXML
    private TextArea logInputArea;

    @FXML
    private WebView resultWebView;

    @FXML
    private Button diagnoseButton;

    // 引入您的 Service
    private final LLMService service = new LLMService();

    @FXML
    public void onDiagnoseClicked() {
        String logText = logInputArea.getText();
        if (logText == null || logText.trim().isEmpty()) {
            return;
        }

        // 1. 界面反馈：禁用按钮，显示加载中
        diagnoseButton.setDisable(true);
        resultWebView.getEngine().loadContent(
                "<div style='text-align:center; padding-top:50px; font-family:\"Microsoft YaHei\"; color:#666;'>" +
                        "<h3>正在由 AI 专家诊断中...</h3><p>分析可能需要几秒钟</p></div>"
        );

        // 2. 启动线程进行诊断
        new Thread(() -> {
            try {
                // (1) 获取 AI 原始回复
                String rawResult = service.diagnose(logText);

                // (2) 手动清洗数据 (保留您之前的逻辑)
                String cleanBodyContent = rawResult
                        .replace("```html", "")
                        .replace("```", "")
                        .replaceAll("(?s)以上HTML代码.*", "")
                        .trim();

                // (3) 【关键修改】调用下面新写的辅助方法，生成带有漂亮 CSS 的完整 HTML
                String finalHtml = buildFullHtml(cleanBodyContent);

                // (4) 回到界面显示
                Platform.runLater(() -> {
                    resultWebView.getEngine().loadContent(finalHtml);
                });

            } catch (Exception e) {
                e.printStackTrace();
                Platform.runLater(() -> {
                    resultWebView.getEngine().loadContent("<h3 style='color:red;'>发生错误：Service 调用失败</h3>");
                });
            } finally {
                // 无论成功还是失败，最后都要恢复按钮
                Platform.runLater(() -> diagnoseButton.setDisable(false));
            }
        }).start();
    }

    /**
     * 🔴 新增的辅助方法：专门负责把内容包装成漂亮的 HTML
     * 把 CSS 样式写在这里，主方法就干净了
     */
    private String buildFullHtml(String bodyContent) {
        // 这里定义 CSS 样式
        // 这一段就是您刚才要求的样式：蓝色标题、灰色代码块
        String cssStyle = """
            <style>
                body { 
                    font-family: 'Segoe UI', 'Microsoft YaHei', sans-serif; 
                    line-height: 1.6; 
                    color: #333; 
                    background-color: #ffffff; 
                    padding: 20px;
                }
                /* 标题样式：蓝色下划线 */
                h3 { 
                    color: #2563eb; 
                    border-bottom: 2px solid #eff6ff; 
                    padding-bottom: 8px; 
                    margin-top: 25px; 
                    margin-bottom: 15px; 
                    font-size: 18px; 
                }
                /* 列表样式 */
                ul { padding-left: 20px; margin: 0; }
                li { margin-bottom: 8px; }
                
                /* 代码块样式：灰色背景，圆角 */
                pre { 
                    background-color: #f6f8fa; 
                    border: 1px solid #e1e4e8; 
                    border-radius: 6px; 
                    padding: 12px; 
                    font-family: 'Consolas', monospace; 
                    font-size: 13px; 
                    overflow-x: auto; 
                }
                code {
                    font-family: 'Consolas', monospace;
                    color: #d946ef; /* 代码文字紫红色 */
                }
                /* 强调文字样式 */
                b, strong { color: #d35400; }
            </style>
        """;

        // 拼接完整的 HTML
        // <meta charset='UTF-8'> 非常重要，防止中文乱码
        return "<html><head><meta charset='UTF-8'>" + cssStyle + "</head><body>" + bodyContent + "</body></html>";
    }

    @FXML
    public void onImportLog() {
        // 1. 创建文件选择器
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("选择异常日志文件");
        // 设置过滤器，只显示文本文件
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Log Files", "*.log", "*.txt"),
                new FileChooser.ExtensionFilter("All Files", "*.*")
        );

        // 2. 获取当前的 Stage (窗口)，以便弹窗显示在正中间
        Stage stage = (Stage) logInputArea.getScene().getWindow();
        File selectedFile = fileChooser.showOpenDialog(stage);

        // 3. 如果用户选了文件，就读取内容
        if (selectedFile != null) {
            try {
                String content = Files.readString(selectedFile.toPath());
                logInputArea.setText(content); // 填入输入框
            } catch (IOException e) {
                showErrorAlert("文件读取失败", e.getMessage());
            }
        }
    }

    /**
     * ✅ 功能实现：点击“设置”
     * 弹出一个简单的设置模态框（Mock）
     */
    @FXML
    public void onSettings() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("系统设置");
        alert.setHeaderText("大模型参数配置");
        alert.setContentText("当前模型: GPT-4o-mini\nAPI状态: 已连接\n\n(此功能为演示项，如需修改配置请编辑 config.properties)");
        alert.showAndWait();
    }

    // 辅助方法：弹错误框
    private void showErrorAlert(String header, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("错误");
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }
}