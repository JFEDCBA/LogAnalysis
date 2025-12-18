module com.jc.loganalysis {
    requires javafx.fxml;
    requires javafx.web;      // 新增：允许使用 WebView
    requires okhttp3;         // 新增：允许使用 OkHttp
    requires com.google.gson; // 新增：允许使用 Gson
    requires java.sql;        // Gson 有时需要这个
    requires zai.sdk;
    requires atlantafx.base;

    opens com.jc.loganalysis to javafx.fxml, com.google.gson;
    exports com.jc.loganalysis;
}