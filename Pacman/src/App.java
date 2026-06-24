import javax.swing.JFrame;


public class App {
    public static void main(String[] args) {
        int rowCnt = 21;
        int columnCnt = 19;
        int tileSize = 32;
        int boardWidth = columnCnt * tileSize;
        int boardHeight = rowCnt * tileSize;

        JFrame frame = new JFrame("Pac Man v0.01");
        frame.setVisible(true);
        frame.setSize(boardWidth, boardHeight);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        PacMan pacmanGame = new PacMan();
        frame.add(pacmanGame);
        frame.pack();
        pacmanGame.requestFocus();
        frame.setVisible(true);
    }
}
