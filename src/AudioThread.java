package PaooGame;

import PaooGame.GameWindow.GameWindow;
import PaooGame.Graphics.Assets;
import PaooGame.Graphics.ImageLoader;

import javax.imageio.ImageIO;
import java.awt.*;
import java.io.InputStream;
import java.net.URL;

/*! \class AchievementsMenu
    \brief Ecran pentru achievements.
 */
public class Achievements extends Observer<Integer> {

    private GameWindow window;
    private Game game;

    private Font pixelFont;
    private Rectangle btnBack;

    private boolean[] unlocked = new boolean[] { false, false, false, false, false };

    public Achievements(GameWindow wnd, Game game) {
        this.window = wnd;
        this.game = game;

        try {
            InputStream s = ImageLoader.class.getResourceAsStream("/fonts/PixelifySans.ttf");

            if (s != null) {
                pixelFont = Font.createFont(Font.TRUETYPE_FONT, s)
                        .deriveFont(Font.BOLD, 22f);
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void update(Integer i)
    {
        unlock(i);
    }

    public void unlock(int achievementNo)
    {
        unlocked[achievementNo] = true;
    }

    public void draw(Graphics g) {

        int width = window.GetWndWidth();
        int height = window.GetWndHeight();

        try {
            URL url = getClass().getResource("/Menu.png");

            if (url != null) {
                g.drawImage(ImageIO.read(url),
                        0,
                        0,
                        width,
                        height,
                        null);
            }
            else {
                g.setColor(new Color(15,15,25));
                g.fillRect(0,0,width,height);
            }
        }
        catch (Exception e) {
            g.setColor(new Color(15,15,25));
            g.fillRect(0,0,width,height);
        }

        if(pixelFont != null)
            g.setFont(pixelFont);
        else
            g.setFont(new Font("Arial", Font.BOLD, 20));


        g.setColor(Color.WHITE);
        FontMetrics fm = g.getFontMetrics();
        String title = "Achievements";

        g.drawString(
                title,
                width / 2 - fm.stringWidth(title) / 2,
                90
        );

        int boxWidth = 340;
        int boxHeight = 60;

        int startX = width / 2 - boxWidth / 2;
        int startY = 150;

        drawAchievement(
                g,
                startX,
                startY,
                boxWidth,
                boxHeight,
                Assets.coin,
                "Collect 10 Coins",
                unlocked[0]
        );

        drawAchievement(
                g,
                startX,
                startY + 75,
                boxWidth,
                boxHeight,
                Assets.coin,
                "Collect 25 Coins",
                unlocked[1]
        );

        drawAchievement(
                g,
                startX,
                startY + 150,
                boxWidth,
                boxHeight,
                Assets.potion,
                "Use 1 Potion",
                unlocked[2]
        );

        drawAchievement(
                g,
                startX,
                startY + 225,
                boxWidth,
                boxHeight,
                Assets.sword,
                "Kill 1 Monster",
                unlocked[3]
        );

        drawAchievement(
                g,
                startX,
                startY + 300,
                boxWidth,
                boxHeight,
                Assets.sword,
                "Kill 5 Monsters",
                unlocked[4]
        );


        btnBack = new Rectangle(25, height - 75, 140, 45);

        drawButton(g, btnBack, "Back");
    }

    private void drawAchievement(Graphics g,
                                 int x,
                                 int y,
                                 int width,
                                 int height,
                                 Image icon,
                                 String text,
                                 boolean unlocked) {

        Color bg;
        Color border;
        Color txt;

        if(unlocked) {
            bg = new Color(40, 40, 55, 220);
            border = new Color(170,170,220);
            txt = Color.WHITE;
        }
        else {
            bg = new Color(25,25,30,180);
            border = new Color(90,90,90);
            txt = new Color(130,130,130);
        }

        /* Background */
        g.setColor(bg);
        g.fillRoundRect(x, y, width, height, 20, 20);

        /* Border */
        g.setColor(border);
        g.drawRoundRect(x, y, width, height, 20, 20);

        /* Icon */
        g.drawImage(icon, x + 12, y + 12, 36, 36, null);

        /* Text */
        g.setColor(txt);

        FontMetrics fm = g.getFontMetrics();

        g.drawString(
                text,
                x + 65,
                y + (height + fm.getAscent()) / 2 - 5
        );
    }

    private void drawButton(Graphics g, Rectangle r, String text) {

        g.setColor(new Color(30,30,45,200));
        g.fillRoundRect(r.x, r.y, r.width, r.height, 20, 20);

        g.setColor(new Color(150,150,200));
        g.drawRoundRect(r.x, r.y, r.width, r.height, 20, 20);

        g.setColor(Color.WHITE);

        FontMetrics fm = g.getFontMetrics();

        g.drawString(
                text,
                r.x + (r.width - fm.stringWidth(text)) / 2,
                r.y + (r.height + fm.getAscent()) / 2 - 5
        );
    }

    public void handleInput(Point p) {
        if(btnBack != null && btnBack.contains(p)) {
            game.SetState(GameState.MAIN_MENU);
        }
    }
}