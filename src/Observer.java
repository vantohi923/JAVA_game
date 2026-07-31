package PaooGame;

import PaooGame.GameWindow.GameWindow;
import PaooGame.Graphics.Assets;
import PaooGame.Tiles.Tile;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.net.URL;
import java.util.ArrayList;

/*! \class LevelLoader
    \brief Gestioneaza incarcarea, update-ul si desenarea unui nivel de joc.

    Foloseste Camera cu AffineTransform conform PDF PAOO L08-L13.
    Imaginea de fundal e desenata in coordonate lume, camera aplica
    transformarea prin g2d.setTransform().
    Pentru HUD se reseteaza transformarea la identitate.
*/
public class LevelLoader {

    private GameWindow    window;
    private Game          game;
    private KeyManager    keyManager;
    private Inventory     inventory;

    private GameMap       map;     /*!< Harta pentru coliziuni (din CSV). */
    private Player        player;  /*!< Personajul principal. */
    private Camera        camera;  /*!< Camera cu AffineTransform. */
    private BufferedImage bgImage; /*!< Imaginea de fundal a nivelului. */
    private boolean       inventoryActive = false;
    private boolean       prevE = false;
    private boolean       prevT = false;
    private boolean       nearKey = false;
    private boolean       nearDoor = false;
    private boolean       nearPotion = false;
    private boolean       nearEnemy = false;
    private boolean       nearSword = false;
    private boolean       doorAnimating = false;
    private int           doorAnimFrame = 0;
    private int           doorAnimTimer = 0;
    private int           doorAnimX, doorAnimY;
    private static final int DOOR_ANIM_SPEED = 12;
    private ArrayList<Enemy> enemies = null;
    private Boss             boss    = null;
    private boolean          prevF   = false;
    private boolean          prevI   = false;
    private AudioPlayer      audioPlayer = new AudioPlayer();
    private Enemy            focusedEnemy = null;

    private int              currentCoins = 0;
    private int              currentPotionsUsed = 0;
    private int              currentKills = 0;

    public LevelLoader(GameWindow wnd, Game game, KeyManager keyManager) {
        this.window     = wnd;
        this.game       = game;
        this.keyManager = keyManager;
        this.inventory  = new Inventory();
    }

    /*! \brief Incarca un nivel: CSV pentru coliziuni + imagine pentru vizual.
        \param csvPath   Calea catre CSV in resurse.
        \param imagePath Calea catre imaginea de fundal in resurse.
    */

    public void loadLevelInfo() {
        LevelInfo info = game.GetLevelInfo();

        for(int i = 0;i < info.hp.size();i++)
        {
            Enemy en;
            switch(info.level.get(i)) {
                case 1:
                    en = new Enemy(info.level.get(i), info.damage.get(i));
                    break;
                case 2:
                    en = new Enemy2(info.level.get(i), info.damage.get(i));
                    break;
                case 3:
                    en = new Boss(info.hp.get(i), info.damage.get(i));
                    break;
                default:
                    en = new Enemy(1, 4);
            }
            en.x = info.x.get(i);
            en.y = info.y.get(i);
            en.setMap(map);
            en.setPlayer(player);
            enemies.add(en);
        }
    }

    public void loadLevel(String csvPath, String imagePath) {
        map = new GameMap(csvPath);
        map.setUseNiv2(csvPath.contains("Nivel2"));
        map.setUseNiv3(csvPath.contains("Nivel3"));

        enemies     = new ArrayList<>();
        boss        = null;

        if(game.GetLevelInfo() != null && !game.GetLevelInfo().x.isEmpty()) {
            loadLevelInfo();
        } else {
            if (csvPath.contains("Nivel1")) {
                Enemy en;
                en = new EnemyFactory().createEnemy(1, 4);
                en.x = 8 * Tile.TILE_HEIGHT;
                en.y = 7 * Tile.TILE_WIDTH;
                en.speed = 2;
                en.setMap(map);
                enemies.add(en);
            } else if (csvPath.contains("Nivel2")) {
                enemies = new ArrayList<>();

                // Camera stanga mare
                Enemy en1 = new EnemyFactory().createEnemy(1, 4);
                en1.x = 22 * GameMap.TILE_SIZE;
                en1.y = 7 * GameMap.TILE_SIZE;
                en1.speed = 2;
                en1.setMap(map);
                enemies.add(en1);

                // Camera dreapta mare (Andromalius)
                Enemy2 en2 = new EnemyFactory().createEnemy2(2, 2);
                en2.x = 60 * GameMap.TILE_SIZE;
                en2.y = 7 * GameMap.TILE_SIZE;
                en2.speed = 3.5;
                en2.setMap(map);
                enemies.add(en2);

                // Camera de jos
                Enemy en3 = new EnemyFactory().createEnemy(1, 4);
                en3.x = 46 * GameMap.TILE_SIZE;
                en3.y = 32 * GameMap.TILE_SIZE;
                en3.speed = 2.5;
                en3.setMap(map);
                enemies.add(en3);
            } else if (csvPath.contains("Nivel3")) {
                // Garda 1 - intrare sala tronului
                Enemy en1 = new EnemyFactory().createEnemy(1, 3);
                en1.x = 15 * GameMap.TILE_SIZE;
                en1.y = 20 * GameMap.TILE_SIZE;
                en1.speed = 2;
                en1.setMap(map);
                enemies.add(en1);

                // Garda 2 - garda cheii
                Enemy en2 = new EnemyFactory().createEnemy(1, 3);
                en2.x = 38 * GameMap.TILE_SIZE;
                en2.y = 6 * GameMap.TILE_SIZE;
                en2.speed = 2.5;
                en2.setMap(map);
                enemies.add(en2);

                // Boss - centrul salii tronului
                boss = new EnemyFactory().createBoss(15, 3);
                boss.x = 25 * GameMap.TILE_SIZE;
                boss.y = 19 * GameMap.TILE_SIZE;
                boss.speed = 2.5;
                boss.setMap(map);
                enemies.add(boss);
            }
        }

        try {
            URL url = getClass().getResource(imagePath);
            if (url != null) bgImage = ImageIO.read(url);
            else System.err.println("Imaginea negasita: " + imagePath);
        } catch (Exception e) {
            System.err.println("Eroare imagine: " + e.getMessage());
        }

        // Pozitie start - prima celula walkable
        float startX = GameMap.TILE_SIZE * 40;
        float startY = GameMap.TILE_SIZE * 25;

        outer:
        for (int r = 2; r < map.getRows(); r++)
            for (int c = 2; c < map.getCols(); c++)
                if (!map.isSolid(c, r)) {
                    startX = c * GameMap.TILE_SIZE;
                    startY = r * GameMap.TILE_SIZE;
                    break outer;
                }

        inventory.reset();
        player = new Player(startX, startY, keyManager, map);

        for(Enemy e : enemies)
            e.setPlayer(player);

        // Camera initializata cu dimensiunile ecranului si ale hartii
        camera = new Camera(0, 0,
                window.GetWndWidth(), window.GetWndHeight(),
                map.getWidthPx(), map.getHeightPx());


        if(game.isAudioOn()) {
            audioPlayer.load(LevelLoader.class.getResource("/audio/freesound_community-echo-dungeon.wav").getPath());
            audioPlayer.setVolume(0.7f);
            audioPlayer.play(true);
        }
        System.out.println("Nivel incarcat: " + csvPath + " | Start: " + (int)startX + "," + (int)startY);
    }

    /*! \brief Actualizeaza starea nivelului la fiecare frame. */
    public void update() {
        if (map == null || player == null) return;
        keyManager.Update();
        player.update();
        map.setPlayerPos(player.getCenterX(), player.getCenterY());

        for(Enemy e : enemies) {
            e.updateAI();
            int dx = e.x - player.getCenterX();
            int dy = e.y - player.getCenterY();
            if(dx * dx + dy * dy < 2500)
            {
                nearEnemy = true;
                focusedEnemy = e;
            }
        }

        try{
            camera.update(player.getCenterX(), player.getCenterY());
        } catch(NullPointerException ex) {
            System.out.println(ex.getMessage());
        }

        boolean eNow = keyManager.pickup;
        if (eNow && !prevE) {
            tryPickupKey();
            tryPickupPotion();
            tryPickupSword();
        }
        prevE = eNow;

        boolean fNow = keyManager.attack;
        if (fNow && !prevF) {
            tryAttackBoss();
            if(inventory.hasSword() && focusedEnemy != null)
                focusedEnemy.takeDamage(4);
        }
        prevF = fNow;

        nearKey = checkNearKey();
        checkNearCoin();
        nearPotion = checkNearPotion();
        nearSword = checkNearSword();
        nearDoor = (map.findDoorNear(player.getX(), player.getY()) != null) && inventory.hasKey();

        boolean tNow = keyManager.openDoor;
        if (tNow && !prevT && !doorAnimating && inventory.hasKey()) {
            Point doorPos = map.findDoorNear(player.getX(), player.getY());
            if (doorPos != null) {
                inventory.removeKey(0);
                doorAnimX = doorPos.x;
                doorAnimY = doorPos.y;
                if(map.openDoorsNear(player.getX(), player.getY()))
                {
                    if(game.isAudioOn()) audioPlayer.stop();
                    game.UpdateStats(currentCoins, currentKills, currentPotionsUsed);
                    game.SetState(GameState.VICTORY);
                }
                doorAnimating = true;
                doorAnimFrame = 0;
                doorAnimTimer = 0;
            }
        }
        prevT = tNow;

        if (doorAnimating) {
            doorAnimTimer++;
            if (doorAnimTimer >= DOOR_ANIM_SPEED) {
                doorAnimTimer = 0;
                doorAnimFrame++;
                if (doorAnimFrame >= Assets.doorAnim.length)
                    doorAnimating = false;
            }
        }
    }

    // Pregatim date (info inamici, player etc.) pentru salvarea nivelului
    public void prepareLevelInfoForSave() {
        LevelInfo info = game.GetLevelInfo();
        if (info == null) return;

        info.playerX = (int) player.getX();
        info.playerY = (int) player.getY();
        info.playerHP = player.getLife();
        info.inventory = "sabie=" + inventory.hasSword() + ";cheie=" + inventory.hasKey();

        info.x.clear();
        info.y.clear();
        info.hp.clear();
        info.damage.clear();
        info.level.clear();

        for (Enemy e : enemies) {
            if (e.getHP() != 0) {
                info.x.add(e.x);
                info.y.add(e.y);
                info.hp.add(e.getHP());
                info.damage.add(e.getDamage());
                info.level.add(e.getLevel());
            }
        }
    }

    private boolean checkNearCoin() {
        int tileCol = (int)(player.getX() / GameMap.TILE_SIZE);
        int tileRow = (int)(player.getY() / GameMap.TILE_SIZE);

        for (int dr = -1; dr <= 1; dr++) {
            for (int dc = -1; dc <= 1; dc++) {
                int wx = (tileCol + dc) * GameMap.TILE_SIZE;
                int wy = (tileRow + dr) * GameMap.TILE_SIZE;
                Item item = map.getItemAt(wx, wy);
                if (item instanceof Coin && !((Coin) item).isTaken()) {
                    ((Coin) item).take(player);
                    map.setItemAt(wx, wy, item);
                    currentCoins++;
                    return true;
                }
            }
        }
        return false;
    }

    private boolean checkNearPotion() {
        int tileCol = (int)(player.getX() / GameMap.TILE_SIZE);
        int tileRow = (int)(player.getY() / GameMap.TILE_SIZE);
        for (int dr = -1; dr <= 1; dr++) {
            for (int dc = -1; dc <= 1; dc++) {
                int wx = (tileCol + dc) * GameMap.TILE_SIZE;
                int wy = (tileRow + dr) * GameMap.TILE_SIZE;
                Item item = map.getItemAt(wx, wy);
                if (item instanceof Potion && !item.beenUsed()) return true;
            }
        }
        return false;
    }

    private boolean checkNearKey() {
        int tileCol = (int)(player.getX() / GameMap.TILE_SIZE);
        int tileRow = (int)(player.getY() / GameMap.TILE_SIZE);
        for (int dr = -1; dr <= 1; dr++) {
            for (int dc = -1; dc <= 1; dc++) {
                int wx = (tileCol + dc) * GameMap.TILE_SIZE;
                int wy = (tileRow + dr) * GameMap.TILE_SIZE;
                Item item = map.getItemAt(wx, wy);
                if (item instanceof Key && !item.beenUsed()) return true;
            }
        }
        return false;
    }

    private boolean checkNearSword() {
        int tileCol = (int)(player.getX() / GameMap.TILE_SIZE);
        int tileRow = (int)(player.getY() / GameMap.TILE_SIZE);
        for (int dr = -1; dr <= 1; dr++) {
            for (int dc = -1; dc <= 1; dc++) {
                int wx = (tileCol + dc) * GameMap.TILE_SIZE;
                int wy = (tileRow + dr) * GameMap.TILE_SIZE;
                Item item = map.getItemAt(wx, wy);
                if (item instanceof Sword) return true;
            }
        }
        return false;
    }

    private void tryPickupKey() {
        int tileCol = (int)(player.getX() / GameMap.TILE_SIZE);
        int tileRow = (int)(player.getY() / GameMap.TILE_SIZE);

        for (int dr = -1; dr <= 1; dr++) {
            for (int dc = -1; dc <= 1; dc++) {
                int wx = (tileCol + dc) * GameMap.TILE_SIZE;
                int wy = (tileRow + dr) * GameMap.TILE_SIZE;
                Item item = map.getItemAt(wx, wy);
                if (item instanceof Key && !item.beenUsed()) {
                    try {
                        inventory.addItem(item);
                        item.use(player);
                        return;
                    } catch (InventoryFullException ex) {
                        System.out.println("Inventar plin!");
                        return;
                    }
                }
            }
        }
    }

    private void tryAttackBoss() {
        if (boss == null || boss.isDead()) return;
        double dx   = boss.x - player.getX();
        double dy   = boss.y - player.getY();
        double dist = Math.sqrt(dx * dx + dy * dy);
        if (dist < 130) boss.takeDamageFromPlayer(1);
    }

    private void tryPickupPotion() {
        int tileCol = (int)(player.getX() / GameMap.TILE_SIZE);
        int tileRow = (int)(player.getY() / GameMap.TILE_SIZE);

        for (int dr = -1; dr <= 1; dr++) {
            for (int dc = -1; dc <= 1; dc++) {
                int wx = (tileCol + dc) * GameMap.TILE_SIZE;
                int wy = (tileRow + dr) * GameMap.TILE_SIZE;
                Item item = map.getItemAt(wx, wy);
                if (item instanceof Potion && !item.beenUsed()) {
                    try {
                        inventory.addItem(item);
                        item.use(player);
                        currentPotionsUsed++;
                        return;
                    } catch (InventoryFullException ex) {
                        System.out.println("Inventar plin!");
                        return;
                    }
                }
            }
        }
    }

    private void tryPickupSword() {
        int tileCol = (int)(player.getX() / GameMap.TILE_SIZE);
        int tileRow = (int)(player.getY() / GameMap.TILE_SIZE);

        for (int dr = -1; dr <= 1; dr++) {
            for (int dc = -1; dc <= 1; dc++) {
                int wx = (tileCol + dc) * GameMap.TILE_SIZE;
                int wy = (tileRow + dr) * GameMap.TILE_SIZE;
                Item item = map.getItemAt(wx, wy);
                if (item instanceof Sword) {
                    try {
                        if(!((Sword)item).isTaken())
                            inventory.addItem(item);
                        ((Sword)item).take();
                        return;
                    } catch (InventoryFullException ex) {
                        System.out.println("Inventar plin!");
                        return;
                    }
                }
            }
        }
    }

    /*! \brief Deseneaza nivelul folosind Camera cu AffineTransform.
        Conform PDF: aplica camera pe g2d, deseneaza in coordonate lume,
        apoi reseteaza pentru HUD.
        \param g Contextul grafic.
    */
    public void draw(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;

        // Fundal negru
        g2d.setColor(new Color(5, 5, 8));
        g2d.fillRect(0, 0, window.GetWndWidth(), window.GetWndHeight());

        if (map == null || player == null) {
            g2d.setColor(Color.WHITE);
            g2d.drawString("Se incarca...", 100, 100);
            return;
        }

        AffineTransform old = g2d.getTransform();

        // Aplicam camera - transforma coordonatele lumii in coordonate ecran
        camera.apply(g2d);

        // Desenam tot in coordonate LUME (camera face transformarea)
        if (bgImage != null) {
            g2d.drawImage(bgImage, 0, 0, map.getWidthPx(), map.getHeightPx(), null);
        } else {
            map.draw(g2d, 0, 0, map.getWidthPx(), map.getHeightPx());
        }

        player.draw(g2d);
        for(Enemy e: enemies) {
            if(map.isVisible(e.x / GameMap.TILE_SIZE, e.y / GameMap.TILE_SIZE) || map.isExplored(e.x / GameMap.TILE_SIZE, e.y / GameMap.TILE_SIZE))
                e.draw(g);
        }

        if (doorAnimating && doorAnimFrame < Assets.doorAnim.length) {
            int ts = GameMap.TILE_SIZE;
            g2d.drawImage(Assets.doorAnim[doorAnimFrame],
                    doorAnimX - 4, doorAnimY - 8, ts + 8, ts + 8, null);
        }

        camera.reset(g2d);
        drawHUD(g2d);

        if(player.getLife() == 0)
                game.SetState(GameState.GAME_OVER);

        if(keyManager.inventory && !prevI)
            inventoryActive = !inventoryActive;

        prevI = keyManager.inventory;

        if(inventoryActive) {
            g2d.setTransform(old);
            inventory.draw(g2d, window);
        }
    }

    /*! \brief Deseneaza HUD-ul in coordonate ecran (dupa reset camera).
        \param g2d Contextul grafic resetat.
    */
    private void drawHUD(Graphics2D g2d) {
        g2d.setColor(new Color(0, 0, 0, 160));
        g2d.fillRect(0, 0, window.GetWndWidth(), 22);
        g2d.setColor(new Color(200, 200, 200));
        g2d.setFont(new Font("Monospaced", Font.PLAIN, 12));
        g2d.drawString("WASD = Miscare  |  ESC = Meniu  |  Pos: " +
                (int)player.getX() + "," + (int)player.getY() + " | HP: " + player.getLife() + " | Coins: " + currentCoins, 8, 15);

        if (nearEnemy && inventory.hasSword())  drawPrompt(g2d, "Apasa F pentru a ataca inamicul",  new Color(180, 120, 50));
        if (nearDoor)   drawPrompt(g2d, "Apasa T pentru a deschide usa",  new Color(180, 120, 50));
        if (nearKey)    drawPrompt(g2d, "Apasa P pentru a lua cheia",     new Color(255, 220, 50));
        if (nearPotion) drawPrompt(g2d, "Apasa P pentru a lua potiunea",  new Color(73, 180, 237));
        if (nearSword) drawPrompt(g2d, "Apasa P pentru a lua sabia",  new Color(239, 51, 51));

        if (boss != null && !boss.isDead()) {
            boss.drawHpBar(g2d, window.GetWndWidth());
            double bdx = boss.x - player.getX();
            double bdy = boss.y - player.getY();
            if (bdx * bdx + bdy * bdy < 130 * 130)
                drawPrompt(g2d, "Apasa F pentru a ataca boss-ul", new Color(220, 50, 50));
        }
    }

    private void drawPrompt(Graphics2D g2d, String msg, Color color) {
        g2d.setFont(new Font("Monospaced", Font.BOLD, 16));
        FontMetrics fm = g2d.getFontMetrics();
        int msgW = fm.stringWidth(msg);
        int msgX = (window.GetWndWidth() - msgW) / 2;
        int msgY = window.GetWndHeight() / 2 + 80;

        g2d.setColor(new Color(0, 0, 0, 180));
        g2d.fillRoundRect(msgX - 10, msgY - 20, msgW + 20, 30, 8, 8);
        g2d.setColor(color);
        g2d.drawString(msg, msgX, msgY);
    }

    public void handleWheel(int scroll) {
        inventory.handleScroll(scroll);
    }
}
