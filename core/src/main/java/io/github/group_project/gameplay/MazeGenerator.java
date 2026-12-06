package io.github.group_project.gameplay;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Deque;

import com.badlogic.gdx.Gdx;

import io.github.group_project.engine.Engine;
import io.github.group_project.gameplay.entities.MazeGoal;
import io.github.group_project.gameplay.entities.MazeKey;
import io.github.group_project.gameplay.entities.MazePlayer;
import io.github.group_project.gameplay.entities.MazeSpeedBoost;
import io.github.group_project.gameplay.entities.MazeSpikeTrap;
import io.github.group_project.gameplay.entities.MazeWall;
import io.github.group_project.gameplay.entities.MazeEnemyGreen;
import io.github.group_project.gameplay.entities.MazeEnemyRed;
import io.github.group_project.gameplay.entities.MazeEnemyBlue;
import io.github.group_project.gameplay.entities.MazeTrapTile;
import io.github.group_project.gameplay.entities.MazeFireShooter;
import io.github.group_project.gameplay.entities.MazeBlackHole;
import io.github.group_project.gameplay.entities.MazeSilverKey;
import io.github.group_project.gameplay.entities.MazeSilverBlock;


public class MazeGenerator { //Handles the logic for generating a level's layout, along with saving and loading levels from a file
   static int screenWidth = Gdx.graphics.getWidth();
   static int screenHeight = Gdx.graphics.getHeight();

   static int gridSize = 64;

   static int rows = Math.round(screenHeight/gridSize);
   static int columns = Math.round(screenWidth/gridSize);

    static List<List<Cell>> allCells = new ArrayList<List<Cell>>();

    public static void generateMaze(String filePath,int difficulty)
    {
        allCells.clear();
        //Which cell the player starts on
        int startX = 0;
        int startY = 1 + Engine.random.nextInt(rows - 1);//Bottom left cell instantly kills the player when the maze loads for some reason???

        int keyX = columns-1;
        int keyY = Engine.random.nextInt(rows); 

        for (int y = 0; y < rows; y++) //Create a grid of cells
        {
            allCells.add(new ArrayList<Cell>());
            for (int x = 0; x < columns; x++)
            {
                allCells.get(y).add(new Cell(x, y));
            }
        }

        int finishedCells = 0;
        Deque<Cell> path = new ArrayDeque<Cell>();

        List<Cell> keyPath = new ArrayList<Cell> ();
        Boolean reachedKey = false;

        Cell currentCell = allCells.get(startY).get(startX);
        while (finishedCells < rows*columns) //This loop only ends once every cell has been reached
        {

            List<String> wallRemoveDirs = new ArrayList<String>();
            List<Cell> queryCells = new ArrayList<Cell>();
            if (currentCell.x < columns-1)
            {
                Cell potentialCell = allCells.get(currentCell.y).get(currentCell.x + 1);
                if (potentialCell.visited == false)
                {
                    queryCells.add(potentialCell);
                    wallRemoveDirs.add("Right");
                }
            }
            if (currentCell.x > 0)
            {
                Cell potentialCell = allCells.get(currentCell.y).get(currentCell.x - 1);
                if (potentialCell.visited == false)
                {
                    queryCells.add(potentialCell);
                    wallRemoveDirs.add("Left");
                }
            }
            if (currentCell.y < rows-1)
            {
                Cell potentialCell = allCells.get(currentCell.y+1).get(currentCell.x);
                if (potentialCell.visited == false)
                {
                    queryCells.add(potentialCell);
                    wallRemoveDirs.add("Down");
                }
            }
            if (currentCell.y > 0)
            {
                Cell potentialCell = allCells.get(currentCell.y - 1).get(currentCell.x);
                if (potentialCell.visited == false)
                {
                    queryCells.add(potentialCell);
                    wallRemoveDirs.add("Up");
                }
            }

            if (reachedKey == false)
            {
                if (currentCell.x == keyX && currentCell.y == keyY)
                {
                    reachedKey = true;
                }
                keyPath.add(currentCell);
            }

            if (queryCells.size() == 0)
            {
                currentCell.visited = true;
                if (path.size() > 0)
                {
                    currentCell = path.pop();
                    if (reachedKey == false)
                    {
                        keyPath.removeLast();
                    }
                }
                else
                {
                    break;
                }
                continue;
            }
            path.push(currentCell);
            int nextCellIndex = Engine.random.nextInt(queryCells.size());
            Cell nextCell = queryCells.get(nextCellIndex);
            
            switch (wallRemoveDirs.get(nextCellIndex))
            {
                case "Right":
                    currentCell.walls.right = false;
                    nextCell.walls.left = false;
                break;
                case "Left":
                    currentCell.walls.left = false;
                    nextCell.walls.right = false;
                break;
                case "Down":
                    currentCell.walls.bottom = false;
                    nextCell.walls.top = false;
                break;
                case "Up":
                    currentCell.walls.top = false;
                    nextCell.walls.bottom = false;
                break;
            }

            currentCell.visited = true;
            currentCell = nextCell;
            finishedCells++;
        }

        for (int i = 0; i < 35; i++) //Open up the maze a little more
        {
            int cellX = 1 + Engine.random.nextInt(columns-2);
            int cellY = 1 + Engine.random.nextInt(rows-2);

            currentCell = allCells.get(cellY).get(cellX);
            List<String> wallRemoveDirs = new ArrayList<String>();
            List<Cell> queryCells = new ArrayList<Cell>();
            if (currentCell.x < columns-1 && currentCell.walls.left == true)
            {
                Cell potentialCell = allCells.get(currentCell.y).get(currentCell.x + 1);
                queryCells.add(potentialCell);
                wallRemoveDirs.add("Right");
                
            }
            if (currentCell.x > 0 && currentCell.walls.right == true)
            {
                Cell potentialCell = allCells.get(currentCell.y).get(currentCell.x - 1);
                queryCells.add(potentialCell);
                wallRemoveDirs.add("Left");
                
            }
            if (currentCell.y < rows-1 && currentCell.walls.top == true)
            {
                Cell potentialCell = allCells.get(currentCell.y+1).get(currentCell.x);
                queryCells.add(potentialCell);
                wallRemoveDirs.add("Down");
                
            }
            if (currentCell.y > 0 && currentCell.walls.bottom == true)
            {
                Cell potentialCell = allCells.get(currentCell.y - 1).get(currentCell.x);
                queryCells.add(potentialCell);
                wallRemoveDirs.add("Up");
                
            }

            if (queryCells.size() == 0)
            {
                continue;
            }
           
            int nextCellIndex = Engine.random.nextInt(queryCells.size());
            Cell nextCell = queryCells.get(nextCellIndex);
            
            switch (wallRemoveDirs.get(nextCellIndex))
            {
                case "Right":
                    currentCell.walls.right = false;
                    nextCell.walls.left = false;
                break;
                case "Left":
                    currentCell.walls.left = false;
                    nextCell.walls.right = false;
                break;
                case "Down":
                    currentCell.walls.bottom = false;
                    nextCell.walls.top = false;
                break;
                case "Up":
                    currentCell.walls.top = false;
                    nextCell.walls.bottom = false;
                break;
            }

        }

        List<TrapInfo> traps = new ArrayList<TrapInfo>();
        List<TrapInfo> blocks = new ArrayList<TrapInfo>();

        int trapNum = difficulty;

        Boolean needsSilverKey = false;
        int blockedOffPathID = -1;

        for (int i = 0; i < trapNum; i++)
        {
            Traps trapID = Traps.values()[Engine.random.nextInt(5)];
            int trapX = startX;
            int trapY = startY;
            Boolean valid = true;
            switch (trapID)
            {
                case PIT:
                    do
                    {
                        trapX = Engine.random.nextInt(columns);
                        trapY = Engine.random.nextInt(rows);
                    } while (startX == trapX && startY == trapY);
                break;
                case FLAMETHROWER:
                    do {
                        trapX = Engine.random.nextInt(columns);
                        trapY = Engine.random.nextInt(rows);
                    } while (startX == trapX || startY == trapY);
                break;
                case SPIKE_HORIZONTAL:
                    int tries = 0;
                    do {
                        valid = true;
                        trapX = Engine.random.nextInt(columns);
                        trapY = Engine.random.nextInt(rows);

                        if (startY == trapY)
                        {
                            int testX = trapX;

                            while (testX > 0)
                            {
                                if (allCells.get(trapY).get(testX).walls.left == true)
                                {
                                    break;
                                }
                                else
                                {
                                    testX--;
                                }
                            }
                            if (testX == 0)
                            {
                                valid = false;
                            }
                        }

                        Boolean goinLeft = true;
                        int testX = trapX;
                        Boolean checking = true;
                        int hallwayLength = 0;
                        int hallwayStart = 0;
                        int hallwayEnd = 0;
                        Boolean possible = false;

                        while (checking)
                        {
                            hallwayLength++;
                            Cell cell = allCells.get(trapY).get(testX);
                            if (goinLeft)
                            {
                                if (cell.walls.left == true)
                                {
                                    goinLeft = false;
                                    hallwayStart = testX;
                                }
                                else
                                {
                                    if (cell.walls.top == false || cell.walls.bottom == false)
                                    {
                                        possible = true;
                                    }
                                }
                            }
                            else
                            {
                                if (allCells.get(trapY).get(testX).walls.right == true)
                                {
                                    checking = false;
                                    hallwayEnd = testX;
                                }
                                else
                                {
                                    if (cell.walls.top == false || cell.walls.bottom == false)
                                    {
                                        possible = true;
                                    }    
                                }
                            }
                            if (goinLeft)
                            {
                                testX--;
                            }
                            else
                            {
                                testX++;
                            }

                            if ((testX > -1 && testX < columns) == false)
                            {
                                checking = false;
                            }
                        }

                        if (possible == false)
                        {
                            valid = false;
                        }
                        if (Math.abs(hallwayStart - hallwayEnd) < 2)
                        {
                            valid = false;
                        }
                        tries++;
                    } while (valid == false || tries < 100);
                break;
                case SPIKE_VERTICAL:
                   
                    tries = 0;
                    do {
                        valid = true;
                        trapX = Engine.random.nextInt(columns);
                        trapY = Engine.random.nextInt(rows);

                        if (startX == trapX)
                        {
                            int testY = trapY;

                            /* 
                            while (testY > 0)
                            {
                                if (allCells.get(testY).get(trapX).walls.top == true)
                                {
                                    break;
                                }
                                else
                                {
                                    testY--;
                                }
                            }
                            */
                            valid = false;
                            
                        }

                        Boolean goinUp = true;
                        int testY = trapY;
                        Boolean checking = true;
                        int hallwayLength = 0;
                        int hallwayStart = testY;
                        int hallwayEnd = testY;
                        Boolean possible = false;

                        while (checking)
                        {
                            Cell cell = allCells.get(testY).get(trapX);
                            if (goinUp)
                            {
                                if (cell.walls.top == true)
                                {
                                    goinUp = false;
                                    hallwayStart = testY;
                                }
                                else
                                {
                                    if (cell.walls.left == false || cell.walls.right == false)
                                    {
                                        possible = true;
                                    }
                                }
                            }
                            else
                            {
                                if (allCells.get(testY).get(trapX).walls.bottom == true)
                                {
                                    checking = false;
                                    hallwayEnd = testY;
                                }
                                else
                                {
                                    if (cell.walls.left == false || cell.walls.right == false)
                                    {
                                        possible = true;
                                    }    
                                }
                            }
                            if (goinUp)
                            {
                                testY--;
                            }
                            else
                            {
                                testY++;
                            }

                            if ((testY > -1 && testY < rows) == false)
                            {
                                checking = false;
                            }
                        }

                        if (possible == false)
                        {
                            valid = false;
                        }
                        if (Math.abs(hallwayStart - hallwayEnd) < 2)
                        {
                            valid = false;
                        }
                        tries++;
                    } while (valid == false);
                break;
                case SILVER_BLOCKS:
                    needsSilverKey = true;
                    
                    do {
                        valid = true;
                        trapX = Engine.random.nextInt(columns);
                        trapY = Engine.random.nextInt(rows);

                        if ((startX == trapX && startY == trapY) || (keyX == trapX && keyY == trapY))
                        {
                            valid = false;
                        }
                        for (int block = 0; block < blocks.size(); block++)
                        {
                            TrapInfo queryBlock = blocks.get(block);
                            if (queryBlock.x == trapX && queryBlock.y == trapY)
                            {
                                valid = false;
                            }
                        }

                        for (int p = 0; p < keyPath.size(); p++)
                        {
                            Cell pathCell = keyPath.get(i);
                            if (pathCell.x == trapX && pathCell.y == trapY)
                            {
                                if (i < 9)
                                {
                                    valid = false;
                                }
                                else
                                {
                                    if ((blockedOffPathID > -1 && i < blockedOffPathID) || (blockedOffPathID == -1))
                                    {
                                        blockedOffPathID = i;
                                    }
                                }
                                break;
                            }
                        }
                    } while (valid == false);
                break;
            }
            TrapInfo trap = new TrapInfo(trapX, trapY, trapID);
            traps.add(trap);
            if (trapID == Traps.SILVER_BLOCKS)
            {
                blocks.add(trap);
            }
        }

        if (needsSilverKey == true)
        {
            Cell focusCell;
            if (blockedOffPathID > -1)
            {
                focusCell = keyPath.get(blockedOffPathID - 1);
                Boolean keyPlaced = false;
                int loops = 0;
                int lastDir = -1; //0 left, 1 right, 2 up, 3 down
                while (keyPlaced == false)
                {
                    if (Engine.random.nextInt(loops+1) > 5)
                    {
                        List<Integer> availableDirs = new ArrayList<>();
                        if (focusCell.walls.left == false && lastDir != 0 && allCells.get(focusCell.y).get(focusCell.x - 1) != keyPath.get(blockedOffPathID))
                        {
                            availableDirs.add(0);
                        }
                        if (focusCell.walls.right == false && lastDir != 1 && allCells.get(focusCell.y).get(focusCell.x + 1) != keyPath.get(blockedOffPathID))
                        {
                            availableDirs.add(1);
                        }
                        if (focusCell.walls.top == false && lastDir != 2 && allCells.get(focusCell.y - 1).get(focusCell.x) != keyPath.get(blockedOffPathID))
                        {
                            availableDirs.add(2);
                        }
                        if (focusCell.walls.bottom == false && lastDir != 3 && allCells.get(focusCell.y+1).get(focusCell.x) != keyPath.get(blockedOffPathID))
                        {
                            availableDirs.add(3);
                        }
                        int dir = availableDirs.get(Engine.random.nextInt(availableDirs.size()));
                        switch (dir)
                        {
                            case 0:
                                focusCell = allCells.get(focusCell.y).get(focusCell.x - 1);
                            break;
                            case 1:
                                focusCell = allCells.get(focusCell.y).get(focusCell.x + 1);
                            break;
                            case 2:
                                focusCell = allCells.get(focusCell.y - 1).get(focusCell.x);
                            break;
                            case 3:
                                focusCell = allCells.get(focusCell.y + 1).get(focusCell.x);
                            break;
                        }
                        lastDir = dir;
                    }
                    else
                    {
                        keyPlaced = true;
                        traps.add(new TrapInfo(focusCell.x, focusCell.y, Traps.SILVER_KEY));
                    }
                    loops++;
                }
            }
            else
            {
                Boolean valid = false;
                while (valid == false)
                {
                    valid = true;
                    int sKeyX = 1 + Engine.random.nextInt(columns-1);
                    int sKeyY = Engine.random.nextInt(rows);

                    for (int i = 0; i < blocks.size(); i++)
                    {
                        TrapInfo block = blocks.get(i);
                        if (sKeyX == block.x && sKeyY == block.y)
                        {
                            valid = false;
                            break;
                        }
                    }
                }
                traps.add(new TrapInfo(1 + Engine.random.nextInt(columns-1), Engine.random.nextInt(rows), Traps.SILVER_KEY));
            }
        }

        int powerupX = 1 + Engine.random.nextInt(columns-1);
        int powerupY = 1 + Engine.random.nextInt(rows-1);

        //Logic is finished. Now create the list of walls

        List<Boolean> walls = new ArrayList<Boolean>();
        
        for (int y = 0; y < rows; y++)
        {
            for (int x = 0; x < columns; x++)
            {
                Cell cell =  allCells.get(y).get(x);

                walls.add(cell.walls.left);
                walls.add(cell.walls.right);
                walls.add(cell.walls.top);
                walls.add(cell.walls.bottom);
                //A cell consists of 4 bits corresponding to the left, right, top and bottom wall
                //If the bit is 1, then there is a wall. If it's 0, there is no wall.
            }
        }

        try (DataOutputStream dos = new DataOutputStream(new FileOutputStream("assets/levels/" + filePath))) {
            //Header
            dos.writeInt(startX); //Player Starting X
            dos.writeInt(startY); //Player Starting Y
            dos.writeInt(keyX); //Key X Coordinate
            dos.writeInt(keyY); //Key Y Coordinate
            dos.writeInt(powerupX); //Powerup X Coordinate
            dos.writeInt(powerupY); //Powerup Y Coordinate
            dos.writeInt(walls.size()); //Amount of walls
            //End of Header

            //Save the walls
            for (int i = 0; i < walls.size(); i++)
            {
                dos.writeBoolean(walls.get(i)); 
            }

            dos.writeInt(traps.size()); //Amount of traps
            //Save the traps
            for (int i = 0; i < traps.size(); i++)
            {
                TrapInfo trap = traps.get(i);
                dos.writeInt(trap.type.ordinal());
                dos.writeInt(trap.x);
                dos.writeInt(trap.y);
            }

            System.out.println("Level saved to " + filePath);
        } catch (IOException e) {
            e.printStackTrace();
        }

        loadMaze(filePath);
    }

    public static void loadMaze(String filePath)
    {
        List<Boolean> walls = new ArrayList<Boolean>();
        int startX = 0;
        int startY = 0;
        int keyX = 0;
        int keyY = 0;
        int powerupX = 0;
        int powerupY = 0;
        try (DataInputStream dis = new DataInputStream(new FileInputStream("levels/" + filePath)))
        {
            System.out.println("Level loaded successfully");
            //Read the header
            startX = dis.readInt();
            startY = dis.readInt();
            keyX = dis.readInt();
            keyY = dis.readInt();
            System.out.println("Start coordinates: " + startX + "," + startY);
            System.out.println("Key coordinates: " + keyX + "," + keyY);

            powerupX = dis.readInt();
            powerupY = dis.readInt();

            Engine.spawnEntity(MazeSpeedBoost.class, powerupX*gridSize, powerupY*gridSize);
            
            int wallAmnt = dis.readInt();

            //Loop reading the walls
            for (int i = 0; i < wallAmnt; i++)
            {
                walls.add(dis.readBoolean());
            }

            int trapAmnt = dis.readInt();
            for (int i = 0; i < trapAmnt; i++)
            {
                Traps trapID = Traps.values()[dis.readInt()];
                int trapX = dis.readInt();
                int trapY = dis.readInt();

                switch (trapID)
                {
                    case PIT:
                        Engine.spawnEntity(MazeTrapTile.class, trapX*gridSize, trapY*gridSize);
                    break;
                    case FLAMETHROWER:
                        Engine.spawnEntity(MazeFireShooter.class, trapX*gridSize, trapY*gridSize);
                    break;
                    case SPIKE_HORIZONTAL:
                        Engine.spawnEntity(MazeSpikeTrap.class, trapX*gridSize, trapY*gridSize).setup(true);
                    break;
                    case SPIKE_VERTICAL:
                        Engine.spawnEntity(MazeSpikeTrap.class, trapX*gridSize, trapY*gridSize).setup(false);
                    break;
                    case SILVER_BLOCKS:
                        Engine.spawnEntity(MazeSilverBlock.class, trapX*gridSize, trapY*gridSize);
                    break;
                    case SILVER_KEY:
                        Engine.spawnEntity(MazeSilverKey.class, trapX*gridSize, trapY*gridSize);
                    break;
                }
            }

        } catch (IOException e)
        {
            e.printStackTrace();
        }
        loadMaze(walls, startX,startY,keyX,keyY);
    }

    public static void loadMaze(List<Boolean> walls,int startX, int startY, int keyX, int keyY)
    {
        /*
        if (LevelManager.level == 1) {
            Engine.spawnEntity(MazeTrapTile.class, 6*gridSize, 0*gridSize);
            Engine.spawnEntity(MazeTrapTile.class, 4*gridSize, 2*gridSize);
            Engine.spawnEntity(MazeTrapTile.class, 9*gridSize, 4*gridSize);
            Engine.spawnEntity(MazeTrapTile.class, 4*gridSize, 0*gridSize);
            Engine.spawnEntity(MazeTrapTile.class, 6*gridSize, 2*gridSize);
            Engine.spawnEntity(MazeSilverBlock.class, 2*gridSize, 2*gridSize);
            Engine.spawnEntity(MazeSilverBlock.class, 8*gridSize, 4*gridSize);
            Engine.spawnEntity(MazeSpikeTrap.class, 2*gridSize, 4*gridSize).setup(true);
            Engine.spawnEntity(MazeSilverKey.class, 0*gridSize, 7*gridSize);
            Engine.spawnEntity(MazeEnemy.class, 7*gridSize+2, 6*gridSize+2);
        }
        if (LevelManager.level == 2) {
            Engine.spawnEntity(MazeTrapTile.class, 6*gridSize, 0*gridSize);
            Engine.spawnEntity(MazeTrapTile.class, 4*gridSize, 0*gridSize);
            Engine.spawnEntity(MazeTrapTile.class, 3*gridSize, 1*gridSize);
            Engine.spawnEntity(MazeTrapTile.class, 1*gridSize, 3*gridSize);
            Engine.spawnEntity(MazeTrapTile.class, 1*gridSize, 6*gridSize);
            Engine.spawnEntity(MazeTrapTile.class, 7*gridSize, 7*gridSize);
            Engine.spawnEntity(MazeTrapTile.class, 9*gridSize, 4*gridSize);
            Engine.spawnEntity(MazeTrapTile.class, 8*gridSize, 7*gridSize);
            Engine.spawnEntity(MazeFireShooter.class, 2*gridSize, 5*gridSize);
            Engine.spawnEntity(MazeSilverBlock.class, 4*gridSize, 1*gridSize);
            Engine.spawnEntity(MazeSilverBlock.class, 9*gridSize, 3*gridSize);
            Engine.spawnEntity(MazeSilverBlock.class, 5*gridSize, 6*gridSize);
            Engine.spawnEntity(MazeSpikeTrap.class, 2*gridSize, 1*gridSize).setup(true);
            Engine.spawnEntity(MazeSpikeTrap.class, 4*gridSize, 3*gridSize).setup(true);
            Engine.spawnEntity(MazeSpikeTrap.class, 6*gridSize, 4*gridSize).setup(false);
            Engine.spawnEntity(MazeSpikeTrap.class, 8*gridSize, 4*gridSize).setup(false);
            Engine.spawnEntity(MazeSilverKey.class, 5*gridSize, 7*gridSize);
        }
        if (LevelManager.level == 3) {
            Engine.spawnEntity(MazeTrapTile.class, 0*gridSize, 2*gridSize);
            Engine.spawnEntity(MazeTrapTile.class, 0*gridSize, 3*gridSize);
            Engine.spawnEntity(MazeTrapTile.class, 1*gridSize, 0*gridSize);
            Engine.spawnEntity(MazeTrapTile.class, 3*gridSize, 0*gridSize);
            Engine.spawnEntity(MazeTrapTile.class, 5*gridSize, 0*gridSize);
            Engine.spawnEntity(MazeTrapTile.class, 9*gridSize, 4*gridSize);
            Engine.spawnEntity(MazeTrapTile.class, 9*gridSize, 5*gridSize);
            Engine.spawnEntity(MazeTrapTile.class, 9*gridSize, 6*gridSize);
            Engine.spawnEntity(MazeTrapTile.class, 9*gridSize, 1*gridSize);
            Engine.spawnEntity(MazeTrapTile.class, 3*gridSize, 3*gridSize);
            Engine.spawnEntity(MazeTrapTile.class, 4*gridSize, 5*gridSize);
            Engine.spawnEntity(MazeTrapTile.class, 5*gridSize, 5*gridSize);
            Engine.spawnEntity(MazeTrapTile.class, 8*gridSize, 2*gridSize);
            Engine.spawnEntity(MazeFireShooter.class, 3*gridSize, 4*gridSize);
            Engine.spawnEntity(MazeFireShooter.class, 7*gridSize, 3*gridSize);
            Engine.spawnEntity(MazeSilverBlock.class, 2*gridSize, 5*gridSize);
            Engine.spawnEntity(MazeSilverBlock.class, 8*gridSize, 7*gridSize);
            Engine.spawnEntity(MazeSpikeTrap.class, 2*gridSize, 6*gridSize).setup(true);
            Engine.spawnEntity(MazeSpikeTrap.class, 6*gridSize, 7*gridSize).setup(true);
            Engine.spawnEntity(MazeSpikeTrap.class, 3*gridSize, 2*gridSize).setup(true);
            Engine.spawnEntity(MazeSpikeTrap.class, 5*gridSize, 2*gridSize).setup(true);
            Engine.spawnEntity(MazeEnemy.class, 4*gridSize+2, 3*gridSize+2);
            Engine.spawnEntity(MazeSilverKey.class, 9*gridSize, 3*gridSize);
        }
        if (LevelManager.level == 4) {
            Engine.spawnEntity(MazeTrapTile.class, 2*gridSize, 1*gridSize);
            Engine.spawnEntity(MazeTrapTile.class, 0*gridSize, 5*gridSize);
            Engine.spawnEntity(MazeTrapTile.class, 6*gridSize, 7*gridSize);
            Engine.spawnEntity(MazeTrapTile.class, 9*gridSize, 6*gridSize);
            Engine.spawnEntity(MazeTrapTile.class, 2*gridSize, 4*gridSize);
            Engine.spawnEntity(MazeTrapTile.class, 2*gridSize, 5*gridSize);
            Engine.spawnEntity(MazeTrapTile.class, 6*gridSize, 4*gridSize);
            Engine.spawnEntity(MazeFireShooter.class, 4*gridSize, 2*gridSize);
            Engine.spawnEntity(MazeSilverBlock.class, 9*gridSize, 3*gridSize);
            Engine.spawnEntity(MazeSpikeTrap.class, 9*gridSize, 0*gridSize).setup(true);
            Engine.spawnEntity(MazeSpikeTrap.class, 5*gridSize, 5*gridSize).setup(true);
            Engine.spawnEntity(MazeEnemy.class, 7*gridSize+2, 3*gridSize+2);
            Engine.spawnEntity(MazeSilverKey.class, 0*gridSize, 3*gridSize);
            Engine.spawnEntity(MazeKey.class, 1*gridSize, 0*gridSize);
        }
       */

        for (int i = 0; i < walls.size(); i++)
        {
            int wallType = Math.floorMod(i, 4);

            boolean isWall = walls.get(i);

            int cellNumber = (int)Math.floor(i/4); //Every 4 bits = 1 cell in the maze

            int cellX = Math.floorMod(cellNumber, columns);
            int cellY = (int)Math.floor(cellNumber/columns);
            
            if (isWall == true)
            {
                switch (wallType)
                {
                    case 0:
                        Engine.spawnEntity(MazeWall.class, (cellX* gridSize), (cellY * gridSize)-2).setup(false);
                    break;
                    case 1:
                        Engine.spawnEntity(MazeWall.class, (cellX * gridSize) + 62, (cellY * gridSize)-2).setup(false);
                    break;
                    case 2:
                        Engine.spawnEntity(MazeWall.class, (cellX * gridSize)-2, (cellY * gridSize)).setup(true);
                    break;
                    case 3:
                        Engine.spawnEntity(MazeWall.class, (cellX * gridSize)-2, (cellY * gridSize) + 62).setup(true);
                    break;
                }
            }
        }
        Engine.spawnEntity(MazeKey.class, keyX * gridSize, keyY * gridSize);
        if(LevelManager.level == 4)
            Engine.spawnEntity(MazeBlackHole.class, columns/2*gridSize, rows/2*gridSize);
        
        
        //Spawn the player
        Engine.spawnEntity(MazePlayer.class, (startX*gridSize) + 16, (startY*gridSize) + 2);
        Engine.spawnEntity(MazeGoal.class, (startX*gridSize) + 16, (startY*gridSize) + 32);
        
        if(LevelManager.level == 3) 
            Engine.spawnEntity(MazeEnemyBlue.class, (keyX*gridSize)+2, (keyY*gridSize)+2);
        else if(LevelManager.level == 4)
            Engine.spawnEntity(MazeEnemyRed.class, (keyX*gridSize)+2, (keyY*gridSize)+2);
        else
            Engine.spawnEntity(MazeEnemyGreen.class, (keyX*gridSize)+2, (keyY*gridSize)+2);
    }
}

enum Traps
{
    PIT,
    FLAMETHROWER,
    SPIKE_HORIZONTAL,
    SPIKE_VERTICAL,
    SILVER_BLOCKS,
    SILVER_KEY,
}

class TrapInfo
{
    int x,y;
    Traps type;
    TrapInfo(int x, int y, Traps type)
    {
        this.x = x;
        this.y = y;
        this.type = type;
    }
}

class Exits
{
    Boolean top;
    Boolean bottom;
    Boolean left;
    Boolean right; 
    Exits(Boolean isClosed)
    {
        top = isClosed;
        bottom = isClosed;
        left = isClosed;
        right = isClosed;
    }
}

class Cell
{
    int x, y = 0;
    Exits walls = new Exits(true);
    Boolean visited = false;
    Boolean solution = false;

    Cell(int x, int y)
    {
        this.x = x;
        this.y = y;
    }
}
