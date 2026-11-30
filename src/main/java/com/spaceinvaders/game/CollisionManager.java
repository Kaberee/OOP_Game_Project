package com.spaceinvaders.game;

import com.spaceinvaders.entities.Bullet;
import com.spaceinvaders.entities.Enemy;

public class CollisionManager {
    private GameManager gameManager;
    public CollisionManager(GameManager gameManager) {
    this.gameManager = gameManager;
} 

    public boolean checkCollision(Bullet bullet, Enemy enemy) {
        System.out.println(
    "Bullet: (" + bullet.getBulletX() + ", " + bullet.getBulletY() +
    ") Enemy: (" + enemy.getEntity().getX() + ", " + enemy.getEntity().getY() + ")"
);

        double br_edge = bullet.getBulletX() + bullet.getWidth();
        double bl_edge = bullet.getBulletX();
        double er_edge = enemy.getEntity().getX() + enemy.getEntity().getWidth();
        double el_edge = enemy.getEntity().getX();

double bt_edge = bullet.getBulletY();
double bb_edge = bullet.getBulletY() + bullet.getHeight();
double et_edge = enemy.getEntity().getY();
double eb_edge = enemy.getEntity().getY() + enemy.getEntity().getHeight();



    if (br_edge > el_edge && bl_edge < er_edge &&
        bt_edge < eb_edge && bb_edge > et_edge) {

        enemy.damageIncurred(1);
        System.out.println("HIT! Enemy health: " + enemy.getHealth());
        bullet.remove();

        if (!enemy.alive()) {
            gameManager.removeEnemy(enemy);
            enemy.getEntity().removeFromWorld();
        }

        return true;
    }

    return false;
}
    }

    
