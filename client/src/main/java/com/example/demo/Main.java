package com.example.demo;

import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

public class Main extends Application {
    public static Connect connect;

    @Override
    public void start(Stage stage) throws IOException {
        try {
            connect = new Connect();
        } catch (IOException error) {
            Alert alert = new Alert(Alert.AlertType.ERROR, "请先启动健康记录服务端，再打开客户端。");
            alert.setTitle("无法连接");
            alert.setHeaderText("本机服务端连接失败");
            alert.showAndWait();
            return;
        }
        FXMLLoader loader = new FXMLLoader(getClass().getResource("ConnectSuccess.fxml"));
        stage.setTitle("连接成功");
        stage.setScene(new Scene(loader.load()));
        stage.show();
    }

    @Override
    public void stop() throws IOException {
        if (connect != null) {
            connect.close();
        }
    }
}
