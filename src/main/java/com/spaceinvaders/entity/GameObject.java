package com.spaceinvaders.entity;

import com.almasb.fxgl.entity.Entity;

public abstract class GameObject {
    protected Entity entity;

    public Entity getEntity() {
        return entity;
    }

    public void removeFromWorld() {
        if (entity != null) {
            entity.removeFromWorld();
        }
    }
}
