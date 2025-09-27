import kareltherobot.*;
import java.awt.Color;

public class MiPrimerRobot implements Directions {
    public static void main(String[] args) {
        World.readWorld("Mundo1.kwld");
        World.setVisible(true);
        World.setDelay(20);

        TrafficController controller = new TrafficController();

        for(int i = 0; i < 28; i++) {
            Racer blue = new Racer(1, 7, East, 0, Color.blue, controller);
            new Thread(blue).start();

            Racer green = new Racer(12, 23, South, 0, Color.green, controller);
            new Thread(green).start();
        }

    }
}
