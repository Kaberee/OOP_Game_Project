package com.spaceinvaders.game;

import com.almasb.fxgl.dsl.FXGL;
import com.spaceinvaders.entities.Bullet;
import com.spaceinvaders.entities.Enemy;
import com.spaceinvaders.entities.Player;
import java.util.*;



public class CollisionManager {
    private GameManager gameManager;
    public CollisionManager(GameManager gameManager) {
    this.gameManager = gameManager;
}


    public boolean collides(double ax, double ay,double aw, double ah, double bx, double by
    ,double bw, double bh){
    return ax + aw > bx && ax < bx + bw && ay < by + bh && ay + ah > by;
    }
    public boolean checkCollision(Bullet bullet, Enemy enemy) {
 

    var ee = enemy.getEntity();

    if (collides(bullet.getBulletX(), bullet.getBulletY(), bullet.getWidth(), bullet.getHeight(),
            ee.getX(), ee.getY(), ee.getWidth(), ee.getHeight())) {

        enemy.damageIncurred(1);
        bullet.remove();

        if (!enemy.alive()) {
            gameManager.removeEnemy(enemy);
            enemy.getEntity().removeFromWorld();
        }

        System.out.println("Bullet: " + bullet.getWidth() + "x" + bullet.getHeight() +
                " | Enemy: " + ee.getWidth() + "x" + ee.getHeight());


        return true;
    }

    return false;
}

public boolean checkCollision(Player player, Enemy enemy){
        var pe = player.getEntity();
        var ee = enemy.getEntity();

        if(collides(pe.getX(), pe.getY(), pe.getWidth(), pe.getHeight(),
                ee.getX(), ee.getY(), ee.getWidth(), ee.getHeight())){
            System.out.println("HIT! Player health: " + player.getHealth());

            return true;
        }
    FXGL.getDialogService().showMessageBox("Game Over!", () -> FXGL.getGameController().exit());
    return false;
}

    public boolean checkCollision(Bullet bullet, Player player) {

        var be = bullet.getEntity();
        var pe = player.getEntity();

        if (collides(
                be.getX(), be.getY(), be.getWidth(), be.getHeight(),
                pe.getX(), pe.getY(), pe.getWidth(), pe.getHeight())) {
            System.out.println("HIT! Player health: " + player.getHealth());

            player.damageIncurred(1);
            bullet.remove();

            return true;
        }

        if (player.getHealth() <= 0) { // or !player.alive()
            System.out.println("GAME OVER!");
            player.getEntity().removeFromWorld();
            FXGL.getDialogService().showMessageBox("Game Over!", () -> FXGL.getGameController().exit());
        }

        return false;
    }

    }

    
