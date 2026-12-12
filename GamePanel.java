import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.ArrayList;
import javax.swing.*;

import java.io.File;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;

public class GamePanel extends JPanel implements ActionListener, KeyListener {

    int boardwidght = 750;
    int boardheight = 250;

    boolean playerJump = false;
    boolean playerMoveLeft = false;
    boolean playerMoveRight = false;
    boolean playerMoveDown = false;
    boolean gameStart = false;
  
    int cameraX = 0;
    int cameraY = 0;
    int score = 0;

    Image dinosaurImage;
    Image dinosaurDeadImage;
    Image dinosaurjumpImage;
    Image dinosaurDuckImage;
    Image cactus1Image;
    Image cactus2Image;
    Image cactus3Image;
    Image cloudImage;
    Image birdImage;

    enum PlayerState{
        GROUNDED,
        JUMPING,
        DOWM,
        FALLING
    }

    enum GameState{
        PLAYING,
        PAUSE,
        MENU,
        GAMEOVER
    }

    PlayerState playerState = PlayerState.GROUNDED;
    int playerStateTime = 0;

    GameState gameState = GameState.MENU;
    int gameStateTime = 0;

    class Block{
        int x;
        int y;
        int width;
        int height;
        Image img;

        public Block(int x, int y, int width, int height, Image img) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.img = img;
        }
    }

    //dinosaur
    int dinosaurwidth = 88;
    int dinosaurheight = 94;
    int dinosaurX = 50;
    int dinosaurY = boardheight - dinosaurheight;

    Block dinosaur;
    Block cloud;

    //cactus
    int cactus1width = 34;
    int cactus2width = 69;
    int cactus3width = 102;

    int cactushight = 70;
    int cactusX = 700;
    int cactusY = boardheight - cactushight;
    ArrayList<Block> cactusArray;

    //bird
    int birdwidth = 93;
    int birdheight = 62;
    int birdX = 700;
    int birdY = boardheight - birdheight - 65;
    ArrayList<Block> birdArray;


    //cloud
    int cloudwidth = 84;
    int cloudheight = 101;
    int cloudX = 30;
    int cloudY = boardheight - 200;
 
    //Time
    Timer gameloop;

    int cactusTimer = 0;
    int cactusSpawnTime = 0;

    int birdTimer = 0;
    int birdSpawnTime = 0;
    
    //Physical 
    float velocityX = 10;
    int velocityY = 0;

    public GamePanel(){
        
        setPreferredSize(new Dimension(boardwidght, boardheight));
        setBackground(Color.LIGHT_GRAY);
        setFocusable(true);
        addKeyListener(this);

        //Image declaration
        dinosaurImage = new ImageIcon(getClass().getResource("./img/dino-run.gif")).getImage();
        dinosaurDeadImage = new ImageIcon(getClass().getResource("./img/dino-dead.png")).getImage();
        dinosaurjumpImage = new ImageIcon(getClass().getResource("./img/dino-jump.png")).getImage();
        dinosaurDuckImage = new ImageIcon(getClass().getResource("./img/dino-duck.gif")).getImage();
        cactus1Image = new ImageIcon(getClass().getResource("./img/cactus1.png")).getImage();
        cactus2Image = new ImageIcon(getClass().getResource("./img/cactus2.png")).getImage();
        cactus3Image = new ImageIcon(getClass().getResource("./img/cactus3.png")).getImage();
        cloudImage = new ImageIcon(getClass().getResource("./img/cloud.png")).getImage();
        birdImage = new ImageIcon(getClass().getResource("./img/bird.gif")).getImage();

        //Objects 
        dinosaur = new Block(dinosaurX, dinosaurY, dinosaurwidth, dinosaurheight, dinosaurImage);
        cactusArray = new ArrayList<Block>();
        birdArray = new ArrayList<Block>();
        cloud = new Block(cloudX, cloudY, cloudwidth, cloudheight, cloudImage);

        //gameloop
        gameloop = new Timer(1000/60, this);
        gameloop.start();

        cactusSpawnTime = getRandomCactusTime();
        birdSpawnTime = getRandomBirdTime();

    }

    //Random Cactus positions
    void placeCactus() {
        double placeCactuschance = Math.random();
        if (placeCactuschance > .90) {
            Block cactus = new Block(cactusX, cactusY, cactus3width, cactushight, cactus3Image);
            cactusArray.add(cactus);
        }
        else if (placeCactuschance > .70) {
            Block cactus = new Block(cactusX, cactusY, cactus2width, cactushight, cactus2Image);
            cactusArray.add(cactus);
        }
        else if (placeCactuschance > .50) {
            Block cactus = new Block(cactusX, cactusY, cactus1width, cactushight, cactus1Image);
            cactusArray.add(cactus);
        }
    }

    int getRandomCactusTime() {
        return 30 + (int)(Math.random() * 60);
    }

    //Random Bird Positions
    void placeBird() {
        double placeBirdchance = Math.random();

        if (placeBirdchance > .50) {
            Block bird = new Block(birdX, birdY , birdwidth, birdheight, birdImage);
            birdArray.add(bird);
        }
    }

    
    int getRandomBirdTime() {
        return 50 + (int)(Math.random() * 100);
    }

    void placeCloud(){
        double placeCloudchance = Math.random();
        if (placeCloudchance > .90) {
            Block cloud = new Block(cloudX, cloudY, cloudwidth, cloudheight, cloudImage);
        }
    }

    public void paintComponent(Graphics g){
        super.paintComponent(g);
        draw(g); 
    }

    //Draw Objetcts
    public void draw(Graphics g) {

        g.drawImage(cloud.img, cloudX + 150, cloudY + 10, cloud.width + 50, cloud.height, null);
        g.drawImage(cloud.img, cloudX + 600, cloudY, cloud.width + 30, cloud.height + 50, null);
        g.drawImage(cloud.img, cloudX + 350, cloudY, cloud.width + 100, cloud.height + 20, null);
        g.drawImage(cloud.img, cloudX, cloudY, cloud.width, cloud.height, null);

        g.drawImage(dinosaur.img, dinosaur.x - cameraX, dinosaur.y - cameraY, dinosaur.width, dinosaur.height, null);
        
       for (int i = 0; i < birdArray.size(); i++) {
            Block bird = birdArray.get(i);
            g.drawImage(bird.img, bird.x - cameraX, bird.y - cameraY, bird.width, bird.height, null);
        }

        for (int i = 0; i < cactusArray.size(); i++) {
            Block cactus = cactusArray.get(i);
            g.drawImage(cactus.img, cactus.x - cameraX, cactus.y - cameraY, cactus.width, cactus.height, null);
        }
        

        if (gameState == GameState.GAMEOVER) {

            // Create a font with desired size (e.g. 24)
            Font font = new Font("Arial", Font.PLAIN, 36);
            // Apply the font
            g.setFont(font);

            float text = g.getFontMetrics().stringWidth("Game Over");
            g.drawString("Game Over", (int) (boardwidght / 2 - 0.5 * text), boardheight / 2);

            float scoreWidth = g.getFontMetrics().stringWidth(String.valueOf(score));
            g.drawString(String.valueOf(score), (int) (boardwidght / 2 - 0.5 * scoreWidth) , boardheight * 2/3);

        } else {
            // Create a font with desired size (e.g. 24)
            Font font = new Font("Arial", Font.PLAIN, 24);
            // Apply the font
            g.setFont(font);
            g.drawString(String.valueOf(score), 10, 35);
        }
    }


    public void updateGameMenu(){
        if ( gameStart && gameStateTime > 60) {
            gameState = GameState.PLAYING;
            gameStateTime = 0;
        }
    }


    public void updateGameOver(){
        if (gameStart && gameStateTime > 60) {
            gameState = GameState.MENU;
            gameStateTime = 0;
            cactusArray.clear();
            birdArray.clear();
            dinosaur.x = 50;
            dinosaur.y = boardheight - dinosaurheight;
            dinosaur.img = dinosaurImage;
            cameraX = 0;
            velocityX = 10; 
            score = 0;
        }
    }

    public void updateGamePlaying(){
        playerStateTime = playerStateTime + 1;
        gameState = GameState.PLAYING;

        if (playerJump && playerState == PlayerState.GROUNDED) {
            playerState = PlayerState.JUMPING;
            playSound("./sound/jump.wav");
            dinosaur.img = dinosaurjumpImage;
            playerStateTime = 0;
        }

        if (playerMoveDown && playerState == PlayerState.GROUNDED) {
            playerState = PlayerState.DOWM;
            dinosaur.width = 118;
            dinosaur.height = 60;
            dinosaur.y = boardheight - dinosaur.height;
            dinosaur.img = dinosaurDuckImage;
            playerStateTime = 0;
        } else if(!playerMoveDown && playerState == PlayerState.DOWM) {
            dinosaur.width = dinosaurwidth;
            dinosaur.height = dinosaurheight;
            dinosaur.y =  boardheight - dinosaurheight;
            dinosaur.img = dinosaurImage;
            playerStateTime = 0;
            playerState = PlayerState.GROUNDED;
        }

        if (playerMoveLeft) {
            if (cameraX > 0) {
                cameraX -= velocityX;
                dinosaur.x -= velocityX;
            }
        }

        if (playerMoveRight) {
            cameraX += velocityX;
            dinosaur.x += velocityX;
        }

        if (playerState == PlayerState.JUMPING ) {
            if (playerStateTime < 17) {
                dinosaur.y -= 8;
                
            } else {
                playerState = PlayerState.FALLING;
                playerJump = false;
                playerStateTime = 0;
            }
        } else if (playerState == PlayerState.FALLING) {
            if (dinosaur.y > 250 - dinosaurheight) {
                playerState = PlayerState.GROUNDED;
                dinosaur.y = 250 - dinosaurheight;
                dinosaur.img = dinosaurImage;
                playerStateTime = 0;
            } else {
                dinosaur.y += 10;
            }
        }

         // cactus spawn
        cactusTimer++;
        if (cactusTimer >= cactusSpawnTime) {
            placeCactus();
            cactusTimer = 0;
            cactusSpawnTime = getRandomCactusTime();
        }

        // bird spawn
        birdTimer++;
        if (birdTimer >= birdSpawnTime) {
            placeBird();
            birdTimer = 0;
            birdSpawnTime = getRandomBirdTime();
        }


        for (int i = 0; i < cactusArray.size(); i++) {
           Block cactus = cactusArray.get(i);
           cactus.x += -velocityX;
        }

        for (int i = 0; i < birdArray.size(); i++) {
           Block bird = birdArray.get(i);
           bird.x += -velocityX ;
        }
        
       cloud.x += velocityX;

       if (checkCollisions()) {
            gameState = GameState.GAMEOVER;
            gameStateTime = 0;

            dinosaur.img = dinosaurDeadImage;
        }

        velocityX += 0.01;

        score ++;
    }

    public boolean Collision(Block a, Block b, float bias) {
        return a.x + a.width - b.x >= bias &&
               b.x + b.width - a.x >= bias &&
               a.y + a.height - b.y >= 0 &&
               b.y + b.height - a.y >= 0;
    }

    public boolean checkCollisions(){
        float bias = 30;

        for (int i = 0; i < cactusArray.size(); i++) {
            Block cactus = cactusArray.get(i);

            if (Collision(cactus, dinosaur, bias)) {
                playSound("./sound/die.wav");
                return true;
            }
        }

        for (int i = 0; i < birdArray.size(); i++) {
            Block bird = birdArray.get(i);

            if (Collision(bird, dinosaur, bias)) {
                playSound("./sound/die.wav");
                return true;
            }
        }
        return false;
    }



    @Override
    public void actionPerformed(ActionEvent e) {
        if (gameState == GameState.MENU) {
            updateGameMenu();
        }
        else if (gameState == GameState.PLAYING) {
            updateGamePlaying();
        }
        else if(gameState == GameState.GAMEOVER){
            updateGameOver();
        }

        ++ gameStateTime;

        repaint();
    }

    public void playSound(String soundFilePath) {
       try {
           File soundFile = new File(soundFilePath);
           AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(soundFile);
           Clip clip = AudioSystem.getClip();
           clip.open(audioInputStream);
           clip.start();
       } catch (Exception e) {
           e.printStackTrace();
       }
    }

    @Override
    public void keyTyped(KeyEvent e) {}

    @Override
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_SPACE && playerState == PlayerState.GROUNDED) {
            playerJump = true; 
            playSound("ChromeDinosaur/src/sound/jump.wav");
        }

        if (e.getKeyCode() == KeyEvent.VK_A) {
            playerMoveLeft = true;
        }

        if (e.getKeyCode() == KeyEvent.VK_D) {
            playerMoveDown = true;
        }

        if (e.getKeyCode() == KeyEvent.VK_S) {
            playerMoveDown = true;
        }

        if (e.getKeyCode() == KeyEvent.VK_ENTER) {
            gameStart = true;
        }

    }

    @Override
    public void keyReleased(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_SPACE) {
            playerJump = false; 
        }

        if (e.getKeyCode() == KeyEvent.VK_A) {
            playerMoveLeft = false;
        }

        if (e.getKeyCode() == KeyEvent.VK_D) {
            playerMoveRight = false;
        }

        if (e.getKeyCode() == KeyEvent.VK_S) {
            playerMoveDown = false;
        }

         if (e.getKeyCode() == KeyEvent.VK_ENTER) {
            gameStart = false;
        }
    }
}