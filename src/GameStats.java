package PaooGame;

import PaooGame.GameWindow.GameWindow;
import PaooGame.Graphics.ImageLoader;

import javax.imageio.ImageIO;
import java.awt.*;
import java.io.InputStream;
import java.net.URL;

public class GameOver {
    private GameWindow window;
    private Game game;
    private GameState prevState;

    private int showAmount = 0;
    private int op = 1;

    public GameOver(GameWindow wnd, Game game)
    {
        window = wnd;
        this.game = game;
    }

    public void trigger()
    {
        this.prevState = game.GetState();
    }

    public void draw(Graphics g) {

        int width = window.GetWndWidth();
        int height = window.GetWndHeight();

        // dark overlay
        g.setColor(new Color(0, 0, 0, 180));
        g.fillRect(0, 0, width, height);

        try {
            URL url = getClass().getResource("/game_over.png");

            if (url != null)
            {
                g.drawImage(
                        ImageIO.read(url),
                        0,
                        0,
                        width,
                        height,
                        null
                );
            }
            else
            {
                g.setColor(new Color(15, 15, 25));
                g.fillRect(0, 0, width, height);
            }

        } catch (Exception e) {

            g.setColor(new Color(15, 15, 25));
            g.fillRect(0, 0, width, height);
        }

        // load font
        Font pixelFont = null;

        try {
            InputStream s = ImageLoader.class.getResourceAsStream("/fonts/PixelifySans.ttf");

            if (s != null)
            {
                pixelFont = Font.createFont(Font.TRUETYPE_FONT, s)
                        .deriveFont(Font.BOLD, 24f);
            }

        } catch (Exception e) {
            // fallback
        }

        // fallback if font loading failed
        if (pixelFont == null)
        {
            pixelFont = new Font("Arial", Font.BOLD, 24);
        }

        g.setFont(pixelFont);

        String restart = "Press R to Restart";

        int rx = (width - g.getFontMetrics().stringWidth(restart)) / 2;
        int ry = height / 2 + 20;

        // flicker logic
        showAmount += op;

        if (showAmount >= 255)
        {
            showAmount = 255;
            op = -51;
        }
        else if (showAmount <= 0)
        {
            showAmount = 0;
            op = 51;
        }

        g.setColor(new Color(255, 255, 255, showAmount));
        g.drawString(restart, rx, ry);
    }
}