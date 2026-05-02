/**
 * Project: Solo Lab 7 Assignment
 * Purpose Details: A space shooter game where the player controls a spaceship and shoots obstacles. Player also collects health power-ups, and survives
 *                  a 60-second countdown across multiple difficulty levels.
 * Course: IST 242
 * Author: Krish Trivedi
 * Date Developed: 04/28/26
 * Last Date Changed: 05/02/26
 * Rev: 1.0
 */

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.sound.sampled.*;

/**
 * SpaceGame is the main game class for a space shooter. It extends JFrame and implements KeyListener to handle player input and game rendering.
 */
public class SpaceGame extends JFrame implements KeyListener {

    /** Width of the game window in pixels. */
    private static final int WIDTH = 500;

    /** Height of the game window in pixels. */
    private static final int HEIGHT = 500;

    /** Width of the player spaceship in pixels. */
    private static final int PLAYER_WIDTH = 50;

    /** Height of the player spaceship in pixels. */
    private static final int PLAYER_HEIGHT = 60;

    /** Width of each obstacle in pixels. */
    private static final int OBSTACLE_WIDTH = 20;

    /** Height of each obstacle in pixels. */
    private static final int OBSTACLE_HEIGHT = 20;

    /** Width of the player's projectile in pixels. */
    private static final int PROJECTILE_WIDTH = 5;

    /** Height of the player's projectile in pixels. */
    private static final int PROJECTILE_HEIGHT = 10;

    /** Number of pixels the player moves per key press. */
    private static final int PLAYER_SPEED = 10;

    /** Downward speed of obstacles in pixels per tick. */
    private static final int OBSTACLE_SPEED = 3;

    /** Upward speed of the projectile in pixels per tick. */
    private static final int PROJECTILE_SPEED = 10;

    /** The player's current score. */
    private int score = 0;

    /** The player's current health. */
    private int health = 100;

    /** Remaining seconds on the countdown clock. */
    private int countDown = 60;

    /** Timer that fires every 1000ms to decrement the countdown. */
    private Timer countdownTimer;

    /** Current game level; increases as the player scores points. */
    private int level = 1;

    /** Score points required to advance to the next level. */
    private static final int socrePerLevel = 50;

    /** List of active health power-ups on screen. */
    private List<int[]> powerUps;

    /** Width and height of each power-up in pixels. */
    private static final int powerUpSize = 10;

    /** Downward speed of power-ups in pixels per tick. */
    private static final int powerUpSpeed = 3;

    /** Amount of health restored when a power-up is collected. */
    private static final int powerUpHeal = 20;

    /** Audio clip played when the player collides with an obstacle. */
    private Clip collisionSound;

    /** The main game panel where all drawing occurs. */
    private JPanel gamePanel;

    /** Label displaying the player's current score. */
    private JLabel scoreLabel;

    /** Main game-loop timer. */
    private Timer timer;

    /** Whether the game has ended. */
    private boolean isGameOver;

    /** Player's X and Y coordinate */
    private int playerX, playerY;

    /** Projectile's X and Y coordinate */
    private int projectileX, projectileY;

    /** Whether a projectile is currently visible on screen. */
    private boolean isProjectileVisible;

    /** Whether the fire cooldown is currently active. */
    private boolean isFiring;

    /** List of active obstacle positions on screen. */
    private java.util.List<Point> obstacles;

    /** List of star positions for the starfield background. */
    private List<Point> stars;

    /** Background image (reserved for future use). */
    private BufferedImage background;

    /** Image used to render the player's spaceship. */
    private BufferedImage shipImage;

    /** Audio clip played when the player fires a projectile. */
    private Clip clip;

    /** The 4x1 sprite sheet used to animate obstacles. */
    private BufferedImage spriteSheet;

    /** Width of a single sprite frame on the sprite sheet. */
    private int spriteSheetWidth = 32;

    /** Height of a single sprite frame on the sprite sheet. */
    private int spriteSheetHeight = 32;

    /**
     * Constructs the SpaceGame window, initialises all game state, loads image and audio assets, and starts the game loop and countdown timers.
     */
    public SpaceGame() {
        setTitle("Space Game");
        setSize(WIDTH, HEIGHT);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        gamePanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                draw(g);
            }
        };


        scoreLabel = new JLabel("Score: 0");
        scoreLabel.setBounds(10, 10, 100, 20);
        scoreLabel.setForeground(Color.BLUE);
        scoreLabel.setFont(new Font("Times New Roman", Font.BOLD, 20));
        gamePanel.add(scoreLabel);

        add(gamePanel);
        gamePanel.setFocusable(true);
        gamePanel.addKeyListener(this);

        playerX = WIDTH / 2 - PLAYER_WIDTH / 2;
        playerY = HEIGHT - PLAYER_HEIGHT - 20;
        projectileX = playerX + PLAYER_WIDTH / 2 - PROJECTILE_WIDTH / 2;
        projectileY = playerY;
        isProjectileVisible = false;
        isGameOver = false;
        isFiring = false;
        obstacles = new java.util.ArrayList<>();
        stars = genrateStars(200);
        powerUps = new ArrayList<>();

        timer = new Timer(20, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!isGameOver) {
                    update();
                    gamePanel.repaint();
                }
            }
        });
        timer.start();

        countdownTimer = new Timer(1000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if(!isGameOver) {
                    countDown--;
                    if(countDown <= 0) {
                        countDown = 0;
                        isGameOver = true;
                        timer.stop();
                        countdownTimer.stop();
                        gamePanel.repaint();
                    }
                }
            }
        });
        countdownTimer.start();
        try {
            shipImage = ImageIO.read(new File("Ship.png"));

            spriteSheet = ImageIO.read(new File("Astro.png"));

            AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(new File("Blast.wav").getAbsoluteFile());
            clip = AudioSystem.getClip();
            clip.open(audioInputStream);


            AudioInputStream collisionStream = AudioSystem.getAudioInputStream(new File("Collisions.wav").getAbsoluteFile());
            collisionSound = AudioSystem.getClip();
            collisionSound.open(collisionStream);
        } catch (LineUnavailableException ex) {
            ex.printStackTrace();
        } catch (UnsupportedAudioFileException ex){
            ex.printStackTrace();
        } catch (IOException ex) {
            ex.printStackTrace();
        }

    }

    /**
     * Generates a list of random star positions for the background starfield.
     *
     * @param numStars The number of stars to generate.
     * @return A List of Points representing star positions on screen.
     */
    private List<Point>genrateStars(int numStars){
        List<Point> starsList = new ArrayList<>();
        Random rand = new Random();
        for(int i = 0; i < numStars; i++){
            int x = rand.nextInt(WIDTH);
            int y = rand.nextInt(HEIGHT);
            starsList.add(new Point(x, y));
        }
        return starsList;
    }

    /**
     * Plays the blast sound effect from the beginning.
     */
    public void playSound(){
        if(clip!=null){
            clip.setFramePosition(0);
            clip.start();
        }
    }

    /**
     * Plays the collision sound effect from the beginning.
     */
    public void playCollisionSound(){
        if(collisionSound!=null){
            collisionSound.setFramePosition(0);
            collisionSound.start();
        }
    }

    /**
     * Renders the entire game scene including the background, stars, player, projectile, obstacles, power-ups, HUD elements, and the game-over screen.
     *
     * @param g The Graphics context provided by Swing.
     */
    private void draw(Graphics g) {
        // Background
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, WIDTH, HEIGHT);

        // Player ship image
        g.drawImage(shipImage, playerX, playerY,null);

        // Projectile
        if (isProjectileVisible) {
            g.setColor(Color.GREEN);
            g.fillRect(projectileX, projectileY, PROJECTILE_WIDTH, PROJECTILE_HEIGHT);

        }

        // Shield
        if (isShieldActive()){
            g.setColor(new Color (0,255,255,100));
            g.fillOval(playerX, playerY, 60,60);
        }

        // Obstacles
        for (Point obstacle : obstacles) {
            // g.fillRect(obstacle.x, obstacle.y, OBSTACLE_WIDTH, OBSTACLE_HEIGHT);
            if(spriteSheet!=null){
                // Randomly select a sprite index (0-3)
                Random random = new Random();
                int spriteIndex = random.nextInt(4);
                // Calculate the x y coord of the selected sprite on the sprite sheet
                int spriteX = spriteIndex * spriteSheetWidth;
                int spriteY = 0; // Assuming all sprites are in the first row
                // Draw the selected sprite onto the canvas
                g.drawImage(spriteSheet.getSubimage(spriteX, spriteY,
                        spriteSheetWidth, spriteSheetHeight), obstacle.x, obstacle.y, null);
            }
        }

        // Start color
        // g.setColor(Color.WHITE);
        g.setColor(genrateRandomColor());
        for (Point star : stars) {
            g.fillOval(star.x, star.y, 2,2);
        }

        // Power Ups
        for (int[] powerUp : powerUps) {
            g.setColor(new Color (255,0,0));
            g.fillOval(powerUp[0], powerUp[1], powerUpSize,powerUpSize);
        }

        // Health bar
        g.setColor(Color.RED);
        g.setFont(new Font("Times New Roman", Font.BOLD, 20));
        g.drawString("Health: ", 10, 20);
        g.setColor(new Color(100,0,0));
        g.fillRect(35,43,100,12);
        g.setColor(new Color(0,200,50));
        g. fillRect(35,43, health,12);
        g.setColor(Color.WHITE);
        g.drawRect(35,43,100,12);

        // Countdown Timer
        g.setFont(new Font("Arial", Font.BOLD, 20));
        g.setColor(countDown <= 10 ? Color.RED : Color.GREEN);
        g.drawString("Time: " + countDown + "s", WIDTH - 100, 20);

        //Levels
        g.setColor(Color.YELLOW);
        g.setFont(new Font("Arial", Font.BOLD, 14));
        String levelStr = "Level " + level;
        int lw = g.getFontMetrics().stringWidth(levelStr);
        g.drawString(levelStr, WIDTH / 2 - lw / 2, 50);

        if (isGameOver) {
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 24));
            g.drawString("Game Over!", WIDTH / 2 - 80, HEIGHT / 2);
        }
    }

    /**
     * Generates a random RGB color for use with stars and other elements.
     *
     * @return A new Color with random red, green, and blue channel values.
     */
    public static Color genrateRandomColor() {
        Random rand = new Random();
        int r = rand.nextInt(256);
        int g = rand.nextInt(256);
        int b = rand.nextInt(256);
        return new Color(r, g, b);
    }

    /**
     * Runs one tick of game logic: moves obstacles and power-ups downward, spawns new entities, advances the projectile, and checks all collisions.
     * Also handles level advancement when the score threshold is reached.
     */
    private void update() {
        if (!isGameOver) {

            int currentSpeed = OBSTACLE_SPEED + (level -1);
            double spawnRate = 0.02 + (level - 1) * 0.005;
            // Move obstacles
            for (int i = 0; i < obstacles.size(); i++) {
                obstacles.get(i).y += currentSpeed;
                if (obstacles.get(i).y > HEIGHT) {
                    obstacles.remove(i);
                    i--;
                }
            }

            // Generate new obstacles
            if (Math.random() < spawnRate) {
                int obstacleX = (int) (Math.random() * (WIDTH - OBSTACLE_WIDTH));
                obstacles.add(new Point(obstacleX, 0));
            }

            // Spawn Power Ups
            if (Math.random() < 0.04) {
                int pu = (int) (Math.random() * (WIDTH - powerUpSize));
                powerUps.add(new int[]{pu, 0});
            }

            for (int i = 0; i < powerUps.size(); i++) {
                powerUps.get(i)[1] += powerUpSpeed;
                if (powerUps.get(i)[1] > HEIGHT) {
                    powerUps.remove(i--);
                }
            }

            // Generate Stars
            if (Math.random() < 0.1) {
                stars = genrateStars(200);
            }

            // Move projectile
            if (isProjectileVisible) {
                projectileY -= PROJECTILE_SPEED;
                if (projectileY < 0) {
                    isProjectileVisible = false;
                }
            }

            // Check collision with player
            Rectangle playerRect = new Rectangle(playerX, playerY, PLAYER_WIDTH, PLAYER_HEIGHT);
            for (int i = 0; i < obstacles.size(); i++) {
                Rectangle obstacleRect = new Rectangle(obstacles.get(i).x, obstacles.get(i).y, OBSTACLE_WIDTH, OBSTACLE_HEIGHT);
                if (playerRect.intersects(obstacleRect)) {
                    obstacles.remove(i);
                    if (!isShieldActive()){
                        health -= 20;
                        playCollisionSound();
                        if (health <= 0) {
                            isGameOver = true;
                            timer.stop();
                            countdownTimer.stop();
                        }
                    }
                    break;
                }
            }

            // Check collision with obstacle
            Rectangle projectileRect = new Rectangle(projectileX, projectileY, PROJECTILE_WIDTH, PROJECTILE_HEIGHT);
            for (int i = 0; i < obstacles.size(); i++) {
                Rectangle obstacleRect = new Rectangle(obstacles.get(i).x, obstacles.get(i).y, OBSTACLE_WIDTH, OBSTACLE_HEIGHT);
                if (projectileRect.intersects(obstacleRect)) {
                    obstacles.remove(i);
                    score += 10;
                    isProjectileVisible = false;

                    if (score >= level * socrePerLevel) {
                        level++;
                    }
                    break;
                }
            }

            // Check for Power ups
            for (int i = 0; i < powerUps.size(); i++) {
                Rectangle puRect = new Rectangle(powerUps.get(i)[0], powerUps.get(i)[1], powerUpSize,powerUpSize);
                if(playerRect.intersects(puRect)){
                    health = Math.min(100, health + powerUpHeal);
                    powerUps.remove(i--);
                }
            }

            scoreLabel.setText("Score: " + score);
        }
    }

    /** Whether the player shield is currently active. */
    private boolean shieldActive = false;

    /** How long the shield lasts in milliseconds. */
    private int shieldDuration = 5000;

    /** System time in ms when the shield was last activated. */
    private long shieldStartTime;

    /**
     * Deactivates the player shield immediately.
     */
    private void deactiveShield() {
        shieldActive = false;
    }

    /**
     * Returns whether the shield is currently active and within its time limit.
     *
     * @return True if the shield is active and has not yet expired, false otherwise.
     */
    private boolean isShieldActive() {
        return shieldActive && (System.currentTimeMillis() - shieldStartTime) < shieldDuration;
    }

    /**
     * Activates the player shield and records the activation time.
     */
    private void activateShield() {
        shieldActive = true;
        shieldStartTime = System.currentTimeMillis();
    }

    /**
     * Resets all game state back to starting values and restarts both timers.
     * Called when the player presses the ESCAPE key.
     */
    private void reset(){
        score = 0;
        health = 100;
        level = 1;
        countDown = 60;
        isGameOver = false;
        isProjectileVisible = false;
        isFiring = false;
        obstacles.clear();
        powerUps.clear();
        playerX = WIDTH / 2 - PLAYER_WIDTH / 2;
        playerY = HEIGHT - PLAYER_HEIGHT - 20;
        timer.start();
        countdownTimer.start();
        repaint();
    }

    /**
     * Handles key press events for player movement, firing, shield, and reset.
     *
     * @param e The KeyEvent generated by the key press.
     */
    @Override
    public void keyPressed(KeyEvent e) {
        int keyCode = e.getKeyCode();
        if (keyCode == KeyEvent.VK_LEFT && playerX > 0) {
            playerX -= PLAYER_SPEED;
        } else if (keyCode == KeyEvent.VK_RIGHT && playerX < WIDTH - PLAYER_WIDTH) {
            playerX += PLAYER_SPEED;
        } else if (keyCode == KeyEvent.VK_CONTROL){
            activateShield();
        } else if (keyCode == KeyEvent.VK_ESCAPE){
            reset();
        }
        else if (keyCode == KeyEvent.VK_SPACE && !isFiring) {
            playSound();
            isFiring = true;
            projectileX = playerX + PLAYER_WIDTH / 2 - PROJECTILE_WIDTH / 2;
            projectileY = playerY;
            isProjectileVisible = true;
            new Thread(new Runnable() {
                @Override
                public void run() {
                    try {
                        Thread.sleep(500); // Limit firing rate
                        isFiring = false;
                    } catch (InterruptedException ex) {
                        ex.printStackTrace();
                    }
                }
            }).start();
        }
    }

    /**
     * Not used but required by the KeyListener interface.
     *
     * @param e The KeyEvent generated.
     */
    @Override
    public void keyTyped(KeyEvent e) {}

    /**
     * Not used but required by the KeyListener interface.
     *
     * @param e The KeyEvent generated.
     */
    @Override
    public void keyReleased(KeyEvent e) {}

    /**
     * Application entry point. Creates and displays the game window on the Swing Event Dispatch Thread.
     *
     * @param args Command-line arguments (not used).
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new SpaceGame().setVisible(true);
            }
        });
    }
}
