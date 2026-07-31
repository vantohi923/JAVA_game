package PaooGame;

import PaooGame.Graphics.Assets;
import java.awt.*;
import java.awt.image.BufferedImage;

/*! \class Player
    \brief Personajul principal al jocului.

    Implementat conform documentatiei PAOO L08-L13 (pag 4-7).
    Contine proprietatile caracterului (viata, viteza, pozitie)
    si logica de miscare cu coliziuni.

    Conform PDF: "Pentru a crea caracterele sunt necesare definirea
    unor proprietati ale acestora" si "MoveX() aduna la pozitia curenta
    numarul de pixeli cu care trebuie sa se deplaseze pe axa X."

    Coliziuni implementate conform PDF pag 7-8:
    "detectarea intersectiei dintre dreptunghiul ce defineste personajul
    si obiectele prin care nu se poate trece"
*/
public class Player {

    // Constante conform PDF
    public static final int   DEFAULT_LIFE             = 10;  /*!< Viata implicita. */
    public static final float DEFAULT_SPEED            = 2.5f; /*!< Viteza implicita. */
    public static final int   DEFAULT_CREATURE_WIDTH   = 32;  /*!< Latimea sprite-ului. */
    public static final int   DEFAULT_CREATURE_HEIGHT  = 32;  /*!< Inaltimea sprite-ului. */

    protected int   life;   /*!< Viata caracterului. */
    protected float speed;  /*!< Viteza de deplasare. */
    protected float xMove;  /*!< Noua pozitie a caracterului pe axa X. */
    protected float yMove;  /*!< Noua pozitie a caracterului pe axa Y. */

    private float x; /*!< Pozitia X in coordonate lume. */
    private float y; /*!< Pozitia Y in coordonate lume. */

    private boolean facingRight = true; /*!< Directia de privire. */
    private boolean collisionOn = false; /*!< Flag coliziune activa. */

    // Animatie
    private int animFrame  = 0;
    private int animTimer  = 0;
    private static final int ANIM_SPEED = 8; // frame-uri de joc per frame de animatie
    private boolean moving = false;
    private enum Direction { DOWN, LEFT, RIGHT, UP }
    private Direction direction = Direction.DOWN;

    // Hitbox - dreptunghi de coliziune conform PDF
    public Rectangle normalBounds; /*!< Dreptunghiul de coliziune al playerului. */
    private static final int HB_OX = 6, HB_OY = 6;
    private static final int HB_W  = DEFAULT_CREATURE_WIDTH  - 12;
    private static final int HB_H  = DEFAULT_CREATURE_HEIGHT - 8;

    private KeyManager keyManager; /*!< Managerul de taste. */
    private GameMap    map;        /*!< Harta pentru coliziuni. */
    private HealthBar  bar;

    /*! \brief Constructor.
        \param x          Pozitia initiala X.
        \param y          Pozitia initiala Y.
        \param keyManager Managerul de taste.
        \param map        Harta pentru coliziuni.
    */
    public Player(float x, float y, KeyManager keyManager, GameMap map) {
        this.x          = x;
        this.y          = y;
        this.keyManager = keyManager;
        this.map        = map;
        this.life       = DEFAULT_LIFE;
        this.speed      = DEFAULT_SPEED;
        this.normalBounds = new Rectangle(HB_OX, HB_OY, HB_W, HB_H);
        this.bar        = new HealthBar(this, 10);
    }

    /*! \brief Actualizeaza pozitia playerului la fiecare frame.
        Citeste inputul, seteaza directia, aplica miscarea cu coliziuni.
    */
    public void update() {
        xMove = 0;
        yMove = 0;
        collisionOn = false;

        if (keyManager.up)    { yMove = -speed; direction = Direction.UP; }
        if (keyManager.down)  { yMove =  speed; direction = Direction.DOWN; }
        if (keyManager.left)  { xMove = -speed; facingRight = false; direction = Direction.LEFT; }
        if (keyManager.right) { xMove =  speed; facingRight = true;  direction = Direction.RIGHT; }

        moving = (xMove != 0 || yMove != 0);
        if (moving) {
            animTimer++;
            if (animTimer >= ANIM_SPEED) {
                animTimer = 0;
                animFrame = (animFrame + 1) % 8;
            }
        } else {
            animTimer = 0;
            animFrame = 0;
        }

        // Miscare separata pe X si Y pentru alunecare de-a lungul peretilor
        if (xMove != 0) MoveX();
        if (yMove != 0) MoveY();

        bar.update();
    }

    /*! \brief Modifica pozitia caracterului pe axa X.
        Verifica coliziunile inainte de a aplica miscarea.
        Implementata conform PDF (pag 7): "x += xMove"
    */
    public void MoveX() {
        if (canMove(x + xMove, y))
            x += xMove;
    }

    /*! \brief Modifica pozitia caracterului pe axa Y.
        Verifica coliziunile inainte de a aplica miscarea.
    */
    public void MoveY() {
        if (canMove(x, y + yMove))
            y += yMove;
    }

    /*! \brief Verifica daca playerul poate ocupa pozitia (newX, newY).
        Implementata conform PDF pag 8 - verifica colturile hitbox-ului.
        "detectarea intersectiei dintre dreptunghiul ce defineste personajul
        si obiectele prin care nu se poate trece"
        \param newX Noua pozitie X propusa.
        \param newY Noua pozitie Y propusa.
        \return true daca miscarea este permisa.
    */
    private boolean canMove(float newX, float newY) {
        int ts = GameMap.TILE_SIZE;

        int entityLeft   = (int)(newX + normalBounds.x);
        int entityRight  = (int)(newX + normalBounds.x + normalBounds.width);
        int entityTop    = (int)(newY + normalBounds.y);
        int entityBottom = (int)(newY + normalBounds.y + normalBounds.height);

        int leftCol   = entityLeft   / ts;
        int rightCol  = entityRight  / ts;
        int topRow    = entityTop    / ts;
        int bottomRow = entityBottom / ts;

        // Verificam cele 4 colturi ale hitbox-ului
        if (map.isSolid(leftCol,  topRow))    return false;
        if (map.isSolid(rightCol, topRow))    return false;
        if (map.isSolid(leftCol,  bottomRow)) return false;
        if (map.isSolid(rightCol, bottomRow)) return false;

        return true;
    }

    /*! \brief Deseneaza playerul in coordonate lume (camera aplica transformarea).
        \param g Contextul grafic.
    */
    public void draw(Graphics g) {
        BufferedImage[] frames;
        switch (direction) {
            case LEFT:  frames = Assets.playerWalkLeft;  break;
            case RIGHT: frames = Assets.playerWalkRight; break;
            case UP:    frames = Assets.playerWalkUp;    break;
            default:    frames = Assets.playerWalkDown;  break;
        }

        // Cand sta pe loc arata frame 0 (static), cand merge animeaza
        int frameIdx = moving ? animFrame : 0;
        BufferedImage sprite = (frames != null) ? frames[frameIdx] : null;
        if (sprite != null) {
            g.drawImage(sprite, (int)x, (int)y, 64, 80, null);
        } else {
            g.setColor(new Color(80, 140, 220));
            g.fillRoundRect((int)x+4, (int)y+4, DEFAULT_CREATURE_WIDTH-8, DEFAULT_CREATURE_HEIGHT-8, 8, 8);
        }

        bar.draw(g);
    }

    public void reset()
    {
        life = 10;
    }

    public float getX()     { return x; }
    public float getY()     { return y; }
    public int getCenterX() { return (int)x + DEFAULT_CREATURE_WIDTH  / 2; }
    public int getCenterY() { return (int)y + DEFAULT_CREATURE_HEIGHT / 2; }
    public int getLife()    { return life; }

    public void takeDamage(int damage) { life = Math.min(10, Math.max(life - damage, 0)); }
}
