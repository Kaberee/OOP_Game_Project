package com.spaceinvaders.entities;
import com.almasb.fxgl.entity.Entity;
import com.almasb.fxgl.dsl.FXGL;
import com.almasb.fxgl.entity.component.Component;


public class Bullet{
public final int bulletSpeedPlayer = 300;
public final int bulletSpeedEnemy = 200;
private boolean fromEnemy = false;
Entity entity;
public Bullet(double x, double y) {
    entity = FXGL.entityBuilder()
            .at(x, y)
            .viewWithBBox(FXGL.texture("bullet.png", 5, 14)).buildAndAttach();
}

public Bullet(double x, double y, boolean fromEnemy){
        this.fromEnemy = true;

        entity = FXGL.entityBuilder()
            .at(x, y)
            .viewWithBBox(FXGL.texture("bullet_enemy.png", 30, 30)).buildAndAttach();
}
public void moveUp(double tpf){
    entity.translateY(-bulletSpeedPlayer * tpf);
}

public void moveDown(double tpf){
    entity.translateX(bulletSpeedEnemy * tpf * 0.1);
    entity.translateY(bulletSpeedEnemy * tpf);}

    public void move(double tpf){
    if(fromEnemy) moveDown(tpf);
    else moveUp(tpf);
    }

    public double getWidth() {
        return entity.getWidth();
    }

    public double getHeight() {
        return entity.getHeight();
    }

    public boolean isOffScreen() {

    if(!fromEnemy) return entity.getY() + entity.getHeight() < 0;
    else return entity.getY() > FXGL.getAppHeight();
    }

    public boolean isFromEnemy(){ return fromEnemy; }

    public void remove() {
        entity.removeFromWorld();
    }
    public double getBulletX(){
        return entity.getX();
    }
     public double getBulletY(){
        return entity.getY();
    }

    public Entity getEntity() { return entity;}
}
