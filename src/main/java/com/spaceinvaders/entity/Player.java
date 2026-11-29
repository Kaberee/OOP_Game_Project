package com.spaceinvaders.entity;

import com.almasb.fxgl.dsl.FXGL;
import com.almasb.fxgl.entity.Entity;
import javafx.geometry.Point2D;

public class Player implements Movable, Shootable{

    public final int playerSpeed = 5;

    Entity entity;

    public Player(double x, double y){
        entity = FXGL.entityBuilder()
                .at(x,y)
                .view(FXGL.texture("rocket.png",60,94))
                .buildAndAttach();
    }

    @Override
    public void moveLeft(){
    if(entity.getX() > 0){
        entity.translateX(-playerSpeed);
    }
    }

    @Override
    public void moveRight(){
        if(entity.getX() + entity.getWidth() < FXGL.getAppWidth()){
            entity.translateX(playerSpeed);
        }
    }

//    @Override
//    public void shoot(){
//        Point2D position = new Point2D(
//                entity.getX() + entity.getWidth() / 2,
//                entity.getY()
//        );
//
//        FXGL.spawn("Bullet", position);
//    }

@Override
public Bullet shoot() {

        Bullet b = new Bullet(0, 0);

  return new Bullet(
            entity.getX() + entity.getWidth() / 2 - b.getWidth() / 2 + 25,
            entity.getY() - b.getHeight()
    );
}
}
