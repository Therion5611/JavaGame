import java.awt.*;
import java.util.HashSet;

public class Block{
    private int tileSize = 32;
        int x;
        int y;
        int width;
        int height;
        Image image;

        int startX;
        int startY;
        char direction = 'U';
        int velocityX = 0;
        int velocityY = 0;

        public Block(int x, int y, int width, int height, Image image) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.image = image;
            this.startX = startX;
            this.startY = startY;
        }

        public void updateDirection(char direction, HashSet<Block> walls) {
            char prevDirection = this.direction;
            this.direction = direction;
            updateVelocity();
            this.x += this.velocityX;
            this.y += this.velocityY;
            for (Block wall : walls) {
                if (PacMan.collision(this, wall)) {
                    this.x -= this.velocityX;
                    this.y -= this.velocityY;
                    this.direction = prevDirection;
                    updateVelocity();
                    break;
                }
            }
        }

        public void updateVelocity() {
            switch (this.direction) {
                case 'U' :
                    this.velocityX = 0;
                    this.velocityY = -tileSize/4;
                    break;
                case 'D' :
                    this.velocityX = 0;
                    this.velocityY = tileSize/4;
                    break;
                case 'L' :
                    this.velocityX = -tileSize/4;
                    this.velocityY = 0;
                    break;
                case 'R' :
                    this.velocityX = tileSize/4;
                    this.velocityY = 0;
            }
        }
}
