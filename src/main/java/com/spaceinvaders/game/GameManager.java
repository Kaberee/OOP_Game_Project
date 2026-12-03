package com.spaceinvaders.game;

import com.spaceinvaders.entities.Enemy;
import com.spaceinvaders.entities.Player;
import com.spaceinvaders.entities.Bullet;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GameManager {



    private List<Enemy> enemies = new ArrayList<>();

    private double initialSpeed = 50;
    private double increaseSpeed = 10;
    private int direction = 1;
    private int initialEnemyCount;
    private double screenWidth = 800;
    private double descentAmount = 20;
    private int playerScore;
    private int totalEnemyHealth;
    private int initialTotalEnemyHealth;


    public void addEnemy(Enemy enemy) {
        enemies.add(enemy);
    }

    public Player addPlayer(double x, double y) {
        return new Player(x, y);
    }

    public void initializeEnemies() {
        initialEnemyCount = enemies.size();
        initialTotalEnemyHealth = 0;

        for (Enemy enemy : enemies) {
            initialTotalEnemyHealth += enemy.getInHealth();
        }

        totalEnemyHealth = initialTotalEnemyHealth;
    }

    private double getSpeed() {
        return initialSpeed
                + (initialEnemyCount - enemies.size()) * increaseSpeed;
    }

    public void moveFormation(double tpf) {

        if (enemies.isEmpty()) {
            return;
        }

        // Individual random movements updated
        for (Enemy enemy : enemies) {
            enemy.updateRandomMovement(tpf);
        }

        // Calculate movement
        double dx = getSpeed() * direction * tpf;

        // Check whether the movement crosses a boundary
        checkBoundaries(dx);

        // Recalculate because direction may have changed
        dx = getSpeed() * direction * tpf;

        // Move the entire formation
        for (Enemy enemy : enemies) {
            enemy.move(dx, 0);
        }
    }

    private double getLeftBoundary() {
        double left = Double.MAX_VALUE;

        for (Enemy enemy : enemies) {
            left = Math.min(left, enemy.getEntity().getX());
        }

        return left;
    }

    private double getRightBoundary() {
        double right = Double.NEGATIVE_INFINITY;

        for (Enemy enemy : enemies) {
            right = Math.max(
                    right,
                    enemy.getEntity().getX()
                            + enemy.getEntity().getWidth()
            );
        }

        return right;
    }

    private void moveDown() {
        for (Enemy enemy : enemies) {
            enemy.move(0, descentAmount);
        }
    }

    private void checkBoundaries(double dx) {

        if (getLeftBoundary() + dx <= 0 && direction == -1) {
            direction = 1;
            moveDown();
        }
        else if (getRightBoundary() + dx >= screenWidth-40
                && direction == 1) {
            direction = -1;
            moveDown();
        }
    }
    public void removeEnemy(Enemy enemy){
enemies.remove(enemy);
    }

    public int getTotalEnemyHealth(){
        return totalEnemyHealth;
    }
    public int getInitialTotalEnemyHealth(){
        return initialTotalEnemyHealth;
    }
    public int getScore() {
        return playerScore;
    }
    public void registerEnemyHit(){
        totalEnemyHealth--;
        playerScore+=5;
        if(totalEnemyHealth<0){
            totalEnemyHealth=0;
        }
    }
    public List<Enemy> getEnemies() {
    return enemies;
}
}
