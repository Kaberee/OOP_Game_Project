package com.spaceinvaders.entities;

import com.almasb.fxgl.dsl.FXGL;
import com.almasb.fxgl.entity.Entity;
import com.spaceinvaders.interfaces.Movable_player;
import com.spaceinvaders.interfaces.Shootable;
import com.almasb.fxgl.entity.component.*;

public class Player extends GameObject implements Movable_player, Shootable{

    public final int playerSpeed = 5;
    public final int playerWidth = 60;
    public final int bulletWidth = 4;

    Entity entity;

    public Player(double x, double y){
        super(5);
        entity = FXGL.entityBuilder()
                .at(x,y)
                .viewWithBBox(FXGL.texture("rocket.png",60,94))
                .with(this)
                .buildAndAttach();
    }

    public int getPlayerWidth() {
        return playerWidth;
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

@Override
public Bullet shoot() {

  return new Bullet(
            entity.getX() + (playerWidth/ 2 - 5),
            entity.getY() - 5
    );
}
}
