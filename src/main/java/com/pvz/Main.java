package com.pvz;

import com.pvz.ui.GameController;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * 程序入口 —— 启动 JavaFX 应用。
 */
public class Main extends Application {

    @Override
    public void start(Stage stage) {
        GameController controller = new GameController();
        Scene scene = controller.buildScene();

        stage.setTitle("植物大战僵尸 - 面向对象开发技术课程项目");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();

        controller.startLoop();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
