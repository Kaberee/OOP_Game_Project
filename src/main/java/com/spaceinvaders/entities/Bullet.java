package com.spaceinvaders.entities;
import com.almasb.fxgl.entity.Entity;
import com.almasb.fxgl.dsl.FXGL;
import com.almasb.fxgl.entity.component.Component;


public class Bullet{
public final int bulletSpeed = 6;



Entity entity;
public Bullet(double x, double y) {
    entity = FXGL.entityBuilder()
            .at(x, y)
            .viewWithBBox(FXGL.texture("bullet.png", 5, 14)).buildAndAttach();
}
public void moveUp(){
    entity.translateY(-bulletSpeed);
}

    public double getWidth() {
        return entity.getWidth();
    }

    public double getHeight() {
        return entity.getHeight();
    }

    public boolean isOffScreen() {
        return entity.getY() + entity.getHeight() < 0;
    }

    public void remove() {
        entity.removeFromWorld();
    }
    public double getBulletX(){
        return entity.getX();
    }
     public double getBulletY(){
        return entity.getY();
    }
}
