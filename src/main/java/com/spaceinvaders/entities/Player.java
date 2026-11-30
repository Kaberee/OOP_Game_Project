package com.spaceinvaders.entities;

import com.almasb.fxgl.dsl.FXGL;
import com.almasb.fxgl.entity.Entity;
import com.spaceinvaders.interfaces.Movable_player;
import com.spaceinvaders.interfaces.Shootable;

import javafx.geometry.Point2D;

public class Player implements Movable_player, Shootable{

    public final int playerSpeed = 5;
    public final int playerWidth = 60;
    public final int bulletWidth = 4;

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
        if(entity.getX() + playerWidth < 800){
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

  return new Bullet(
            entity.getX() + (playerWidth/ 2 - 5),
            entity.getY() - 5
    );
}
}
