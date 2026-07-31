package PaooGame.Graphics;

import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

/*! \class Assets
    \brief Singleton care gestioneaza toate resursele grafice ale jocului.
    Sablonul Singleton - imaginile sunt incarcate o singura data in memorie.
*/
public class Assets {

    private static boolean initialized = false; /*!< Flag Singleton - previne reinitializarea. */

    // Animatii Dash - strip de 8 frame-uri (48x64 per frame)
    public static BufferedImage[] playerWalkDown, playerWalkUp, playerWalkLeft, playerWalkRight;

    // Animatii Enemy (79x69 per frame)
    public static BufferedImage[] enemyIdle, enemyAttack;

    // Animatii Enemy2 - Andromalius (57x88 per frame)
    public static BufferedImage[] enemy2Walk;

    public static BufferedImage grass, soil, water, mountain, tree;
    public static BufferedImage rockUp, rockDown, rockLeft, rockRight, key, wall, wall2, floor, floor2, potion, chest, sword;
    public static BufferedImage wall2Niv2, floorNiv2, floor2Niv2, topDoorNiv2;
    // perete directional niv2: South=fata vazuta de jos, North=cap sus, Left=stanga, Right=dreapta
    public static BufferedImage wallNiv2, wallNiv2South, wallNiv2North, wallNiv2Left, wallNiv2Right;
    public static BufferedImage leftDoor, rightDoor, torch, topDoor, coin;
    // Tileset din Tiled pentru Nivel2 (80 tile-uri, 16x16px, 16 coloane)
    public static BufferedImage[] tiledTiles;
    // Tileset SmoothdungeonTileset pentru Nivel3 (1092 tile-uri, 16x16px, 39 coloane)
    public static BufferedImage[] tiledTiles3;
    // Boss Nivel3: 12 animatii, fiecare ca BufferedImage[]
    // Ordinea: 0=Appear,1=Attack_01,2=Attack_02,3=Attack_03,4=Attack_03fire,
    //           5=Death,6=Hit,7=Idle,8=Jump,9=Run,10=Shout,11=Walk
    public static BufferedImage[][] bossFrames;
    public static BufferedImage doorFrameLeft, doorFrameRight;
    public static BufferedImage[] doorAnim;

    /*! \brief Initializeaza resursele grafice - apelata o singura data (Singleton). */
    public static void Init() {
        if (initialized) return;
        initialized = true;

        SpriteSheet sheet = new SpriteSheet(ImageLoader.LoadImage("/textures/PaooGameSpriteSheet.png"));
        SpriteSheet sheet2    = new SpriteSheet(ImageLoader.LoadImage("/textures/Dungeon_Tileset.png"));
        SpriteSheet sheetNiv2 = new SpriteSheet(ImageLoader.LoadImage("/textures/niv2/Dungeon_Tileset.png"));
        SpriteSheet.setTileSize(16, 16);
        SpriteSheet tiledSheet = new SpriteSheet(ImageLoader.LoadImage("/textures/niv2/tileset_gray.png"));
        tiledTiles = new BufferedImage[80];
        for (int id = 0; id < 80; id++)
            tiledTiles[id] = tiledSheet.crop(id % 16, id / 16);

        // Nivel3: SmoothdungeonTileset (624x448, 39 cols x 28 rows = 1092 tiles)
        SpriteSheet.setTileSize(16, 16);
        SpriteSheet smoothSheet = new SpriteSheet(ImageLoader.LoadImage("/textures/niv3/SmoothdungeonTileset.png"));
        tiledTiles3 = new BufferedImage[1092];
        for (int id = 0; id < 1092; id++)
            tiledTiles3[id] = smoothSheet.crop(id % 39, id / 39);

        if (sheet == null) { System.err.println("EROARE: SpriteSheet null!"); return; }

        // Incarca animatiile Dash (48x64 per frame, 8 frame-uri per strip)
        SpriteSheet.setTileSize(48, 64);
        playerWalkDown  = loadFrames(new SpriteSheet(ImageLoader.LoadImage("/textures/Dash_Down.png")),  0, 0, 8);
        playerWalkUp    = loadFrames(new SpriteSheet(ImageLoader.LoadImage("/textures/Dash_Up.png")),    0, 0, 8);
        playerWalkLeft  = loadFrames(new SpriteSheet(ImageLoader.LoadImage("/textures/Dash_Left_Down.png")),  0, 0, 8);
        playerWalkRight = loadFrames(new SpriteSheet(ImageLoader.LoadImage("/textures/Dash_Right_Down.png")), 0, 0, 8);

        // Animatii enemy (79x69 per frame)
        SpriteSheet.setTileSize(79, 69);
        enemyIdle   = loadFrames(new SpriteSheet(ImageLoader.LoadImage("/textures/enemy/IDLE.png")),   0, 0, 4);
        enemyAttack = loadFrames(new SpriteSheet(ImageLoader.LoadImage("/textures/enemy/ATTACK.png")), 0, 0, 8);

        // Animatii enemy2 - Andromalius (57x88 per frame)
        SpriteSheet.setTileSize(57, 88);
        enemy2Walk  = loadFrames(new SpriteSheet(ImageLoader.LoadImage("/textures/enemy2/andromalius-57x88.png")), 0, 0, 4);

        key                = ImageLoader.LoadImage("/textures/key/key_big.png");

        SpriteSheet.setTileSize(16, 16);

        chest              = sheet2.crop(6, 9);
        potion             = sheet2.crop(7, 9);
        SpriteSheet.setTileSize(16, 16);
        wallNiv2           = sheetNiv2.crop(2, 0);
        wall2Niv2          = sheetNiv2.crop(0, 1);
        floorNiv2          = sheetNiv2.crop(2, 2);
        floor2Niv2         = sheetNiv2.crop(7, 0);
        topDoorNiv2        = sheetNiv2.crop(6, 4);
        // pereti directionali niv2 - ajusteaza col/row daca apar gresit
        wallNiv2South      = sheetNiv2.crop(2, 1); // fata peretelui (jos)
        wallNiv2North      = sheetNiv2.crop(2, 0); // capul peretelui (sus)
        wallNiv2Left       = sheetNiv2.crop(0, 2); // perete stanga (vertical)
        wallNiv2Right      = sheetNiv2.crop(4, 2); // perete dreapta (vertical)
        sword              = tiledTiles[77];
        coin               = tiledTiles[13];
        torch              = sheet2.crop(0, 9);
        topDoor            = sheet2.crop(6, 4);
        wall               = sheet2.crop(2, 0);
        wall2              = sheet2.crop(0, 1);
        floor              = sheet2.crop(2, 2);
        floor2             = sheet2.crop(7, 0);
        leftDoor           = sheet2.crop(6, 6);
        rightDoor          = sheet2.crop(7, 6);
        doorFrameLeft      = sheet2.crop(6, 5);  // rama stanga deschisa
        doorFrameRight     = sheet2.crop(7, 5);  // rama dreapta deschisa
        // Animatie deschidere usa: closed → mid → open
        doorAnim = new BufferedImage[]{
            sheet2.crop(6, 6),
            sheet2.crop(6, 7),
            sheet2.crop(6, 8),
        };
        SpriteSheet.setTileSize(48, 48);
        rockUp             = sheet.crop(2, 2);
        rockDown           = sheet.crop(3, 2);
        rockLeft           = sheet.crop(0, 3);
        rockRight          = sheet.crop(1, 3);

        // Boss Nivel3 - animatii incarcate din PNG-uri individuale, scalate la 192x144
        String[][] bossAnimDef = {
            {"Appear",        "Appear",    "21"},
            {"Attack_01",     "Attack_01", "21"},
            {"Attack_02",     "Attack_02", "21"},
            {"Attack_03",     "Attack_03", "27"},
            {"Attack_03fire", "Fire",      "27"},
            {"Death",         "Death",     "27"},
            {"Hit",           "Hit",       "16"},
            {"Idle",          "Idle",      "27"},
            {"Jump",          "Jump",      "21"},
            {"Run",           "Run",       "16"},
            {"Shout",         "Shout",     "27"},
            {"Walk",          "Walk",      "20"},
        };
        bossFrames = new BufferedImage[bossAnimDef.length][];
        for (int i = 0; i < bossAnimDef.length; i++) {
            String folder = bossAnimDef[i][0];
            String prefix = bossAnimDef[i][1];
            int    count  = Integer.parseInt(bossAnimDef[i][2]);
            bossFrames[i] = new BufferedImage[count];
            // Frame-urile de foc (IDX_FIRE=4) sunt 2048x1536 → scalate la 512x384
            // ca boss-ul sa apara la aceeasi dimensiune ca in celelalte animatii (256x192)
            int sw = (i == 4) ? 512 : 256;
            int sh = (i == 4) ? 384 : 192;
            for (int f = 0; f < count; f++) {
                String path = "/textures/boss/" + folder + "/" + prefix + "_" + String.format("%04d", f + 1) + ".png";
                try {
                    java.net.URL url = ImageLoader.class.getResource(path);
                    if (url != null)
                        bossFrames[i][f] = scaleTo(ImageIO.read(url), sw, sh);
                } catch (Exception ignored) {}
            }
        }

        System.out.println("Assets initializate (Singleton).");
    }

    private static BufferedImage scaleTo(BufferedImage src, int w, int h) {
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = out.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2d.drawImage(src, 0, 0, w, h, null);
        g2d.dispose();
        return out;
    }

    private static BufferedImage[] loadFrames(SpriteSheet sheet, int startCol, int row, int count) {
        BufferedImage[] frames = new BufferedImage[count];
        for (int i = 0; i < count; i++)
            frames[i] = sheet.crop(startCol + i, row);
        return frames;
    }
}
