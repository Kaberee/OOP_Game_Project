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
import com.almasb.fxgl.input.UserAction;

import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;

import static com.almasb.fxgl.dsl.FXGL.*;
import java.util.*;




public class Main extends GameApplication {
    private GameManager gameManager;
    private double shootTimer = 0;
    private final double shootInterval = 1.0;
    private CollisionManager collisionManager;

    Player p;
    @Override 
    protected void initGame(){
        gameManager=new GameManager();
        collisionManager = new CollisionManager(gameManager);
          for(int i=0; i<8; i++){
            Enemy enemy=new Enemy(2); 
            gameManager.addEnemy(enemy); // Each enemy has 2 health points
int row = i / 4;
int col = i % 4;

double x = 270 + col * 110;
double y = 80 + row * 90;
Entity entity = FXGL.entityBuilder()
    .at(x, y)
    .viewWithBBox(FXGL.texture("monster_" + (i + 1) + ".png", 45, 45))
    .with(enemy)
    .buildAndAttach();
  

enemy.setFormation();

          }
        
          var bgTexture = FXGL.texture("bg2.jpg", FXGL.getAppWidth(), FXGL.getAppHeight());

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
                p.moveLeft();
            }
        }, KeyCode.LEFT);

        getInput().addAction(new UserAction("Move Right") {
            @Override
            protected void onAction() {
                p.moveRight();
            }
        }, KeyCode.RIGHT);

    }

@Override
    protected void initSettings(GameSettings settings) { //method to configure the game
        settings.setWidth(800);
        settings.setHeight(600);
        settings.setTitle("Space Invaders");
    }
    private final List<Bullet> bullets = new ArrayList<>();

    private boolean gameOver = false;

    private double damageCooldown = 0;
    private final double damageInterval = 1.0;
@Override
protected void onUpdate(double tpf) {

    damageCooldown -= tpf;

    if(gameOver) return;
    System.out.println("Player X: " + p.getPlayerWidth());

    gameManager.moveFormation(tpf);

    shootTimer += tpf;

    if (shootTimer >= shootInterval && p != null) {
        bullets.add(p.shoot());
        shootTimer = 0;
    }

    Iterator<Bullet> iterator = bullets.iterator();

    while (iterator.hasNext()) {

        Bullet b = iterator.next();
        b.moveUp();

        if (b.isOffScreen()) {
            b.remove();
            iterator.remove();
        }

        else {
            boolean collided = false;

            for (Enemy enemy : new ArrayList<>(gameManager.getEnemies())) {

                if (collisionManager.checkCollision(b, enemy)) {
                    iterator.remove();
                    collided = true;
                    break;
                }
            }
        }
    }

    for (Enemy enemy : new ArrayList<>(gameManager.getEnemies())) {
        if (collisionManager.checkCollision(p, enemy)) {

            if(damageCooldown <= 0) {
                p.damageIncurred(1);
                damageCooldown = damageInterval;
                javafx.scene.text.Text t1 = new javafx.scene.text.Text("HIT!!");

                if (p.getHealth() > 1) {
                    t1.setFont(javafx.scene.text.Font.font(36));
                    t1.setFill(Color.YELLOW);
                    FXGL.addUINode(t1, 400, 300);

                    FXGL.runOnce(() -> {
                        FXGL.removeUINode(t1);
                    }, javafx.util.Duration.seconds(0.5));
                }
            }
            if (!p.alive()) {
                gameOver = true;
                p.getEntity().removeFromWorld();

                javafx.scene.text.Text t = new javafx.scene.text.Text("GAME OVER");
                t.setFont(javafx.scene.text.Font.font(48));
                t.setFill(javafx.scene.paint.Color.RED);
                FXGL.addUINode(t, 270, 300);
            }
            break;
        }
    }
}

    public static void main(String[] args) {
        launch(args);
    }
}

