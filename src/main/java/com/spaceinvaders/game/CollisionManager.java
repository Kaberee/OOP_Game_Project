package com.spaceinvaders.game;

import com.almasb.fxgl.dsl.FXGL;
import com.spaceinvaders.entities.Bullet;
import com.spaceinvaders.entities.Enemy;
import com.spaceinvaders.entities.Player;

public class CollisionManager {
    private SoundManager soundManager;

    private GameManager gameManager;

    public CollisionManager(GameManager gameManager, SoundManager soundManager) {

        this.gameManager = gameManager;
        this.soundManager = soundManager;
    }

    public boolean collides(double ax, double ay, double aw, double ah,
                            double bx, double by, double bw, double bh) {
        return ax + aw > bx && ax < bx + bw
                && ay < by + bh && ay + ah > by;
    }

    // Bullet hits enemy
    public boolean checkCollision(Bullet bullet, Enemy enemy) {

        var ee = enemy.getEntity();

        if (collides(bullet.getBulletX(), bullet.getBulletY(),
                bullet.getWidth(), bullet.getHeight(),
                ee.getX(), ee.getY(), ee.getWidth(), ee.getHeight())) {

            enemy.damageIncurred(1);
            gameManager.registerEnemyHit();
            bullet.remove();
            soundManager.playPlayerCollision();

            if (!enemy.alive()) {
                gameManager.removeEnemy(enemy);
                enemy.getEntity().removeFromWorld();
            }

            return true;
        }

        return false;
    }

    public boolean checkCollision(Player player, Enemy enemy) {

        var pe = player.getEntity();
        var ee = enemy.getEntity();

        if (collides(pe.getX(), pe.getY(), pe.getWidth(), pe.getHeight(),
                ee.getX(), ee.getY(), ee.getWidth(), ee.getHeight())) {

            return true;
        }

        return false;
    }

    // Enemy bullet hits player
    public boolean checkCollision(Bullet bullet, Player player) {

        var be = bullet.getEntity();
        var pe = player.getEntity();

        if (collides(be.getX(), be.getY(), be.getWidth(), be.getHeight(),
                pe.getX(), pe.getY(), pe.getWidth(), pe.getHeight())) {

            player.damageIncurred(1);
            bullet.remove();
            if(player.getHealth() > 0)soundManager.playEnemyCollision();

            return true;
        }

        return false;
    }
}


    
