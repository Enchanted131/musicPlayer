import com.enchanted.player.model.PlayList;
import com.enchanted.player.model.Song;

public class Test {
    public static void main(String[] args) {
        PlayList playList = new PlayList();
        playList.addSong(new Song("Opalite", "Taylor Swift", "file:///music/Opalite.mp3"));
        playList.addSong(new Song("Question", "Taylor Swift", "file:///music/Question.mp3"));
        System.out.println(playList.search("opalite", false).size() == 1 ? "search ok" : "search failed");
    }
}
