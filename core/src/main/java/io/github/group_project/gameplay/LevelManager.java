
package io.github.group_project.gameplay;

import io.github.group_project.engine.Engine;
import io.github.group_project.gameplay.entities.ScoreManager;
import io.github.group_project.gameplay.entities.Victory;

public class LevelManager {

    public static int level = 0;

    public static String[] levelList = {
        "level1.bin", "level2.bin", "level3.bin",
        "level4.bin", "level5.bin"
    };

    // Endless Mode
    public static boolean endlessMode = false;
    public static int endlessLevel = 0;

    public static void startLevel(int level) {
        LevelManager.level = level;

        Engine.destroyAllEntities();
        Engine.spawnEntity(ScoreManager.class, 0, 0);

        MazeGenerator.loadMaze(levelList[level]);
    }

    // Start Endless Mode
    public static void startEndlessMode() {
        endlessMode = true;
        endlessLevel = 1;
        startEndlessLevel();
    }

    // Load another maze for Endless Mode
    public static void startEndlessLevel() {
    Engine.destroyAllEntities();
    Engine.spawnEntity(ScoreManager.class, 0, 0);

    System.out.println("Endless Level: " + endlessLevel);

    // Generate a new random maze
    MazeGenerator.generateMaze("endless.bin", 2);
}

    public static void advanceLevel() {

        if (endlessMode) {
            endlessLevel++;
            startEndlessLevel();
            return;
        }

        if (level < levelList.length - 1) {
            startLevel(level + 1);
        } else {
            Engine.spawnEntity(Victory.class, 200, 200);
        }
    }
}
