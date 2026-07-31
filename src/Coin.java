package PaooGame;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.geom.AffineTransform;

/*! \class Camera
    \brief Gestioneaza vizualizarea unei portiuni din lumea jocului.

      1. Se defineste pozitia si dimensiunea camerei
    2. Se configureaza matricea de vizualizare (AffineTransform)
    3. Se aplica matricea de vizualizare (translate + scale)
    4. Camera se misca dupa pozitia playerului
*/
public class Camera {

    private Rectangle bounds; /*!< Limitele vizibile ale camerei. */
    private double x;         /*!< Coordonata x a camerei in lume. */
    private double y;         /*!< Coordonata y a camerei in lume. */
    private double scale;     /*!< Factorul de scalare al camerei. */

    private int screenW; /*!< Latimea ecranului. */
    private int screenH; /*!< Inaltimea ecranului. */
    private int mapW;    /*!< Latimea hartii in pixeli. */
    private int mapH;    /*!< Inaltimea hartii in pixeli. */

    /*! \brief Constructor - defineste pozitia si dimensiunea camerei.
        \param x      Pozitia initiala X.
        \param y      Pozitia initiala Y.
        \param width  Latimea vizibila (ecran).
        \param height Inaltimea vizibila (ecran).
        \param mapW   Latimea totala a hartii.
        \param mapH   Inaltimea totala a hartii.
    */
    public Camera(double x, double y, double width, double height, int mapW, int mapH) {
        this.bounds  = new Rectangle((int)x, (int)y, (int)width, (int)height);
        this.x       = x;
        this.y       = y;
        this.scale   = 1.0;
        this.screenW = (int)width;
        this.screenH = (int)height;
        this.mapW    = mapW;
        this.mapH    = mapH;
    }

    /*! \brief Seteaza pozitia camerei (worldToScreen transform).
        \param x Noua coordonata X.
        \param y Noua coordonata Y.
    */
    public void setPosition(double x, double y) {
        this.x = x;
        this.y = y;
        this.bounds.x = (int)x;
        this.bounds.y = (int)y;
    }

    /*! \brief Seteaza factorul de scalare al camerei.
        \param scale Factorul de scara.
    */
    public void setScale(double scale) {
        this.scale = scale;
    }

    /*! \brief Aplica matricea de vizualizare pe contextul grafic.
        Transforma coordonatele lumii in coordonate de ecran.
        \param g2d Contextul grafic 2D.
    */
    public void apply(Graphics2D g2d) {
        AffineTransform transform = new AffineTransform();
        transform.translate(-x, -y);       // translarea pozitiei camerei
        transform.scale(scale, scale);     // aplicarea factorului de scala
        g2d.setTransform(transform);
    }

    /*! \brief Reseteaza transformarea contextului grafic la identitate.
        Necesar pentru desenarea HUD-ului in coordonate ecran.
        \param g2d Contextul grafic 2D.
    */
    public void reset(Graphics2D g2d) {
        g2d.setTransform(new AffineTransform());
    }

    /*! \brief Actualizeaza pozitia camerei pentru a centra playerul pe ecran.
        Camera se misca dupa pozitia personajului principal.
        Aplica clampare la marginile hartii.
        \param playerCenterX Centrul X al playerului in coordonate lume.
        \param playerCenterY Centrul Y al playerului in coordonate lume.
    */
    public void update(int playerCenterX, int playerCenterY) {
        double newX = playerCenterX - screenW / 2.0;
        double newY = playerCenterY - screenH / 2.0;

        // Clampare - camera nu depaseste limitele hartii
        if (newX < 0) newX = 0;
        if (newY < 0) newY = 0;
        if (mapW > screenW && newX + screenW > mapW) newX = mapW - screenW;
        if (mapH > screenH && newY + screenH > mapH) newY = mapH - screenH;

        setPosition(newX, newY);
    }

    /*! \brief Transforma coordonate din lume in coordonate de ecran.
        \param worldX Coordonata X in lume.
        \param worldY Coordonata Y in lume.
        \return Punctul transformat in coordonate ecran.
    */
    public java.awt.Point worldToScreen(int worldX, int worldY) {
        return new java.awt.Point((int)(worldX - x), (int)(worldY - y));
    }

    /*! \brief Transforma coordonate din ecran in coordonate de lume.
        \param screenX Coordonata X pe ecran.
        \param screenY Coordonata Y pe ecran.
        \return Punctul transformat in coordonate lume.
    */
    public java.awt.Point screenToWorld(int screenX, int screenY) {
        return new java.awt.Point((int)(screenX + x), (int)(screenY + y));
    }

    /*! \brief Returneaza limitele vizibile ale camerei. */
    public Rectangle getBounds() { return bounds; }

    public int getX()    { return (int)x; }
    public int getY()    { return (int)y; }
    public double getScale() { return scale; }
}
