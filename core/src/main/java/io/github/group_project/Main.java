package io.github.group_project;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.xml.crypto.Data;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.graphics.g2d.BitmapFont;

import io.github.group_project.database.Database;
import io.github.group_project.database.DatabaseInitializer;
import io.github.group_project.engine.Engine;
import io.github.group_project.engine.entity.Entity;

import io.github.group_project.gameplay.MazeGenerator;
import io.github.group_project.gameplay.entities.PlayerNameManager;
import io.github.group_project.gameplay.AudioManager;
import io.github.group_project.gameplay.LevelManager;
import io.github.group_project.gameplay.LeaderboardManager;
import com.badlogic.gdx.Input.TextInputListener;
import com.badlogic.gdx.InputAdapter;
import io.github.group_project.gameplay.WetGround;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class Main extends ApplicationAdapter {
    
    private boolean showLeaderboard = false;
    private TitleScreen titleScreen;
    private boolean onTitleScreen = true;
    private WetGround wetGround;
    private BitmapFont endlessFont;

    @Override
    public void create() {
        if (endlessFont == null) {
    endlessFont = new BitmapFont();
}
        if (titleScreen == null) {
            titleScreen = new TitleScreen();
        }

        if (wetGround == null) {
            wetGround = new WetGround(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), 3, 12345L);
        }

       try {
            Engine.db = Database.production();
            DatabaseInitializer.initialize(Engine.db);
        } catch (Exception e) {
            e.printStackTrace();
        }
    
    Gdx.input.setInputProcessor(new InputAdapter() {
    @Override
    public boolean keyTyped(char character) {
        if (onTitleScreen || !Engine.typingEnabled == true) {
            return false;
        }

        if (character == '\b') {
            if (!Engine.textEntry.isEmpty()) {
                Engine.textEntry = Engine.textEntry.substring(0, Engine.textEntry.length() - 1);
            }
        } else if (character == '\r' || character == '\n') {
            Engine.typingEnabled = false;
            Engine.typingEnded = true;
        } else if (Character.isLetterOrDigit(character) || character == ' ') {
            if (Engine.textEntry.length() < 15) {
                Engine.textEntry += character;
            }
        }

        return true;
    }
});
    

      

        //Sound background = Gdx.audio.newSound(Gdx.files.internal("background_music.mp3"));
        //background.play(0.1f);
        AudioManager.instance = new AudioManager();
        AudioManager.instance.playMusic(0.085f);
      

        /*
        MazeGenerator.generateMaze("level1.bin",1);
        MazeGenerator.generateMaze("level2.bin",2);
        MazeGenerator.generateMaze("level3.bin",3);
        MazeGenerator.generateMaze("level4.bin",4);
        */
        
        LeaderboardManager.resetScore();
        LevelManager.startLevel(0);
        Engine.spawnEntity(PlayerNameManager.class, 0, 0);
    }
 //stops music from looping when restarting
   public void restartGame() {
    boolean wasEndless = LevelManager.endlessMode;

    LeaderboardManager.resetScore();
    AudioManager.instance.stopMusic();
    Engine.entities.clear();
    
    
    create();

    if (wasEndless) {
        LevelManager.startEndlessMode();
        Engine.spawnEntity(PlayerNameManager.class, 0, 0);
    }
}
     

    @Override
    public void render() {
        //ingame audio control with - and + keys
        float volumeStep = 0.02f;
        if (Gdx.input.isKeyJustPressed(Input.Keys.MINUS)
                || Gdx.input.isKeyJustPressed(Input.Keys.NUMPAD_SUBTRACT)){
            AudioManager.instance.changeVolume(-volumeStep);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.EQUALS)
                || Gdx.input.isKeyJustPressed(Input.Keys.PLUS)
                || Gdx.input.isKeyJustPressed(Input.Keys.NUMPAD_ADD)){
            AudioManager.instance.changeVolume(volumeStep);
        }
        //titlescreen loads before game
        
if (onTitleScreen) {
    int choice = titleScreen.update();

    if (choice == TitleScreen.PLAY) {
        LevelManager.endlessMode = false;
        onTitleScreen = false;
    }
    else if (choice == TitleScreen.ENDLESS) {
        LevelManager.startEndlessMode();

        // Show the player name screen for Endless Mode too
        Engine.spawnEntity(PlayerNameManager.class, 0, 0);

        onTitleScreen = false;
        return;
    }
    else if (choice == TitleScreen.QUIT) {
        Gdx.app.exit();
        return;
    }


            ScreenUtils.clear(0.1f, 0.1f, 0.15f, 1f);
            Engine.spriteBatch.begin();
            titleScreen.draw(Engine.spriteBatch);
            Engine.spriteBatch.end();
            return; 
        }

        Engine.updateEntities = true;
        if (!Engine.typingEnabled)
        {
            if (Gdx.input.isKeyJustPressed(Input.Keys.R)) {
                restartGame();
            }
            
            if (Gdx.input.isKeyJustPressed(Input.Keys.TAB)) {
                Engine.debug = !Engine.debug;
            }
        }
        
        //Loop through every entity and update its logic
        
for (int i = 0; i < Engine.entities.size(); i++)
{
    if (Engine.updateEntities == false) {
        break;
    }


boolean enteringName = false;

for (Entity entity : Engine.entities) {
    if (entity instanceof PlayerNameManager) {
        enteringName = true;
        break;
    }
}

// Don't update the player or enemies during name entry
if (enteringName &&
    !(Engine.entities.get(i) instanceof PlayerNameManager)) {
    continue;
}

Engine.entities.get(i).Update();
}

    
        Engine.clean();//Clean entities marked as destroyed
        
        wetGround.update(Gdx.graphics.getDeltaTime());

        ScreenUtils.clear(0.15f, 0.15f, 0.2f, 1f);
        Engine.spriteBatch.begin();

        wetGround.draw(Engine.spriteBatch);              

        //Loop through every entity and run their draw logic
        for (int i = 0; i < Engine.entities.size(); i++)
        {
            Engine.entities.get(i).Draw();
        }
        

for (int i = 0; i < Engine.entities.size(); i++)
{
    Engine.entities.get(i).DrawEnd();
}

// Show the current Endless Mode level
if (LevelManager.endlessMode) {
    endlessFont.setColor(com.badlogic.gdx.graphics.Color.YELLOW);
    endlessFont.draw(
        Engine.spriteBatch,
        "Endless Level: " + LevelManager.endlessLevel,
        Gdx.graphics.getWidth() - 140,
        Gdx.graphics.getHeight() - 15
    );
}

Engine.spriteBatch.end();

    }
    

    @Override
    public void dispose() {
        if (titleScreen != null) {
            titleScreen.dispose();
        }
        if (wetGround != null) {
            wetGround.dispose();
        }                             
        endlessFont.dispose();
        Engine.spriteBatch.dispose();

        if (Engine.leaderboardFont != null) {
            Engine.leaderboardFont.dispose();
        }

        AudioManager.instance.dispose();

    }
}
