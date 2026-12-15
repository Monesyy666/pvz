package com.pvz.ui;

import com.pvz.config.GameConfig;
import com.pvz.core.GameManager;
import com.pvz.core.Projectile;
import com.pvz.core.Sun;
import com.pvz.core.SunManager;
import com.pvz.factory.PlantType;
import com.pvz.model.plant.Plant;
import com.pvz.model.zombie.Zombie;
import com.pvz.observer.GameEvent;
import com.pvz.observer.GameEventListener;
import com.pvz.render.AssetManager;
import com.pvz.render.JavaFXRendererAdapter;
import com.pvz.render.Renderer;

import javafx.animation.AnimationTimer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.Tooltip;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.EnumMap;
import java.util.Map;

/**
 * 游戏界面控制器 —— 负责搭建 JavaFX 场景、处理输入、驱动游戏循环与渲染。
 *
 * 它实现 GameEventListener（观察者），订阅游戏事件来更新状态栏与结算面板。
 * 界面美术来自 /images：开始菜单、植物卡片、结算面板等。
 */
public class GameController implements GameEventListener {

    private final GameManager game = GameManager.getInstance();
    private final SunManager sunManager = SunManager.getInstance();
    private final AssetManager assets = AssetManager.get();

    private Canvas canvas;
    private Renderer renderer;
    private Label sunLabel;
    private Label scoreLabel;
    private Label waveLabel;
    private PlantType selected = null;

    private StackPane overlay;
    private final ToggleGroup plantGroup = new ToggleGroup();
    private final Map<PlantType, ToggleButton> plantButtons = new EnumMap<>(PlantType.class);

    private AnimationTimer timer;
    private long lastMs = 0;

    public Scene buildScene() {
        canvas = new Canvas(GameConfig.SCENE_WIDTH, GameConfig.SCENE_HEIGHT);
        renderer = new JavaFXRendererAdapter(canvas.getGraphicsContext2D());

        sunLabel = new Label();
        scoreLabel = new Label();
        waveLabel = new Label();
        HBox toolbar = buildToolbar();

        overlay = new StackPane();
        overlay.setVisible(false);
        overlay.setMouseTransparent(true);
        overlay.setOnMousePressed(e -> e.consume());
        overlay.setOnMouseClicked(e -> e.consume());

        StackPane canvasPane = new StackPane(canvas);
        BorderPane root = new BorderPane();
        root.setTop(toolbar);
        root.setCenter(canvasPane);

        // 菜单/结算遮罩覆盖整个窗口，开始界面时把顶部阳光栏也盖住
        StackPane sceneRoot = new StackPane(root, overlay);
        Scene scene = new Scene(sceneRoot, GameConfig.SCENE_WIDTH, GameConfig.SCENE_HEIGHT + 60);

        canvas.setOnMouseClicked(e -> onCanvasClick(e.getX(), e.getY()));

        game.getEventBus().attach(this);
        refreshHud();
        showStartMenu();
        return scene;
    }

    private HBox buildToolbar() {
        HBox bar = new HBox(7);
        bar.setStyle("-fx-padding: 5 9 5 9; -fx-background-color: linear-gradient(to bottom, #5a3a21, #382312);"
                + " -fx-border-color: #23160b; -fx-border-width: 0 0 3 0;");
        bar.setAlignment(Pos.CENTER_LEFT);

        sunLabel.setStyle("-fx-text-fill: #ffe066; -fx-font-size: 15px; -fx-font-weight: bold;");
        scoreLabel.setStyle("-fx-text-fill: #a5d6a7; -fx-font-size: 15px; -fx-font-weight: bold;");
        waveLabel.setStyle("-fx-text-fill: #f1e2c0; -fx-font-size: 13px;");

        ImageView sunIcon = new ImageView(assets.image("sun.gif"));
        sunIcon.setFitWidth(34);
        sunIcon.setFitHeight(34);
        sunIcon.setPreserveRatio(true);
        bar.getChildren().add(sunIcon);
        bar.getChildren().add(sunLabel);
        bar.getChildren().add(scoreLabel);

        for (PlantType type : PlantType.values()) {
            bar.getChildren().add(makePlantButton(type));
        }

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        bar.getChildren().add(spacer);

        Button restart = new Button("重新开始");
        restart.setFocusTraversable(false);
        restart.setStyle("-fx-background-color: #7a4a24; -fx-text-fill: #ffeec2; -fx-background-radius: 4;"
                + " -fx-padding: 5 10 5 10; -fx-cursor: hand;");
        restart.setOnAction(e -> startNewGame());

        bar.getChildren().add(waveLabel);
        bar.getChildren().add(restart);
        return bar;
    }

    private ToggleButton makePlantButton(PlantType type) {
        ImageView card = new ImageView(assets.image(cardImage(type)));
        card.setFitHeight(42);
        card.setPreserveRatio(true);
        card.setSmooth(true);

        ToggleButton b = new ToggleButton(String.valueOf(type.cost()));
        b.setGraphic(card);
        b.setContentDisplay(ContentDisplay.LEFT);
        b.setToggleGroup(plantGroup);
        b.setUserData(type);
        b.setFocusTraversable(false);
        b.setTooltip(new Tooltip(type.label() + "  " + type.cost() + " 阳光"));
        b.setStyle(cardStyle(false));
        b.selectedProperty().addListener((obs, old, now) -> b.setStyle(cardStyle(now)));
        b.setOnAction(e -> selected = b.isSelected() ? type : null);
        plantButtons.put(type, b);
        return b;
    }

    private static String cardStyle(boolean selected) {
        return "-fx-background-color: " + (selected ? "#c8862a" : "#6b4423") + ";"
                + " -fx-text-fill: " + (selected ? "#ffffff" : "#ffe066") + ";"
                + " -fx-font-size: 12px; -fx-font-weight: bold;"
                + " -fx-padding: 2 7 2 2; -fx-background-radius: 5;"
                + " -fx-border-color: " + (selected ? "#ffe066" : "#2a1a0e") + ";"
                + " -fx-border-radius: 5; -fx-border-width: 2; -fx-cursor: hand;";
    }

    private static String cardImage(PlantType type) {
        return switch (type) {
            case SUNFLOWER -> "cards/card_sunflower.png";
            case PEASHOOTER -> "cards/card_peashooter.png";
            case SNOWPEA -> "cards/card_snowpea.png";
            case WALLNUT -> "cards/card_wallnut.png";
            case CHERRYBOMB -> "cards/card_cherrybomb.png";
        };
    }

    private void showStartMenu() {
        ImageView background = new ImageView(assets.image("screen/MainMenu.png"));
        // 按高度铺满整个窗口，左右各裁掉一点，避免露出顶部工具栏
        background.setFitHeight(GameConfig.SCENE_HEIGHT + 60);
        background.setPreserveRatio(true);
        background.setSmooth(true);

        Label title = new Label("植物大战僵尸");
        title.setStyle("-fx-font-size: 44px; -fx-font-weight: bold; -fx-text-fill: #ffe066;"
                + " -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.85), 10, 0.7, 3, 3);");
        StackPane.setAlignment(title, Pos.TOP_CENTER);
        StackPane.setMargin(title, new Insets(18, 0, 0, 0));

        Button start = new Button();
        ImageView startImage = new ImageView(assets.image("screen/StartButton.png"));
        startImage.setFitWidth(240);
        startImage.setPreserveRatio(true);
        startImage.setSmooth(true);
        start.setGraphic(startImage);
        start.setStyle("-fx-background-color: transparent; -fx-padding: 0;");
        start.setCursor(Cursor.HAND);
        start.setOnAction(e -> startNewGame());

        StackPane.setAlignment(start, Pos.BOTTOM_CENTER);
        StackPane.setMargin(start, new Insets(0, 0, 42, 0));

        overlay.getChildren().setAll(background, title, start);
        overlay.setVisible(true);
        overlay.setMouseTransparent(false);
    }

    private void showResult(String imageName, String message) {
        ImageView panel = new ImageView(assets.image(imageName));
        panel.setFitWidth(420);
        panel.setPreserveRatio(true);
        panel.setSmooth(true);

        Label msg = new Label(message);
        msg.setStyle("-fx-font-size: 19px; -fx-font-weight: bold; -fx-text-fill: #fff0c8;"
                + " -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.7), 6, 0.6, 1, 1);");

        Button again = new Button("再来一局");
        again.setStyle("-fx-background-color: #7a4a24; -fx-text-fill: #ffeec2; -fx-font-size: 15px;"
                + " -fx-background-radius: 6; -fx-padding: 7 20 7 20; -fx-cursor: hand;");
        again.setOnAction(e -> startNewGame());

        VBox box = new VBox(10, panel, msg, again);
        box.setAlignment(Pos.CENTER);
        StackPane dim = new StackPane(box);
        dim.setStyle("-fx-background-color: rgba(0,0,0,0.5);");
        dim.setPickOnBounds(true);

        overlay.getChildren().setAll(dim);
        overlay.setVisible(true);
        overlay.setMouseTransparent(false);
    }

    private void hideOverlay() {
        overlay.setVisible(false);
        overlay.setMouseTransparent(true);
        overlay.getChildren().clear();
    }

    private void startNewGame() {
        game.reset();
        game.start();
        selected = null;
        plantGroup.selectToggle(null);
        hideOverlay();
        refreshHud();
    }

    private void onCanvasClick(double x, double y) {
        if (y < GameConfig.LAWN_TOP) return; // 点在顶部装饰/工具栏区域

        // 先尝试收集阳光
        for (Sun s : game.getSuns()) {
            if (!s.isCollected() && s.contains(x, y)) {
                game.collectSun(s);
                refreshHud();
                return;
            }
        }

        if (selected == null) return;
        int row = (int) ((y - GameConfig.LAWN_TOP) / GameConfig.CELL_HEIGHT);
        int col = (int) (x / GameConfig.CELL_WIDTH);
        if (game.plant(selected, row, col)) {
            refreshHud();
        }
    }

    private void refreshHud() {
        sunLabel.setText("阳光: " + sunManager.getSun());
        scoreLabel.setText("得分: " + game.getScore());
        waveLabel.setText("波次: " + game.getCurrentWave() + "/" + GameConfig.TOTAL_WAVES);
    }

    public void startLoop() {
        timer = new AnimationTimer() {
            @Override
            public void handle(long nowNs) {
                long now = System.currentTimeMillis();
                if (lastMs == 0) lastMs = now;
                long delta = now - lastMs;
                lastMs = now;
                if (delta > 100) delta = 100; // 防止卡顿导致跳变

                game.update(now, delta);
                refreshHud();
                render();
            }
        };
        timer.start();
    }

    private void render() {
        renderer.clear();
        for (int r = 0; r < GameConfig.ROWS; r++) {
            for (int c = 0; c < GameConfig.COLS; c++) {
                renderer.drawCell(r, c);
            }
        }
        for (Plant p : game.getPlants()) renderer.drawPlant(p);
        for (Zombie z : game.getZombies()) renderer.drawZombie(z);
        for (Projectile p : game.getProjectiles()) renderer.drawProjectile(p);
        for (Sun s : game.getSuns()) if (!s.isCollected()) renderer.drawSun(s);
    }

    @Override
    public void onEvent(GameEvent event, Object data) {
        switch (event) {
            case GAME_OVER -> showResult("screen/GameLoose.png",
                    "得分 " + game.getScore() + "    波次 " + game.getCurrentWave() + "/" + GameConfig.TOTAL_WAVES);
            case GAME_WON -> showResult("screen/GameVictory.png",
                    "成功守住草坪！    得分 " + game.getScore());
            default -> { }
        }
    }
}
