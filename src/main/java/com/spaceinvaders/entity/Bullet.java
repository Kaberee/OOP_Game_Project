package com.spaceinvaders.entity;
import com.almasb.fxgl.entity.Entity;
import com.almasb.fxgl.dsl.FXGL;
import com.almasb.fxgl.entity.component.Component;


public class Bullet extends GameObject{
public final int bulletSpeed = 6;

Bullet(double x, double y) {
    entity = FXGL.entityBuilder()
            .at(x, y)
            .view(FXGL.texture("bullet.png", 10, 28)).buildAndAttach();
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
}
