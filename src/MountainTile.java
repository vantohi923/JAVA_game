package PaooGame;

import PaooGame.GameWindow.GameWindow;
import PaooGame.Graphics.ImageLoader;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.io.InputStream;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.stream.Collectors;
import javax.imageio.ImageIO;

/*! \class Settings \brief Ecranul de setari al jocului. */
public class Settings {
    private GameWindow window;
    private Game       game;

    private Rectangle  btnBack, audioCheckbox;
    private Rectangle  keyUpBox, keyDownBox, keyLeftBox, keyRightBox;

    private boolean    audioOn = true;

    private int keyUp = KeyEvent.VK_W;
    private int keyDown = KeyEvent.VK_S;
    private int keyLeft = KeyEvent.VK_A;
    private int keyRight = KeyEvent.VK_D;

    private String waitingForKey = null; // "UP", "DOWN", "LEFT", "RIGHT"

    private Font pixelFont;

    public Settings(GameWindow wnd, Game game) {
        this.window = wnd;
        this.game   = game;

        try {
            InputStream s = ImageLoader.class.getResourceAsStream("/fonts/PixelifySans.ttf");
            if (s != null)
                pixelFont = Font.createFont(Font.TRUETYPE_FONT, s).deriveFont(Font.BOLD, 22f);
        } catch (Exception e) {
            // fallback font will be used
        }
    }

    public void draw(Graphics g) {
        int cx = window.GetWndWidth() / 2;
        int sy = 200;

        btnBack       = new Rectangle(cx - 100, sy + 280, 200, 50);
        audioCheckbox = new Rectangle(cx - 100, sy + 70,  25,  25);

        // background
        try {
            URL url = getClass().getResource("/settings.png");
            if (url != null)
                g.drawImage(ImageIO.read(url), 0, 0, window.GetWndWidth(), window.GetWndHeight(), null);
            else {
                g.setColor(new Color(15, 15, 25));
                g.fillRect(0, 0, window.GetWndWidth(), window.GetWndHeight());
            }
        } catch (Exception e) {
            g.setColor(new Color(15, 15, 25));
            g.fillRect(0, 0, window.GetWndWidth(), window.GetWndHeight());
        }

        // font
        if (pixelFont != null) g.setFont(pixelFont);
        else g.setFont(new Font("Arial", Font.BOLD, 20));

        FontMetrics fm = g.getFontMetrics();

        g.setColor(new Color(30,30,45,200));
        g.fillRoundRect(btnBack.x, btnBack.y, btnBack.width, btnBack.height, 20, 20);

        g.setColor(new Color(150,150,200));
        g.drawRoundRect(btnBack.x, btnBack.y, btnBack.width, btnBack.height, 20, 20);

        g.setColor(Color.WHITE);
        g.drawString("Back",
                btnBack.x + (btnBack.width - fm.stringWidth("Back")) / 2,
                btnBack.y + (btnBack.height + fm.getAscent()) / 2 - 5
        );

        // AUDIO CHECKBOX
        g.setColor(Color.WHITE);
        g.drawRect(audioCheckbox.x, audioCheckbox.y, audioCheckbox.width, audioCheckbox.height);

        if (audioOn) {
            g.fillRect(audioCheckbox.x + 3, audioCheckbox.y + 3,
                    audioCheckbox.width - 6, audioCheckbox.height - 6);
        }

        g.drawString("Audio",
                audioCheckbox.x + audioCheckbox.width + 10,
                audioCheckbox.y + audioCheckbox.height
        );

        // KEY BINDS
        int startY = sy + 110;
        int boxWidth = 70;
        int boxHeight = 30;
        int boxX = cx + 50;

        keyUpBox    = new Rectangle(boxX, startY, boxWidth, boxHeight);
        keyDownBox  = new Rectangle(boxX, startY + 40, boxWidth, boxHeight);
        keyLeftBox  = new Rectangle(boxX, startY + 80, boxWidth, boxHeight);
        keyRightBox = new Rectangle(boxX, startY + 120, boxWidth, boxHeight);

        drawKeyBind(g, "Up", keyUpBox, keyUp, "UP");
        drawKeyBind(g, "Down", keyDownBox, keyDown, "DOWN");
        drawKeyBind(g, "Left", keyLeftBox, keyLeft, "LEFT");
        drawKeyBind(g, "Right", keyRightBox, keyRight, "RIGHT");
    }

    private void drawKeyBind(Graphics g, String label, Rectangle box, int key, String type) {
        g.setColor(Color.WHITE);
        g.drawString(label, box.x - 110, box.y + 20);

        g.setColor(new Color(30,30,45,200));
        g.fillRect(box.x, box.y, box.width, box.height);

        g.setColor(new Color(150,150,200));
        g.drawRect(box.x, box.y, box.width, box.height);

        g.setColor(Color.WHITE);

        String text = (waitingForKey != null && waitingForKey.equals(type))
                ? "_"
                : KeyEvent.getKeyText(key);

        FontMetrics fm = g.getFontMetrics();
        g.drawString(text,
                box.x + (box.width - fm.stringWidth(text)) / 2,
                box.y + (box.height + fm.getAscent()) / 2 - 3
        );
    }

    public void handleInput(Point p) {
        if (btnBack != null && btnBack.contains(p)) {
            game.SetState(GameState.MAIN_MENU);
        }
        else if (audioCheckbox != null && audioCheckbox.contains(p)) {
            audioOn = !audioOn;
        }
        else if (keyUpBox != null && keyUpBox.contains(p)) {
            waitingForKey = "UP";
        }
        else if (keyDownBox != null && keyDownBox.contains(p)) {
            waitingForKey = "DOWN";
        }
        else if (keyLeftBox != null && keyLeftBox.contains(p)) {
            waitingForKey = "LEFT";
        }
        else if (keyRightBox != null && keyRightBox.contains(p)) {
            waitingForKey = "RIGHT";
        }
    }

    public void handleKeyPress(int keyCode) {
        if (waitingForKey == null) return;

        switch (waitingForKey) {
            case "UP":    keyUp = keyCode; break;
            case "DOWN":  keyDown = keyCode; break;
            case "LEFT":  keyLeft = keyCode; break;
            case "RIGHT": keyRight = keyCode; break;
        }

        waitingForKey = null;
    }

    // getters if needed elsewhere (movement system, DB, etc.)
    public int getKeyUp()    { return keyUp; }
    public int getKeyDown()  { return keyDown; }
    public int getKeyLeft()  { return keyLeft; }
    public int getKeyRight() { return keyRight; }
    public boolean isAudioOn() { return audioOn; }

    public ArrayList<Integer> getSettings () {
        int[] x = new int[] {keyUp, keyDown, keyLeft, keyRight, audioOn ? 1 : 0};
        return new ArrayList<>(Arrays.stream(x).boxed().collect(Collectors.toList()));
    }

    public void setSettings(ArrayList<Integer> ints) {
        keyUp = ints.get(0);
        keyDown = ints.get(1);
        keyLeft = ints.get(2);
        keyRight = ints.get(3);
        audioOn = (ints.get(4) != 0);
    }
}