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


public class SpaceGame extends JFrame implements KeyListener {
    private static final int WIDTH = 500;
    private static final int HEIGHT = 500;
    private static final int PLAYER_WIDTH = 50;
    private static final int PLAYER_HEIGHT = 60;
    private static final int OBSTACLE_WIDTH = 20;
    private static final int OBSTACLE_HEIGHT = 20;
    private static final int PROJECTILE_WIDTH = 5;
    private static final int PROJECTILE_HEIGHT = 10;
    private static final int PLAYER_SPEED = 10;
    private static final int OBSTACLE_SPEED = 3;
    private static final int PROJECTILE_SPEED = 10;
    private int score = 0;
    private int health = 100;
    private int countDown = 60;
    private Timer countdownTimer;
    private int level = 1;
    private static final int socrePerLevel = 50;

    private List<int[]> powerUps;
    private static final int powerUpSize = 10;
    private static final int powerUpSpeed = 3;
    private static final int powerUpHeal = 20;

    private Clip collisionSound;

    private JPanel gamePanel;
    private JLabel scoreLabel;
    private Timer timer;
    private boolean isGameOver;
    private int playerX, playerY;
    private int projectileX, projectileY;
    private boolean isProjectileVisible;
    private boolean isFiring;
    private java.util.List<Point> obstacles;
    private List<Point> stars;

    private BufferedImage background;
    private BufferedImage shipImage;
    private Clip clip;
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

    private BufferedImage spriteSheet;
    private int spriteSheetWidth = 32;
    private int spriteSheetHeight = 32;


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


    public void playSound(){
        if(clip!=null){
            clip.setFramePosition(0);
            clip.start();
        }
    }

    public void playCollisionSound(){
        if(collisionSound!=null){
            collisionSound.setFramePosition(0);
            collisionSound.start();
        }
    }
    private void draw(Graphics g) {
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, WIDTH, HEIGHT);

        g.drawImage(shipImage, playerX, playerY,null);

        //g.setColor(Color.BLUE);
        //g.fillRect(playerX, playerY, PLAYER_WIDTH, PLAYER_HEIGHT);

        if (isProjectileVisible) {
            g.setColor(Color.GREEN);
            g.fillRect(projectileX, projectileY, PROJECTILE_WIDTH, PROJECTILE_HEIGHT);

        }

        if (isShieldActive()){
            g.setColor(new Color (0,255,255,100));
            g.fillOval(playerX, playerY, 60,60);
        }

       // g.setColor(Color.RED);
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
    public static Color genrateRandomColor() {
        Random rand = new Random();
        int r = rand.nextInt(256);
        int g = rand.nextInt(256);
        int b = rand.nextInt(256);
        return new Color(r, g, b);
    }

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

    // Shield
    private boolean shieldActive = false;
    private int shieldDuration = 5000;
    private long shieldStartTime;
    private void deactiveShield() {
        shieldActive = false;
    }

    private boolean isShieldActive() {
        return shieldActive && (System.currentTimeMillis() - shieldStartTime) < shieldDuration;
    }

    private void activateShield() {
        shieldActive = true;
        shieldStartTime = System.currentTimeMillis();
    }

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


    @Override
    public void keyTyped(KeyEvent e) {}

    @Override
    public void keyReleased(KeyEvent e) {}

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new SpaceGame().setVisible(true);
            }
        });
    }
}
