package com.spaceinvaders.ui;

import com.almasb.fxgl.dsl.FXGL;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.Node;

import java.util.ArrayList;
import java.util.List;

public class GameUI {

    private Text scoreText;
    private Text enemyHealthText;
    private Text playerHealthText;

    private Rectangle enemyHealthBar;
    private Rectangle playerHealthBar;

    private static final double BAR_WIDTH = 160;
    private static final double BAR_HEIGHT = 12;

    private final Color panelColor = Color.web("#170D35", 0.85);
    private final Color trackColor = Color.web("#39265E");
    private final Color cyan = Color.web("#40E0FF");
    private final Color magenta = Color.web("#FF4FD8");

    private List<Node> uiNodes = new ArrayList<>();

    private Rectangle createPanel(double x, double y,
                                  double width, double height) {

        Rectangle panel = new Rectangle(x, y, width, height);
        panel.setArcWidth(16);
        panel.setArcHeight(16);
        panel.setFill(panelColor);
        panel.setStroke(Color.web("#8B5CF6", 0.7));
        panel.setStrokeWidth(1.2);

        return panel;
    }

    private Rectangle createBar(double x, double y, Color color) {

        Rectangle bar = new Rectangle(x, y, BAR_WIDTH, BAR_HEIGHT);
        bar.setArcWidth(12);
        bar.setArcHeight(12);
        bar.setFill(color);

        return bar;
    }

    private Text createText(String value, double x, double y,
                            int size, Color color) {

        Text text = new Text(value);
        text.setX(x);
        text.setY(y);
        text.setFill(color);
        text.setFont(Font.font(
                "Consolas",
                FontWeight.BOLD,
                size
        ));

        return text;
    }

    private void addNode(Node node) {

        uiNodes.add(node);
        FXGL.getGameScene().addUINode(node);
    }

    public void initializeUI() {


        Rectangle scorePanel = createPanel(12, 10, 250, 100);

        scoreText = createText(
                "SCORE: 0",
                25, 40, 21, cyan
        );

   
        enemyHealthText = createText(
                "ENEMY SHIELD",
                25, 68, 13, Color.WHITE
        );

        Rectangle enemyTrack = createBar(
                25, 78, trackColor
        );

        enemyHealthBar = createBar(
                25, 78, magenta
        );

        Rectangle playerPanel = createPanel(
                565, 10, 220, 75
        );

        playerHealthText = createText(
                "PLAYER: 8/8",
                580, 38, 15, cyan
        );

        Rectangle playerTrack = createBar(
                580, 50, trackColor
        );

        playerHealthBar = createBar(
                580, 50, cyan
        );

        addNode(scorePanel);
        addNode(enemyTrack);
        addNode(playerTrack);
        addNode(enemyHealthBar);
        addNode(playerHealthBar);
        addNode(playerPanel);

        addNode(scoreText);
        addNode(enemyHealthText);
        addNode(playerHealthText);
    }

    public void updateScore(int score) {

        scoreText.setText("SCORE: " + score);
    }

    public void updateEnemyHealth(int currentHealth, int maxHealth) {

        double ratio = maxHealth > 0
                ? (double) currentHealth / maxHealth
                : 0;

        ratio = Math.max(0, Math.min(1, ratio));

        enemyHealthBar.setWidth(BAR_WIDTH * ratio);

        enemyHealthText.setText(
                "ENEMY SHIELD: " + currentHealth + "/" + maxHealth
        );
    }

    public void updatePlayerHealth(int currentHealth, int maxHealth) {

        double ratio = maxHealth > 0
                ? (double) currentHealth / maxHealth
                : 0;

        ratio = Math.max(0, Math.min(1, ratio));

        playerHealthBar.setWidth(BAR_WIDTH * ratio);

        playerHealthText.setText(
                "PLAYER: " + currentHealth + "/" + maxHealth
        );
    }

    public void removeUI() {

        for (Node node : uiNodes) {
            FXGL.getGameScene().removeUINode(node);
        }

        uiNodes.clear();
    }
}
