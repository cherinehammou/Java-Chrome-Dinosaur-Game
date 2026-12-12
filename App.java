import javax.swing.*;

public class App {
    public static void main(String[] args) {
        int BWidght = 750;
        int BHeight = 250;

        JFrame frame = new JFrame("Chrome Dinosaur");
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        GamePanel ChromeDinasaur = new GamePanel();
        frame.add(ChromeDinasaur);
        frame.pack();
        ChromeDinasaur.requestFocus();
        frame.setVisible(true);
    }
}
