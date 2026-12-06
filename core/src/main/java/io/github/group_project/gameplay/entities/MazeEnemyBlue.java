package io.github.group_project.gameplay.entities;

import java.util.Vector;
import java.util.Random;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.math.Vector2;

import io.github.group_project.engine.Engine;
import io.github.group_project.engine.entity.Entity;

public class MazeEnemyBlue extends Entity {

    public MazeEnemyBlue()
    {
        super();
        name = "Blue Enemy";
        SetSprite("blue_enemy.png");
        hitbox.setSize(sprite.getWidth(),sprite.getHeight());
    }

    Random random = new Random();
    int movDir = random.nextInt(3);
    int moveChance = 0;
    float moveSpeed;

    @Override 
    public void Update()
    {
        if (Gdx.graphics.getDeltaTime() < 0.5) {
            delta = Gdx.graphics.getDeltaTime();
        }
        moveSpeed = Math.round(120 * delta);
        if (IsCollidingWithEntityType(hitbox,"Player"))
        {
            int playerID = Engine.getFirstEntityIDOfType("Player");
            if (playerID > -1)
            {
                MazePlayer playerEntity = (MazePlayer) Engine.entities.get(playerID);
                if(playerEntity.defeated == false) {
                    playerEntity.Defeated();
                    Engine.spawnEntity(Defeat.class, 200, 200);
                }
            }
        }
        if (Gdx.input.isKeyPressed(Input.Keys.UP) && isCollidingWithEntityTypeAtPoint(0,-moveSpeed,"Maze Wall") == false)
            position.add(0, -moveSpeed);
        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT) && isCollidingWithEntityTypeAtPoint(-moveSpeed,0,"Maze Wall") == false)
            position.add(-moveSpeed, 0);
        if (Gdx.input.isKeyPressed(Input.Keys.DOWN) && isCollidingWithEntityTypeAtPoint(0,moveSpeed,"Maze Wall") == false)
            position.add(0, moveSpeed);
        if (Gdx.input.isKeyPressed(Input.Keys.LEFT) && isCollidingWithEntityTypeAtPoint(moveSpeed,0,"Maze Wall") == false)
            position.add(moveSpeed, 0);
        position.set(Math.round(position.x),Math.round(position.y));

        super.Update();
    }
}
