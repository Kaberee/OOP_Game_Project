package com.spaceinvaders;
import com.almasb.fxgl.dsl.FXGL;
import com.almasb.fxgl.entity.Entity;
import com.almasb.fxgl.app.GameApplication;
import com.almasb.fxgl.app.GameSettings;
import com.spaceinvaders.game.GameManager;
import com.spaceinvaders.entities.Enemy;
import com.almasb.fxgl.input.UserAction;
import com.spaceinvaders.entity.Player;
import javafx.scene.input.KeyCode;
import static com.almasb.fxgl.dsl.FXGL.*;
import java.util.*;
import com.spaceinvaders.entity.Player;
import com.spaceinvaders.entity.Bullet;
import javafx.scene.paint.Color;


public class Main extends GameApplication {
    private GameManager gameManager;
    private double shootTimer = 0;
    private final double shootInterval = 1.0;

    Player p;
    @Override 
    protected void initGame(){
        gameManager=new GameManager();
          for(int i=0; i<8; i++){
            Enemy enemy=new Enemy(2); 
            gameManager.addEnemy(enemy); // Each enemy has 2 health points
int row = i / 4;
int col = i % 4;

double x = 270 + col * 110;
double y = 80 + row * 90;
Entity entity = FXGL.entityBuilder()
    .at(x, y)
    .view(FXGL.texture("monster_" + (i + 1) + ".png", 65, 65))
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
@Override
    protected void onUpdate(double tpf){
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
    }
    }

    public static void main(String[] args) {
        launch(args);
    }
}

