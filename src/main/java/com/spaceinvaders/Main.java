package com.spaceinvaders;

import com.almasb.fxgl.dsl.FXGL;
import com.almasb.fxgl.entity.Entity;
import com.almasb.fxgl.app.GameApplication;
import com.almasb.fxgl.app.GameSettings;
import com.spaceinvaders.game.GameManager;
import com.spaceinvaders.game.CollisionManager;
import com.spaceinvaders.entities.Bullet;
import com.spaceinvaders.entities.Enemy;
import com.spaceinvaders.entities.Player;
import com.spaceinvaders.entities.Bullet;
import com.almasb.fxgl.input.UserAction;
import javafx.scene.paint.Color;
import javafx.scene.input.KeyCode;
import javafx.scene.control.Button;

import static com.almasb.fxgl.dsl.FXGL.*;

import java.util.*;


public class Main extends GameApplication {

    private GameManager gameManager;
    private CollisionManager collisionManager;

    private double shootTimer = 0;
    private final double shootInterval = 1.0;

    private List<Bullet> bullets = new ArrayList<>();

    private Player p;

    // Starting screen variables
    private boolean gameStarted = false;
    private javafx.scene.image.ImageView startBackground;
    private Button playButton;

    private final Random random = new Random();
    private final List<Bullet> enemyBullets = new ArrayList<>();
    private double enemyShootTimer = 0;
    private double nextShotDelay = randomDelay();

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

        showStartScreen();

    }



    private void showStartScreen() {

        startBackground = new javafx.scene.image.ImageView(
            FXGL.getAssetLoader().loadTexture("start_screen.png").getImage()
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

        playButton.setOnAction(event -> startGame());

        FXGL.getGameScene().addUINode(playButton);

    }

    private void startGame() {

        if (gameStarted) {
            return;
        }

        gameStarted = true;

        FXGL.getGameScene().removeUINode(startBackground);
        FXGL.getGameScene().removeUINode(playButton);

   
        gameManager = new GameManager();
        collisionManager = new CollisionManager(gameManager);

        for (int i = 0; i < 8; i++) {

            Enemy enemy = new Enemy(2);

            gameManager.addEnemy(enemy);

            int row = i / 4;
            int col = i % 4;

            double x = 270 + col * 110;
            double y = 80 + row * 90;

            Entity entity = FXGL.entityBuilder()
                .at(x, y)
                .viewWithBBox(
                    FXGL.texture("monster_" + (i + 1) + ".png", 50, 50)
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

        FXGL.entityBuilder()
            .view(bgTexture)
            .zIndex(-100)
            .buildAndAttach();


        gameManager.initializeEnemies();


        p = gameManager.addPlayer(375, 500);

    }


    @Override
    protected void initInput() {

        getInput().addAction(new UserAction("Move Left") {

            @Override
            protected void onAction() {

                if (gameStarted && p != null) {
                    p.moveLeft();
                }

            }

        }, KeyCode.LEFT);


        getInput().addAction(new UserAction("Move Right") {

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


        if (!gameStarted || gameManager == null || p == null) {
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


            enemyShootTimer += tpf;
            if (enemyShootTimer >= nextShotDelay) {
                enemyShootTimer = 0;

                nextShotDelay = randomDelay();

                var alive = gameManager.getEnemies().stream()
                        .filter(Enemy::alive).toList();
                if (!alive.isEmpty()  && enemyBullets.size() < 4) {
                    Enemy shooter = alive.get(random.nextInt(alive.size()));
                    Entity e = shooter.getEntity();
                    enemyBullets.add(new Bullet(
                            e.getX() + e.getWidth() / 2,
                            e.getY() + e.getHeight(),
                            true));
                }
            }

            // move, hit-check, cleanup
            Iterator<Bullet> enemyIterator = enemyBullets.iterator();
            while (enemyIterator.hasNext()) {
                Bullet b = enemyIterator.next();
                b.moveDown(tpf);

                if(collisionManager.checkCollision(b, p)){
                    enemyIterator.remove();
                }
                else if(b.isOffScreen()){
                    b.remove();
                    enemyIterator.remove();
                }
            }

    }


    public static void main(String[] args) {

        launch(args);

    }

}


