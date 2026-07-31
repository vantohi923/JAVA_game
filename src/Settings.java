package PaooGame;

import PaooGame.GameWindow.GameWindow;
import PaooGame.Graphics.ImageLoader;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.net.URL;
import javax.imageio.ImageIO;

/*! \class MainMenu \brief Ecranul principal cu butoane Play, Settings, Quit. */
public class MainMenu {
    private GameWindow window;
    private Game       game;
    private Rectangle  btnPlay, btnSettings, btnQuit, btnAchievements;
    private Font       pixelFont;

    public MainMenu(GameWindow wnd, Game game) {
        this.window = wnd; this.game = game;
        try {
            InputStream s = ImageLoader.class.getResourceAsStream("/fonts/PixelifySans.ttf");
            if (s != null) pixelFont = Font.createFont(Font.TRUETYPE_FONT, s).deriveFont(Font.BOLD, 24f);
        } catch (Exception e) { /* fallback */ }
    }

    public void draw(Graphics g) {
        int cx = window.GetWndWidth() / 2, sy = 200;
        btnPlay     = new Rectangle(cx-100, sy,      200, 50);
        btnSettings = new Rectangle(cx-100, sy+70,   200, 50);
        btnQuit     = new Rectangle(cx-100, sy+200,  200, 50);
        btnAchievements  = new Rectangle(cx-100, sy+140,  200, 50);

        try {
            URL url = getClass().getResource("/Menu.png");
            if (url != null) g.drawImage(ImageIO.read(url), 0, 0, window.GetWndWidth(), window.GetWndHeight(), null);
            else { g.setColor(new Color(15,15,25)); g.fillRect(0,0,window.GetWndWidth(),window.GetWndHeight()); }
        } catch (Exception e) { g.setColor(new Color(15,15,25)); g.fillRect(0,0,window.GetWndWidth(),window.GetWndHeight()); }

        if (pixelFont != null) g.setFont(pixelFont);
        else g.setFont(new Font("Arial", Font.BOLD, 22));

        drawButton(g, btnPlay, "Play");
        drawButton(g, btnSettings, "Settings");
        drawButton(g, btnQuit, "Quit");
        drawButton(g, btnAchievements, "Achievements");
    }

    private void drawButton(Graphics g, Rectangle r, String text) {
        g.setColor(new Color(30,30,45,200)); g.fillRoundRect(r.x,r.y,r.width,r.height,20,20);
        g.setColor(new Color(150,150,200));  g.drawRoundRect(r.x,r.y,r.width,r.height,20,20);
        g.setColor(Color.WHITE);
        FontMetrics fm = g.getFontMetrics();
        g.drawString(text, r.x+(r.width-fm.stringWidth(text))/2, r.y+(r.height+fm.getAscent())/2-5);
    }

    public void handleInput(Point p) {
        if (btnPlay     != null && btnPlay.contains(p))     game.SetState(GameState.LVL_SELECTOR);
        else if (btnSettings != null && btnSettings.contains(p)) game.SetState(GameState.SETTINGS);
        else if (btnQuit     != null && btnQuit.contains(p)) {
            game.SaveGame();
            System.exit(0);
        } else if (btnAchievements != null && btnAchievements.contains(p)) {
            game.SetState(GameState.ACHIEVEMENTS);
        }
    }
}
