import java.awt.*;
import java.awt.event.*;
import java.util.HashSet;
import java.util.Random;
import javax.swing.*;

public class PacMan extends JPanel implements ActionListener, KeyListener {

    private int rowCnt = 21;
    private int columnCnt = 19;
    private int tileSize = 32;
    private int boardWidth = columnCnt * tileSize;
    private int boardHeight = rowCnt * tileSize;

    private Image wallImg;
    private Image blueGhostImg;
    private Image orangeGhostImg;
    private Image pinkGhostImg;
    private Image redGhostImg;

    private Image pacmanUpImg;
    private Image pacmanDownImg;
    private Image pacmanLeftImg;
    private Image pacmanRightImg;

    private String[] tileMap = {
            "XXXXXXXXXXXXXXXXXXX",
            "X        X        X",
            "X XX XXX X XXX XX X",
            "X                 X",
            "X XX X XXXXX X XX X",
            "X    X       X    X",
            "XXXX XXXX XXXX XXXX",
            "OOOX X       X XOOO",
            "XXXX X XXrXX X XXXX",
            "O       bpo       O",
            "XXXX X XXXXX X XXXX",
            "OOOX X       X XOOO",
            "XXXX X XXXXX X XXXX",
            "X        X        X",
            "X XX XXX X XXX XX X",
            "X  X     P     X  X",
            "XX X X XXXXX X X XX",
            "X    X   X   X    X",
            "X XXXXXX X XXXXXX X",
            "X                 X",
            "XXXXXXXXXXXXXXXXXXX"
    };

    HashSet<Block> walls;
    HashSet<Block> foods;
    HashSet<Block> ghosts;
    Block pacman;

    Timer gameLoop;
    char[] directions = {'U', 'D', 'L', 'R'};
    Random random = new Random();
    int score = 0;
    int lives = 3;
    boolean gameOver = false;


    PacMan() {
        setPreferredSize(new Dimension(boardWidth, boardHeight));
        setBackground(Color.BLACK);
        addKeyListener(this);
        setFocusable(true);

        //load images
        wallImg = new ImageIcon(getClass().getResource("./img/wall.png")).getImage();
        blueGhostImg = new ImageIcon(getClass().getResource("./img/blueGhost.png")).getImage();
        orangeGhostImg = new ImageIcon(getClass().getResource("./img/orangeGhost.png")).getImage();
        pinkGhostImg = new ImageIcon(getClass().getResource("./img/pinkGhost.png")).getImage();
        redGhostImg = new ImageIcon(getClass().getResource("./img/redGhost.png")).getImage();

        pacmanUpImg = new ImageIcon(getClass().getResource("./img/pacmanUp.png")).getImage();
        pacmanDownImg = new ImageIcon(getClass().getResource("./img/pacmanDown.png")).getImage();
        pacmanLeftImg = new ImageIcon(getClass().getResource("./img/pacmanLeft.png")).getImage();
        pacmanRightImg = new ImageIcon(getClass().getResource("./img/pacmanRight.png")).getImage();

        loadMap();
        for (Block ghost : ghosts) {
            char newDirection = directions[random.nextInt(4)];
            ghost.updateDirection(newDirection, walls);
        }
        gameLoop = new Timer(50, this);
        gameLoop.start();

    }

    public void loadMap() {
        walls = new HashSet<Block>();
        foods = new HashSet<Block>();
        ghosts = new HashSet<Block>();

        for (int r = 0; r < rowCnt; r++) {
            for (int c = 0; c < columnCnt; c++) {
                String row = tileMap[r];
                char tileMapChar = row.charAt(c);

                int x = c*tileSize;
                int y = r*tileSize;

                if (tileMapChar == 'X') {
                    Block wall = new Block(x, y ,tileSize, tileSize, wallImg);
                    walls.add(wall);
                }
                else if (tileMapChar == 'b'){
                    Block ghost = new Block(x, y, tileSize, tileSize, blueGhostImg);
                    ghosts.add(ghost);
                }
                else if (tileMapChar == 'o'){
                    Block ghost = new Block(x, y, tileSize, tileSize, orangeGhostImg);
                    ghosts.add(ghost);
                }
                else if (tileMapChar == 'p'){
                    Block ghost = new Block(x, y, tileSize, tileSize, pinkGhostImg);
                    ghosts.add(ghost);
                }
                else if (tileMapChar == 'r'){
                    Block ghost = new Block(x, y, tileSize, tileSize, redGhostImg);
                    ghosts.add(ghost);
                }
                else if (tileMapChar == 'P') {
                    pacman = new Block(x, y, tileSize, tileSize, pacmanRightImg);
                }
                else if (tileMapChar == ' ') {
                    Block food = new Block(x+14, y+14, 4, 4, null);
                    foods.add(food);
                }

            }

        }
    }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw(g);
    }

    public void draw(Graphics g) {
        g.drawImage(pacman.image, pacman.x, pacman.y, pacman.width, pacman.height, null);

        for (Block ghost : ghosts) {
            g.drawImage(ghost.image, ghost.x, ghost.y, ghost.width, ghost.height, null);
        }

        for (Block wall : walls) {
            g.drawImage(wall.image, wall.x, wall.y, wall.width, wall.height, null);
        }

        g.setColor(Color.WHITE);
        for (Block food : foods) {
            g.fillRect(food.x, food.y, food.width, food.height);
        }

        g.setFont(new Font("Arial", Font.PLAIN, 18));
        if (gameOver) {
            g.drawString("Game Over: " + String.valueOf(score), tileSize/2, tileSize/2);
        }
        else {
            g.drawString("x" + String.valueOf(lives) + " Score: " + String.valueOf(score), tileSize/2, tileSize/2);
        }
    }

    public void move() {
        pacman.x += pacman.velocityX;
        pacman.y += pacman.velocityY;

        //check ưall collisions
        for (Block wall : walls) {
            if (collision(pacman, wall)) {
                pacman.x -= pacman.velocityX;
                pacman.y -= pacman.velocityY;
                break;
            }
        }

        for (Block ghost : ghosts) {
            if (ghost.y == tileSize * 9 && ghost.direction != 'U' && ghost.direction != 'D') {
                ghost.updateDirection('U', walls);
            }
            ghost.x += ghost.velocityX;
            ghost.y += ghost.velocityY;
            for (Block wall : walls) {
                if (collision(ghost,wall) || ghost.x <= 0 || ghost.x + ghost.width >= boardWidth) {
                    ghost.x -= ghost.velocityX;
                    ghost.y -= ghost.velocityY;
                    char newDirection = directions[random.nextInt(4)];
                    ghost.updateDirection(newDirection, walls);
                    break;
                }
            }
        }

        Block foodEaten = null;
        for (Block food : foods) {
            if (collision(pacman, food)) {
                foodEaten = food;
                score += 10;
            }

        }
        foods.remove(foodEaten);
    }

    public static boolean collision(Block a, Block b) {
        return  a.x < b.x + b.width &&
                a.x + a.width > b.x &&
                a.y < b.y + b.height &&
                a.y + a.height > b.y;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        move();
        repaint();
    }

    @Override
    public void keyTyped(KeyEvent e) {

    }

    @Override
    public void keyPressed(KeyEvent e) {

    }

    @Override
    public void keyReleased(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_UP) {
            pacman.updateDirection('U', walls);
        } else if (e.getKeyCode() == KeyEvent.VK_DOWN){
            pacman.updateDirection('D', walls);
        } else if (e.getKeyCode() == KeyEvent.VK_LEFT){
            pacman.updateDirection('L', walls);
        } else if (e.getKeyCode() == KeyEvent.VK_RIGHT){
            pacman.updateDirection('R', walls);
        }

        switch (pacman.direction) {
            case 'U':
                pacman.image = pacmanUpImg;
                break;
            case 'D':
                pacman.image = pacmanDownImg;
                break;
            case 'L':
                pacman.image = pacmanLeftImg;
                break;
            case 'R':
                pacman.image = pacmanRightImg;
                break;
        }
    }
}
