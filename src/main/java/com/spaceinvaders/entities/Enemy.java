package com.spaceinvaders.entities;
import com.spaceinvaders.interfaces.Movable;
import java.util.Random;
public class Enemy extends GameObject implements Movable {
    private double originalX;
    private double originalY;
    private double offsetX=0;
    private double offsetY=0;
    private double movementTimer=0;
    private double movementTime;
    private double targetOffsetX=0;
    private double targetOffsetY=0;
    private boolean randomMove=false;
private Random random=new Random();
    public Enemy(int initialHealth){
        super(initialHealth);
        movementTime=1+random.nextDouble()*2;
    }
    public void setFormation(){
        originalX=this.getEntity().getX();
        originalY=this.getEntity().getY();
    }
    @Override 
    public void move(double dx, double dy){
        this.getEntity().translate(dx, dy);
    }
public void updateRandomMovement(double tpf) {
    movementTimer += tpf;

    if (movementTimer >= movementTime) {

        if (!randomMove) {
            targetOffsetX = random.nextDouble() * 45 - 10;
            targetOffsetY = random.nextDouble() * 45 - 10;
            randomMove = true;
        } else {
            targetOffsetX = 0;
            targetOffsetY = 0;
            randomMove = false;
        }

        movementTimer = 0;
    movementTime = 0.5 + random.nextDouble();
    }

    double adjustmentX = (targetOffsetX - offsetX) * 4 * tpf;
    double adjustmentY = (targetOffsetY - offsetY) * 4 * tpf;

    offsetX += adjustmentX;
    offsetY += adjustmentY;

    move(adjustmentX, adjustmentY);
}
   
} 
