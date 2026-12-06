package io.github.group_project.gameplay.entities;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;         
import com.badlogic.gdx.math.Vector2;

import io.github.group_project.engine.Engine;
import io.github.group_project.engine.entity.Entity;

public class MazeWall extends Entity {

    private static final float BRIGHTNESS = 0.4f;

    public MazeWall()
    {
        super();
        name = "Maze Wall";
        SetSprite("wall_vertical.png");
        hitbox.setSize(sprite.getWidth(),sprite.getHeight());
    }

    public void setup(Boolean isHorizontal)
    {
        if (isHorizontal)
        {
            SetSprite("wall_horizontal.png");
            hitbox.setSize(sprite.getWidth(),sprite.getHeight());
        }
        else
        {
            SetSprite("wall_vertical.png");
            hitbox.setSize(sprite.getWidth(),sprite.getHeight());
        }
    }

    @Override
    public void Draw()
    {
        Engine.spriteBatch.setColor(BRIGHTNESS, BRIGHTNESS, BRIGHTNESS, 1f);
        super.Draw();
        Engine.spriteBatch.setColor(Color.WHITE);
    }
}