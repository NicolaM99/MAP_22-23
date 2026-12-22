import com.mycompany.adventure.Engine;
import com.mycompany.adventure.Utils;
import games.JasonBirdEilTeschioDiCristallo;
import parser.Parser;
import parser.ParserOutput;
import type.CommandType;

import java.io.File;
import java.nio.file.Files;
import java.util.List;
import java.util.Set;

/**
 * Non-destructive headless smoke test for the archived Java coursework.
 * Run from Consegna_MAP_NicolaMastromarino_RobertoRotunno/adventure/adventure:
 *   javac -encoding UTF-8 -d target/test-classes (all src/main/java/*.java) src/test/java/SmokeTest.java
 *   java -Djava.awt.headless=true -cp target/test-classes SmokeTest
 */
public class SmokeTest {

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("FAIL: " + message);
        }
        System.out.println("PASS: " + message);
    }

    public static void main(String[] args) throws Exception {
        // 1. Stopwords resource loading
        File stopwordsFile = new File("./resources/stopwords");
        check(stopwordsFile.isFile(), "resources/stopwords exists");
        Set<String> stopwords = Utils.loadFileListInSet(stopwordsFile);
        check(stopwords.size() >= 100, "loaded >= 100 Italian stopwords (" + stopwords.size() + ")");

        // 2. Pergamena resource & Caesar cipher decryption (shift -1)
        File pergamenaFile = new File("./resources/pergamena");
        check(pergamenaFile.isFile(), "resources/pergamena exists");
        check("abc".equals(Utils.decrypt("bcd")), "Utils.decrypt shifts alphabetic characters by -1");
        String rawScroll = Files.readString(pergamenaFile.toPath()).trim();
        check(!rawScroll.isEmpty() && !Utils.decrypt(rawScroll).equals(rawScroll), "pergamena decrypts non-trivially");

        // 3. Tokenization & stopword filtering
        List<String> tokens = Utils.parseString("osserva la stanza", stopwords);
        check(tokens.contains("osserva") && !tokens.contains("la"), "Utils.parseString strips stopwords");

        // 4. Game graph initialization (headless, no Swing / no Open-Meteo network call)
        JasonBirdEilTeschioDiCristallo game = new JasonBirdEilTeschioDiCristallo();
        game.init();
        check(game.getRooms().size() == 7, "game initializes 7 rooms (got " + game.getRooms().size() + ")");
        check(game.getCommands().size() >= 10, "game registers command set (" + game.getCommands().size() + ")");
        check(game.getCurrentRoom() != null, "initial currentRoom is non-null");

        // 5. Natural-language Italian command parsing
        Parser parser = new Parser(stopwords);
        ParserOutput look = parser.parse("osserva", game.getCommands(), game.getCurrentRoom().getObjects(), game.getInventory());
        check(look != null && look.getCommand() != null && look.getCommand().getType() == CommandType.LOOK_AT,
                "parser resolves 'osserva' -> LOOK_AT");
        ParserOutput north = parser.parse("nord", game.getCommands(), game.getCurrentRoom().getObjects(), game.getInventory());
        check(north != null && north.getCommand() != null && north.getCommand().getType() == CommandType.NORD,
                "parser resolves 'nord' -> NORD");
        ParserOutput unknown = parser.parse("xyzzy", game.getCommands(), game.getCurrentRoom().getObjects(), game.getInventory());
        check(unknown != null && unknown.getCommand() == null, "parser returns null command for unknown token");

        // 6. Headless Engine command dispatch
        Engine engine = new Engine(new JasonBirdEilTeschioDiCristallo());
        engine.processInput("osserva");
        check(!engine.getCommands().isEmpty(), "Engine.getCommands() returns non-empty command list");

        System.out.println("ALL SMOKE CHECKS PASSED");
        System.out.flush();
        // Exit explicitly because JasonBirdEilTeschioDiCristallo initializes TimerController's non-daemon timer thread.
        System.exit(0);
    }
}
