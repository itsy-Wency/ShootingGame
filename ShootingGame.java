import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;

public class ShootingGame extends JPanel implements ActionListener, KeyListener {
    Timer timer;

    // Player variables
    int playerX = 280, playerY = 400;
    int playerSpeed = 10;
    boolean movingLeft = false, movingRight = false;
    boolean damaged = false;
    int lives = 3;
    int score = 0;

    // Enemy variables
    int enemyX = 100, enemyY = 60;
    int enemySpeed = 4;

    // Bullets
    ArrayList<Rectangle> bullets = new ArrayList<>();

    // Meteors
    class Meteor {
        int x, y, size, speed;
        boolean big;

        Meteor(int x, int y, boolean big, int speed) {
            this.x = x;
            this.y = y;
            this.big = big;
            this.size = big ? 60 : 40;
            this.speed = speed;
        }
    }

    ArrayList<Meteor> meteors = new ArrayList<>();
    Random rand = new Random();

    // Images
    Image playerImg, playerLeftImg, playerRightImg, playerDamagedImg;
    Image enemyImg, bulletImg, bgImg, lifeImg, meteorBigImg, meteorSmallImg;

    public ShootingGame() {
        setPreferredSize(new Dimension(600, 500));
        setBackground(Color.black);

        // Load images
        playerImg = new ImageIcon("assets/player.png").getImage();
        playerLeftImg = new ImageIcon("assets/playerLeft.png").getImage();
        playerRightImg = new ImageIcon("assets/playerRight.png").getImage();
        playerDamagedImg = new ImageIcon("assets/playerDamaged.png").getImage();

        enemyImg = new ImageIcon("assets/enemyShip.png").getImage();
        bulletImg = new ImageIcon("assets/laserGreenShot.png").getImage();
        lifeImg = new ImageIcon("assets/life.png").getImage();
        bgImg = new ImageIcon("assets/Background/starBackground.png").getImage();

        meteorBigImg = new ImageIcon("assets/meteorBig.png").getImage();
        meteorSmallImg = new ImageIcon("assets/meteorSmall.png").getImage();

        // Spawn some meteors
        for (int i = 0; i < 5; i++) {
            boolean big = rand.nextBoolean();
            meteors.add(new Meteor(rand.nextInt(550), rand.nextInt(300) - 300, big, 2 + rand.nextInt(3)));
        }

        // Timer setup
        timer = new Timer(30, this);
        timer.start();

        addKeyListener(this);
        setFocusable(true);
    }

    // Draw everything
    public void paintComponent(Graphics g) {
        super.paintComponent(g);

        // Draw background
        g.drawImage(bgImg, 0, 0, getWidth(), getHeight(), null);

        // Draw player
        Image currentPlayer = playerImg;
        if (damaged) currentPlayer = playerDamagedImg;
        else if (movingLeft) currentPlayer = playerLeftImg;
        else if (movingRight) currentPlayer = playerRightImg;
        g.drawImage(currentPlayer, playerX, playerY, 60, 60, null);

        // Draw enemy
        g.drawImage(enemyImg, enemyX, enemyY, 60, 60, null);

        // Draw bullets
        for (Rectangle b : bullets) {
            g.drawImage(bulletImg, b.x, b.y, b.width, b.height, null);
        }

        // Draw meteors
        for (Meteor m : meteors) {
            if (m.big)
                g.drawImage(meteorBigImg, m.x, m.y, m.size, m.size, null);
            else
                g.drawImage(meteorSmallImg, m.x, m.y, m.size, m.size, null);
        }

        // Draw score and lives
        g.setColor(Color.white);
        g.setFont(new Font("Arial", Font.BOLD, 18));
        g.drawString("Score: " + score, 20, 25);

        for (int i = 0; i < lives; i++) {
            g.drawImage(lifeImg, 500 + (i * 30), 10, 25, 25, null);
        }

        // Game over
        if (lives <= 0) {
            g.setColor(Color.red);
            g.setFont(new Font("Arial", Font.BOLD, 40));
            g.drawString("GAME OVER", 200, 250);
            timer.stop();
        }
    }

    // Game logic
    public void actionPerformed(ActionEvent e) {
        if (lives <= 0) return;

        // Move enemy
        enemyX += enemySpeed;
        if (enemyX < 0 || enemyX > getWidth() - 60) enemySpeed *= -1;

        // Move bullets
        for (int i = 0; i < bullets.size(); i++) {
            Rectangle b = bullets.get(i);
            b.y -= 10;
            if (b.y < 0) {
                bullets.remove(i);
                i--;
                continue;
            }

            // Bullet hits enemy
            Rectangle enemyRect = new Rectangle(enemyX, enemyY, 60, 60);
            if (b.intersects(enemyRect)) {
                bullets.remove(i);
                i--;
                score += 10;
                enemyX = rand.nextInt(getWidth() - 60);
                enemyY = 50;
            }
        }

        // Move meteors
        for (Meteor m : meteors) {
            m.y += m.speed;
            if (m.y > getHeight()) {
                m.y = -rand.nextInt(200);
                m.x = rand.nextInt(getWidth() - m.size);
            }

            // Meteor collision with player
            Rectangle playerRect = new Rectangle(playerX, playerY, 60, 60);
            Rectangle meteorRect = new Rectangle(m.x, m.y, m.size, m.size);
            if (playerRect.intersects(meteorRect)) {
                lives--;
                damaged = true;
                m.y = -rand.nextInt(300);
                m.x = rand.nextInt(getWidth() - m.size);
                new java.util.Timer().schedule(new java.util.TimerTask() {
                    public void run() {
                        damaged = false;
                    }
                }, 500);
            }
        }

        repaint();
    }

    // Controls
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();
        if (key == KeyEvent.VK_LEFT) {
            movingLeft = true;
            playerX -= playerSpeed;
        }
        if (key == KeyEvent.VK_RIGHT) {
            movingRight = true;
            playerX += playerSpeed;
        }
        if (key == KeyEvent.VK_SPACE && lives > 0) {
            bullets.add(new Rectangle(playerX + 25, playerY, 10, 20));
        }

        // Stay on screen
        if (playerX < 0) playerX = 0;
        if (playerX > getWidth() - 60) playerX = getWidth() - 60;
    }

    public void keyReleased(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_LEFT) movingLeft = false;
        if (e.getKeyCode() == KeyEvent.VK_RIGHT) movingRight = false;
    }

    public void keyTyped(KeyEvent e) {}

    // Start game
    public static void main(String[] args) {
        JFrame frame = new JFrame("Shooting Game with Meteors");
        ShootingGame game = new ShootingGame();
        frame.add(game);
        frame.pack();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
