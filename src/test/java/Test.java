import javazoom.jl.decoder.JavaLayerException;
import javazoom.jl.player.Player;

import java.io.InputStream;

public class Test {
    public static void main(String[] args) {
        try {
            String resourceName = "/Opalite.mp3";
            InputStream inputStream = Test.class.getResourceAsStream(resourceName);
            Player player = new Player(inputStream);
        } catch (JavaLayerException e) {
            throw new RuntimeException(e);
        }

    }
}
