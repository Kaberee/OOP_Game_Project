package com.spaceinvaders;

import com.almasb.fxgl.dsl.FXGL;
import com.almasb.fxgl.entity.Entity;
import com.almasb.fxgl.app.GameApplication;
import com.almasb.fxgl.app.GameSettings;
import com.almasb.fxgl.input.UserAction;

import com.spaceinvaders.game.GameManager;
import com.spaceinvaders.game.CollisionManager;
import com.spaceinvaders.entities.Bullet;
import com.spaceinvaders.entities.Enemy;
import com.spaceinvaders.entities.Player;
import com.spaceinvaders.ui.GameUI;
import com.spaceinvaders.game.SoundManager;

import javafx.scene.paint.Color;
import javafx.scene.input.KeyCode;
import javafx.scene.control.Button;
import javafx.scene.text.Text;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.image.ImageView;
import javafx.scene.shape.Rectangle;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class Main extends GameApplication {

    private GameManager gameManager;
    private CollisionManager collisionManager;
    private GameUI gameUI;

    private double shootTimer = 0;
    private final double shootInterval = 1.0;

    private boolean gameEnded = false;
    private boolean gameStarted = false;

    private Entity backgroundEntity;

    private List<Bullet> bullets = new ArrayList<>();
    private List<Bullet> enemyBullets = new ArrayList<>();

    private Player p;

    private ImageView startBackground;
    private Button playButton;

    private final Random random = new Random();

    private double enemyShootTimer = 0;
    private double nextShotDelay = randomDelay();

    private Rectangle endOverlay;
    private Rectangle endPanel;

    private Text endTitle;
    private Text endSubtitle;
    private Text scoreLabel;
    private Text finalScoreText;
    private Text highScoreText;

    private int highScore = 0;

    private Button backToStartButton;

    private SoundManager soundManager;

    private double randomDelay() {
        return 1.4 + random.nextDouble() * 2.0;
    }

    @Override
    protected void initSettings(GameSettings settings) {

        settings.setWidth(800);
        settings.setHeight(600);
        settings.setTitle("Space Invaders");
    }

    @Override
    protected void initGame() {
        soundManager = new SoundManager();
        showStartScreen();
    }

    private void showStartScreen() {

        soundManager.stopMusic();
        soundManager.playStartingScreenSound();

        startBackground = new ImageView(
                FXGL.getAssetLoader()
                        .loadTexture("start_screen.png")
                        .getImage()
        );

        startBackground.setFitWidth(800);
        startBackground.setFitHeight(600);

        FXGL.getGameScene().addUINode(startBackground);

        playButton = new Button("");

        playButton.setPrefSize(260, 85);

        playButton.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-border-color: transparent;" +
                "-fx-padding: 0;"
        );

        playButton.setFocusTraversable(false);

        playButton.setLayoutX(270);
        playButton.setLayoutY(335);

        playButton.setOnAction(event -> {
            soundManager.playStartButton();
            startGame();
        });

        FXGL.getGameScene().addUINode(playButton);
    }

    private void startGame() {

        if (gameStarted) {
            return;
        }

        gameEnded = false;
        gameStarted = true;

        shootTimer = 0;
        enemyShootTimer = 0;
        nextShotDelay = randomDelay();

        bullets.clear();
        enemyBullets.clear();

        soundManager.stopMusic();
        soundManager.playBackgroundMusic();

        if (startBackground != null) {
            FXGL.getGameScene().removeUINode(startBackground);
        }

        if (playButton != null) {
            FXGL.getGameScene().removeUINode(playButton);
        }

        gameManager = new GameManager();
        collisionManager = new CollisionManager(gameManager, soundManager);

        for (int i = 0; i < 8; i++) {

            Enemy enemy = new Enemy(2);

            gameManager.addEnemy(enemy);

            int row = i / 4;
            int col = i % 4;

            double x = 270 + col * 110;
            double y = 130 + row * 90;

            FXGL.entityBuilder()
                    .at(x, y)
                    .viewWithBBox(
                            FXGL.texture(
                                    "monster_" + (i + 1) + ".png",
                                    50, 50
                            )
                    )
                    .with(enemy)
                    .buildAndAttach();

            enemy.setFormation();
        }

        var bgTexture = FXGL.texture(
                "bg2.jpg",
                FXGL.getAppWidth(),
                FXGL.getAppHeight()
        );

        backgroundEntity = FXGL.entityBuilder()
                .view(bgTexture)
                .zIndex(-100)
                .buildAndAttach();

        gameManager.initializeEnemies();

        p = gameManager.addPlayer(375, 500);

        gameUI = new GameUI();
        gameUI.initializeUI();

        gameUI.updatePlayerHealth(
                p.getHealth(),
                p.getInHealth()
        );

        gameUI.updateEnemyHealth(
                gameManager.getTotalEnemyHealth(),
                gameManager.getInitialTotalEnemyHealth()
        );
    }

    @Override
    protected void initInput() {

        FXGL.getInput().addAction(new UserAction("Move Left") {

            @Override
            protected void onAction() {

                if (gameStarted && p != null) {
                    p.moveLeft();
                }
            }

        }, KeyCode.LEFT);

        FXGL.getInput().addAction(new UserAction("Move Right") {

            @Override
            protected void onAction() {

                if (gameStarted && p != null) {
                    p.moveRight();
                }
            }

        }, KeyCode.RIGHT);
    }

    @Override
    protected void onUpdate(double tpf) {

        if (!gameStarted || gameEnded
                || gameManager == null || p == null) {
            return;
        }

        gameManager.moveFormation(tpf);

        shootTimer += tpf;

        if (shootTimer >= shootInterval) {

            bullets.add(p.shoot());

            shootTimer = 0;
        }

        Iterator<Bullet> iterator = bullets.iterator();

        while (iterator.hasNext()) {

            Bullet b = iterator.next();

            b.moveUp(tpf);

            if (b.isOffScreen()) {

                b.remove();
                iterator.remove();
            }

            else {

                for (Enemy enemy :
                        new ArrayList<>(gameManager.getEnemies())) {

                    if (collisionManager.checkCollision(b, enemy)) {

                        iterator.remove();
                        break;
                    }
                }
            }
        }

        gameUI.updateScore(gameManager.getScore());

        gameUI.updateEnemyHealth(
                gameManager.getTotalEnemyHealth(),
                gameManager.getInitialTotalEnemyHealth()
        );

        if (gameManager.getEnemies().isEmpty()) {

            showEndScreen(true);
            return;
        }

        enemyShootTimer += tpf;

        if (enemyShootTimer >= nextShotDelay) {

            enemyShootTimer = 0;
            nextShotDelay = randomDelay();

            var alive = gameManager.getEnemies().stream()
                    .filter(Enemy::alive)
                    .toList();

            if (!alive.isEmpty() && enemyBullets.size() < 4) {

                Enemy shooter = alive.get(
                        random.nextInt(alive.size())
                );

                Entity e = shooter.getEntity();

                enemyBullets.add(
                        new Bullet(
                                e.getX() + e.getWidth() / 2,
                                e.getY() + e.getHeight(),
                                true
                        )
                );
            }
        }

        Iterator<Bullet> enemyIterator = enemyBullets.iterator();

        while (enemyIterator.hasNext()) {

            Bullet b = enemyIterator.next();

            b.moveDown(tpf);

            if (collisionManager.checkCollision(b, p)) {

                enemyIterator.remove();

                if (p.getHealth() <= 0) {
                    soundManager.playGameOver();
                    showEndScreen(false);
                    return;
                }
            }

            else if (b.isOffScreen()) {

                b.remove();
                enemyIterator.remove();
            }
        }

        gameUI.updatePlayerHealth(
                p.getHealth(),
                p.getInHealth()
        );
    }

    private void centerText(Text text, double centerX) {

        text.applyCss();

        double textWidth = text.getLayoutBounds().getWidth();

        text.setX(centerX - textWidth / 2);
    }

    private void styleEndButton(Button button) {

        button.setPrefSize(240, 48);

        button.setFont(
                Font.font("Consolas", FontWeight.BOLD, 15)
        );

        button.setStyle(
                "-fx-background-color: #6633AA;" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 12;" +
                "-fx-border-radius: 12;" +
                "-fx-border-color: #40E0FF;" +
                "-fx-border-width: 1.5;" +
                "-fx-cursor: hand;"
        );

        button.setFocusTraversable(false);
    }

    private void showEndScreen(boolean won) {

        if (gameEnded) {
            return;
        }

        gameEnded = true;
        gameStarted = false;

        int currentScore = gameManager.getScore();

        if (currentScore > highScore) {
            highScore = currentScore;
        }

        if (gameUI != null) {
            gameUI.removeUI();
        }

        for (Bullet bullet : bullets) {
            bullet.remove();
        }

        for (Bullet bullet : enemyBullets) {
            bullet.remove();
        }

        bullets.clear();
        enemyBullets.clear();

        endOverlay = new Rectangle(0, 0, 800, 600);

        endOverlay.setFill(
                Color.web("#050214", 0.88)
        );

        FXGL.getGameScene().addUINode(endOverlay);

        endPanel = new Rectangle(200, 95, 400, 410);

        endPanel.setArcWidth(30);
        endPanel.setArcHeight(30);

        endPanel.setFill(
                Color.web("#170D35")
        );

        endPanel.setStroke(
                won
                        ? Color.web("#40E0FF")
                        : Color.web("#FF4FD8")
        );

        endPanel.setStrokeWidth(2.5);

        FXGL.getGameScene().addUINode(endPanel);

        endTitle = new Text(
                won ? "YOU WIN!" : "GAME OVER"
        );

        endTitle.setFont(
                Font.font("Consolas", FontWeight.BOLD, 42)
        );

        endTitle.setFill(
                won ? Color.CYAN : Color.MAGENTA
        );

        centerText(endTitle, 400);
        endTitle.setY(195);

        FXGL.getGameScene().addUINode(endTitle);

        if (!won) {
            soundManager.stopMusic();
        }

        endSubtitle = new Text(
                won
                        ? "MISSION COMPLETED!"
                        : "YOUR SHIP HAS BEEN DESTROYED"
        );

        endSubtitle.setFont(
                Font.font("Consolas", FontWeight.BOLD, 13)
        );

        endSubtitle.setFill(Color.WHITE);

        centerText(endSubtitle, 400);
        endSubtitle.setY(245);

        FXGL.getGameScene().addUINode(endSubtitle);

        scoreLabel = new Text("FINAL SCORE");

        scoreLabel.setFont(
                Font.font("Consolas", FontWeight.BOLD, 16)
        );

        scoreLabel.setFill(
                Color.web("#40E0FF")
        );

        centerText(scoreLabel, 400);
        scoreLabel.setY(305);

        FXGL.getGameScene().addUINode(scoreLabel);

        finalScoreText = new Text(
                String.valueOf(gameManager.getScore())
        );

        finalScoreText.setFont(
                Font.font("Consolas", FontWeight.BOLD, 48)
        );

        finalScoreText.setFill(Color.WHITE);

        centerText(finalScoreText, 400);
        finalScoreText.setY(365);

        FXGL.getGameScene().addUINode(finalScoreText);

      
        {

            highScoreText = new Text(
                    "HIGH SCORE: " + highScore
            );

            highScoreText.setFont(
                    Font.font("Consolas", FontWeight.BOLD, 19)
            );

            highScoreText.setFill(
                    Color.web("#FF4FD8")
            );

            centerText(highScoreText, 400);
            highScoreText.setY(400);

            FXGL.getGameScene().addUINode(highScoreText);
        }

        backToStartButton = new Button("BACK TO MAIN MENU");

        styleEndButton(backToStartButton);

        backToStartButton.setLayoutX(280);
        backToStartButton.setLayoutY(420);

        backToStartButton.setOnAction(
                event -> returnToStartScreen()
        );

        FXGL.getGameScene().addUINode(backToStartButton);
    }

    private void returnToStartScreen() {

        if (endOverlay != null) {
            FXGL.getGameScene().removeUINode(endOverlay);
        }

        if (endPanel != null) {
            FXGL.getGameScene().removeUINode(endPanel);
        }

        if (endTitle != null) {
            FXGL.getGameScene().removeUINode(endTitle);
        }

        if (endSubtitle != null) {
            FXGL.getGameScene().removeUINode(endSubtitle);
        }

        if (scoreLabel != null) {
            FXGL.getGameScene().removeUINode(scoreLabel);
        }

        if (finalScoreText != null) {
            FXGL.getGameScene().removeUINode(finalScoreText);
        }

        if (highScoreText != null) {
            FXGL.getGameScene().removeUINode(highScoreText);
        }

        if (backToStartButton != null) {
            FXGL.getGameScene().removeUINode(backToStartButton);
        }

        if (backgroundEntity != null) {
            backgroundEntity.removeFromWorld();
        }

        if (gameManager != null) {

            for (Enemy enemy :
                    new ArrayList<>(gameManager.getEnemies())) {

                enemy.getEntity().removeFromWorld();
            }
        }

        if (p != null) {
            p.getEntity().removeFromWorld();
        }

        for (Bullet bullet : bullets) {
            bullet.remove();
        }

        for (Bullet bullet : enemyBullets) {
            bullet.remove();
        }

        bullets.clear();
        enemyBullets.clear();

        if (gameUI != null) {
            gameUI.removeUI();
        }

        gameManager = null;
        collisionManager = null;
        gameUI = null;

        p = null;
        backgroundEntity = null;

        endOverlay = null;
        endPanel = null;

        endTitle = null;
        endSubtitle = null;
        scoreLabel = null;
        finalScoreText = null;
        highScoreText = null;

        backToStartButton = null;

        startBackground = null;
        playButton = null;

        shootTimer = 0;
        enemyShootTimer = 0;
        nextShotDelay = randomDelay();

        gameEnded = false;
        gameStarted = false;

        showStartScreen();
    }

    public static void main(String[] args) {
        launch(args);
    }
}




