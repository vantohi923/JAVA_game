package PaooGame;

import PaooGame.GameWindow.GameWindow;
import PaooGame.Graphics.ImageLoader;

import java.awt.*;
import java.io.InputStream;
import java.net.URL;
import javax.imageio.ImageIO;

/*! \class LevelSelector \brief Ecran pentru selectarea nivelului. */
public class LevelSelector {
    private GameWindow window;
    private Game game;

    private Rectangle[] levelButtons;
    private Rectangle btnBack;

    private Font pixelFont;

    private int levelCount = 3;
    private int unlocked = 1;

    public LevelSelector(GameWindow wnd, Game game) {
        this.window = wnd;
        this.game = game;

        levelButtons = new Rectangle[levelCount];

        try {
            InputStream s = ImageLoader.class.getResourceAsStream("/fonts/PixelifySans.ttf");
            if (s != null)
                pixelFont = Font.createFont(Font.TRUETYPE_FONT, s).deriveFont(Font.BOLD, 24f);
        } catch (Exception e) { /* fallback */ }
    }

    public void draw(Graphics g) {
        int cx = window.GetWndWidth() / 2;
        int sy = 150;

        unlocked = game.getUnlockedLevel();

        try {
            URL url = getClass().getResource("/Menu.png");
            if (url != null)
                g.drawImage(ImageIO.read(url), 0, 0,
                        window.GetWndWidth(), window.GetWndHeight(), null);
            else {
                g.setColor(new Color(15,15,25));
                g.fillRect(0,0,window.GetWndWidth(),window.GetWndHeight());
            }
        } catch (Exception e) {
            g.setColor(new Color(15,15,25));
            g.fillRect(0,0,window.GetWndWidth(),window.GetWndHeight());
        }

        if (pixelFont != null)
            g.setFont(pixelFont);
        else
            g.setFont(new Font("Arial", Font.BOLD, 22));

        for (int i = 0; i < levelCount; i++) {
            levelButtons[i] = new Rectangle(cx - 100, sy + i * 70, 200, 50);
            drawButton(g, levelButtons[i], "Level " + (i + 1), (i >= unlocked));
        }

        btnBack = new Rectangle(cx - 100, sy + levelCount * 70 + 20, 200, 50);
        drawButton(g, btnBack, "Back", false);
    }

    private void drawButton(Graphics g, Rectangle r, String text, boolean locked) {
        if(locked)
            g.setColor(new Color(15, 15, 15));
        else
            g.setColor(new Color(30,30,45,200));

        g.fillRoundRect(r.x, r.y, r.width, r.height, 20, 20);

        g.setColor(new Color(150,150,200));
        g.drawRoundRect(r.x, r.y, r.width, r.height, 20, 20);

        g.setColor(Color.WHITE);
        FontMetrics fm = g.getFontMetrics();
        g.drawString(text,
                r.x + (r.width - fm.stringWidth(text)) / 2,
                r.y + (r.height + fm.getAscent()) / 2 - 5);
    }

    public void handleInput(Point p) {
        for (int i = 0; i < levelCount; i++) {
            if (levelButtons[i] != null && levelButtons[i].contains(p)) {
                switch (i) {
                    case 0: game.SetState(GameState.LVL1); break;
                    case 1: if(unlocked > 1) { game.SetState(GameState.LVL2); } break;
                    case 2: if(unlocked > 2) { game.SetState(GameState.LVL3); } break;
                    default: System.out.println("Level " + i + " does not exist!!!");
                }
            }
        }

        if (btnBack != null && btnBack.contains(p)) {
            game.SetState(GameState.MAIN_MENU);
        }
    }
}