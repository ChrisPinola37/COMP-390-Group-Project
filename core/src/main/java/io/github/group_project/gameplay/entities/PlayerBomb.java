package io.github.group_project.gameplay.entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Rectangle;

import io.github.group_project.engine.entity.Entity;

public class PlayerBomb extends Entity{
    float xSpeed = 0;
    float ySpeed = 0;
    float moveSpeed = 180f;
    int life = 2;
    public PlayerBomb()
    {
        super();
        name = "Player Bomb";
        SetSprite("bomb.png");
        hitbox.setSize(sprite.getWidth(),sprite.getHeight());
        hitbox.setPosition(position.x,position.y);
    }
    public void Throw(int dir) //0 = left, 1 = right, 2 = up, 3 = down
    {
        switch (dir)
        {
            case 0:
                xSpeed = -moveSpeed;
            break;
            case 1:
                xSpeed = moveSpeed;
            break;
            case 2:
                ySpeed = -moveSpeed;
            break;
            case 3:
                ySpeed = moveSpeed;
            break;
        }
    }
    @Override 
    public void Update()
    {
        delta = Gdx.graphics.getDeltaTime();

        if (hitbox == null) {
            hitbox = new Rectangle(position.x+16, position.y+16, 32, 28);
        } else {
            hitbox.setSize(5, 5);
            hitbox.setPosition(position.x+16, position.y+16);
        }

        position.add(xSpeed*delta, ySpeed*delta);

        if (IsCollidingWithEntityType(hitbox,"Maze Wall"))
        {
            colliding.get(0).destroy();
            life--;
            if (life <= 0)
            {
                destroy();
            }
            colliding.clear();
        }
    }
}
