package PaooGame;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

/*! \class KeyManager
    \brief gestioneaza inputul de la tastatura.
    retine starea fiecarei taste intr-un vector boolean[256].
    flagurile up/down/left/right sunt citite de player la fiecare frame.
*/
public class KeyManager implements KeyListener {

    private boolean[] keys; // vector de flaguri pentru toate tastele [0-255]

    public boolean up;    // tasta w apasata - miscare sus
    public boolean down;  // tasta s apasata - miscare jos
    public boolean left;  // tasta a apasata - miscare stanga
    public boolean right; // tasta d apasata - miscare dreapta
    public boolean inventory;
    public boolean pickup;
    public boolean openDoor;
    public boolean attack;

    private int[] movementKeys; // keys for

    /*! \brief constructor - aloca vectorul de taste. */
    public KeyManager() {
        keys = new boolean[256]; movementKeys = new int[] { 87, 83, 65, 68 };
    }

    /*! \brief actualizeaza flagurile directionale pe baza vectorului keys.
        apelata in update() din game la fiecare frame.
    */

    public void setMovementKeys(int[] v)
    {
        this.movementKeys = v;
    }

    public void Update() {
        up    = keys[movementKeys[0]];
        down  = keys[movementKeys[1]];
        left  = keys[movementKeys[2]];
        right = keys[movementKeys[3]];
        inventory = keys[KeyEvent.VK_E];
        pickup    = keys[KeyEvent.VK_P];
        openDoor  = keys[KeyEvent.VK_T];
        attack    = keys[KeyEvent.VK_F];
    }

    /*! \brief seteaza tasta apasata ca true in vector.
        \param e evenimentul de tastatura
    */
    @Override
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() >= 0 && e.getKeyCode() < keys.length)
            keys[e.getKeyCode()] = true;
    }

    /*! \brief seteaza tasta eliberata ca false in vector.
        \param e evenimentul de tastatura
    */
    @Override
    public void keyReleased(KeyEvent e) {
        if (e.getKeyCode() >= 0 && e.getKeyCode() < keys.length)
            keys[e.getKeyCode()] = false;
    }

    @Override
    public void keyTyped(KeyEvent e) {} // neutilizat
}