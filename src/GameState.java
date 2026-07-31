package PaooGame;

import PaooGame.Graphics.Assets;

import java.awt.*;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

/*! \class GameMap
    \brief Incarca harta din fisier CSV si o deseneaza tile cu tile.
    Valori: 479/557 = podea (walkable), 88 = perete (solid), 68 = obiect (solid), -1 = gol (solid).
*/
public class GameMap {

    public static final int TILE_SIZE = 32; /*!< Dimensiunea unui tile in pixeli. */
    private HashMap<Point, Item> items;
    private HashSet<Point> openedDoors = new HashSet<>();
    private FogOfWar fogOfWar;

    private int[][] mapData; /*!< Matricea cu datele hartii citite din CSV. */
    private int rows;        /*!< Numarul de randuri. */
    private int cols;        /*!< Numarul de coloane. */

    private boolean useNiv2 = false;
    private boolean useNiv3 = false;

    // Flyweight - culori definite o singura data in memorie
    private static final Color COLOR_FLOOR1 = new Color(45, 45, 55);
    private static final Color COLOR_GRID   = new Color(60, 60, 72, 60);

    /*! \brief Constructor. Incarca harta din CSV.
        \param csvPath Calea catre CSV in resurse (ex: "/maps/Nivel1.csv").
    */
    public GameMap(String csvPath) {
        items = new HashMap<>();
        loadFromCSV(csvPath);
    }

    /*! \brief Citeste CSV-ul si construieste matricea int[][]. */
    private void loadFromCSV(String csvPath) {
        try {
            InputStream is = getClass().getResourceAsStream(csvPath);
            if (is == null) { System.err.println("CSV negasit: " + csvPath); createDefaultMap(); return; }
            BufferedReader br = new BufferedReader(new InputStreamReader(is));
            List<int[]> lines = new ArrayList<>();
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] tokens = line.split(",");
                int[] row = new int[tokens.length];
                for (int i = 0; i < tokens.length; i++) {
                    row[i] = Integer.parseInt(tokens[i].trim());
                }
                lines.add(row);
            }
            br.close();
            rows = lines.size();
            cols = lines.isEmpty() ? 0 : lines.get(0).length;
            mapData = new int[rows][cols];
            for (int r = 0; r < rows; r++) mapData[r] = lines.get(r);
            System.out.println("Harta incarcata: " + rows + "x" + cols + " din " + csvPath);
            fogOfWar = new FogOfWar(rows, cols, 0, 0);
        } catch (Exception e) {
            System.err.println("Eroare CSV: " + e.getMessage());
            createDefaultMap();
        }
    }

    public Item getItemAt(int x, int y)
    {
        return items.get(new Point(x, y));
    }
    public void setPlayerPos(int x, int y) { fogOfWar.setPlayerPosition(x, y); }
    public void setItemAt(int x, int y, Item item)
    {
        items.put(new Point(x, y), item);
    }
    public boolean isVisible(int x, int y) { return fogOfWar.isVisible(x, y); }
    public boolean isExplored(int x, int y) { return fogOfWar.isExplored(x, y); }

    /*! \brief Harta default de fallback. */
    private void createDefaultMap() {
        rows = 15; cols = 20;
        mapData = new int[rows][cols];
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++)
                mapData[r][c] = (r==0||r==rows-1||c==0||c==cols-1) ? 88 : 479;
    }

    /*! \brief Deseneaza harta tinand cont de camera. Deseneaza doar tile-urile vizibile.
        \param g Contextul grafic. \param camX X camera. \param camY Y camera.
        \param screenW Latimea ecran. \param screenH Inaltimea ecran.
    */
    public void draw(Graphics g, int camX, int camY, int screenW, int screenH) {
        int startCol = Math.max(0, camX / TILE_SIZE);
        int startRow = Math.max(0, camY / TILE_SIZE);
        int endCol   = Math.min(cols, (camX + screenW) / TILE_SIZE + 2);
        int endRow   = Math.min(rows, (camY + screenH) / TILE_SIZE + 2);
        for (int row = startRow; row < endRow; row++) {
            for (int col = startCol; col < endCol; col++) {
                int sx = col * TILE_SIZE - camX;
                int sy = row * TILE_SIZE - camY;
                if (fogOfWar.isVisible(col, row)) {
                    drawTile(g, mapData[row][col],
                            col * TILE_SIZE - camX,
                            row * TILE_SIZE - camY,
                            row, col);
                }
                else if (fogOfWar.isExplored(col, row)) {
                    drawTile(g, mapData[row][col], sx, sy, row, col);
                    g.setColor(new Color(0, 0, 0, 120));
                    g.fillRect(
                                sx,
                                sy,
                                TILE_SIZE,
                                TILE_SIZE
                    );
                }
                else {
                    g.setColor(new Color(0, 0, 0, 220));
                    g.fillRect(
                            col * TILE_SIZE - camX,
                            row * TILE_SIZE - camY,
                            TILE_SIZE,
                            TILE_SIZE
                    );
                }
            }
        }
    }

    private boolean isFloor(int col, int row) {
        if (col < 0 || row < 0 || col >= cols || row >= rows) return false;
        int v = mapData[row][col];
        if (useNiv3)
            return v == 517 || v == 200 || v == 201;
        if (useNiv2)
            return v == 17 || v == 200 || v == 201 || v == 39 || v == 58 || v == 59 || v == 60;
        return v == 479 || v == 557 || v == 68 || v == 67 || v == 65 || v == 62 || v == 60 || v == 63 || v == 61
            || v == 17 || v == 200 || v == 201;
    }

    private java.awt.image.BufferedImage getWallNiv2(int row, int col) {
        boolean floorSouth = isFloor(col, row + 1);
        boolean floorNorth = isFloor(col, row - 1);
        boolean floorWest  = isFloor(col - 1, row);
        boolean floorEast  = isFloor(col + 1, row);

        if (floorSouth) return Assets.wallNiv2South;
        if (floorWest)  return Assets.wallNiv2Right;
        if (floorEast)  return Assets.wallNiv2Left;
        if (floorNorth) return Assets.wallNiv2North;
        return Assets.wallNiv2South;
    }

    /*! \brief Deseneaza un tile la coordonatele de ecran date. */
    private void drawTile(Graphics g, int val, int x, int y, int row, int col) {
        if (val == -1) return; // vid - nu se deseneaza nimic
        // Nivel3: SmoothdungeonTileset (1092 tile-uri, IDs 0-1091, excluse 200-203)
        if (useNiv3 && val >= 0 && val < 1092 && (val < 200 || val > 203) && Assets.tiledTiles3 != null) {
            if (Assets.tiledTiles3[val] != null)
                g.drawImage(Assets.tiledTiles3[val], x, y, TILE_SIZE, TILE_SIZE, null);
            return;
        }
        // Tile-urile Tiled (0-79) se randeaza direct din tileset doar in Nivel2
        if (useNiv2 && val >= 0 && val <= 79 && val != 13 && Assets.tiledTiles != null) {
            if (Assets.tiledTiles[val] != null)
                g.drawImage(Assets.tiledTiles[val], x, y, TILE_SIZE, TILE_SIZE, null);
            return;
        }
        switch (val) {
            case 479:
                g.drawImage(useNiv2 ? Assets.floor2Niv2 : Assets.floor2, x, y, TILE_SIZE, TILE_SIZE, null); break;
            case 557:
                g.drawImage(useNiv2 ? Assets.floorNiv2 : Assets.floor, x, y, TILE_SIZE, TILE_SIZE, null);
                break;
            case 88:
                if (useNiv2) {
                    java.awt.image.BufferedImage wt = getWallNiv2(row, col);
                    g.drawImage(wt != null ? wt : Assets.wall, x, y, TILE_SIZE, TILE_SIZE, null);
                } else {
                    g.drawImage(Assets.wall, x, y, TILE_SIZE, TILE_SIZE, null);
                }
                break;
            case 89:
                g.drawImage(useNiv2 ? Assets.wall2Niv2 : Assets.wall2, x, y, TILE_SIZE, TILE_SIZE, null);
                break;
            case 59:
                g.drawImage(Assets.wall, x, y, TILE_SIZE, TILE_SIZE, null);
                g.drawImage(Assets.torch, x, y, TILE_SIZE, TILE_SIZE, null);
                break;
            case 65:
                if (openedDoors.contains(new Point(x, y)))
                    g.drawImage(Assets.floor2, x, y, TILE_SIZE, TILE_SIZE, null);
                else
                    g.drawImage(Assets.topDoor, x, y, TILE_SIZE, TILE_SIZE, null);
                break;
            case 62:
            case 60:
                if (openedDoors.contains(new Point(x, y)))
                    g.drawImage(Assets.floor2, x, y, TILE_SIZE, TILE_SIZE, null);
                else
                    g.drawImage(Assets.leftDoor, x - 4, y - 8, TILE_SIZE + 8, TILE_SIZE + 8, null);
                break;
            case 63:
            case 61:
                if (openedDoors.contains(new Point(x, y)))
                    g.drawImage(Assets.floor2, x, y, TILE_SIZE, TILE_SIZE, null);
                else
                    g.drawImage(Assets.rightDoor, x - 4, y - 8, TILE_SIZE + 8, TILE_SIZE + 8, null);
                break;
            case 68:
                Point p = new Point(x, y);
                Key key = (Key)items.get(p);
                if(key == null) {
                    items.put(p, new Key(true, 0));
                    key = (Key)items.get(p);
                }

                if(key.beenUsed()) {
                    g.drawImage(Assets.floor, x, y, TILE_SIZE, TILE_SIZE, null);
                } else {
                    g.drawImage(Assets.floor, x, y, TILE_SIZE, TILE_SIZE, null);
                    g.drawImage(Assets.key, x, y, TILE_SIZE, TILE_SIZE, null);
                }
                break;
            case 67:
                Point p2 = new Point(x, y);
                Potion potion = (Potion)items.get(p2);
                if(potion == null) {
                    items.put(p2, new Potion(4));
                    potion = (Potion) items.get(p2);
                }

                if(potion.beenUsed() && items.get(p2) instanceof Potion) {
                    g.drawImage(Assets.floor, x, y, TILE_SIZE, TILE_SIZE, null);
                } else {
                    g.drawImage(Assets.floor, x, y, TILE_SIZE, TILE_SIZE, null);
                    g.drawImage(Assets.potion, x, y, TILE_SIZE, TILE_SIZE, null);
                }
                break;
            // --- Tile-uri Nivel2/Nivel3 (ID-uri fara conflict cu tiledTiles) ---
            case 200: { // cheie pe podea
                java.awt.image.BufferedImage floorT = useNiv3
                    ? (Assets.tiledTiles3 != null ? Assets.tiledTiles3[517] : Assets.floor)
                    : (Assets.tiledTiles != null ? Assets.tiledTiles[17] : Assets.floor2);
                g.drawImage(floorT, x, y, TILE_SIZE, TILE_SIZE, null);
                Point pk = new Point(x, y);
                Key k200 = (Key) items.get(pk);
                if (k200 == null) { items.put(pk, new Key(true, 0)); k200 = (Key) items.get(pk); }
                if (!k200.beenUsed()) g.drawImage(Assets.key, x, y, TILE_SIZE, TILE_SIZE, null);
                break;
            }
            case 201: { // potiune pe podea
                java.awt.image.BufferedImage floorT = useNiv3
                    ? (Assets.tiledTiles3 != null ? Assets.tiledTiles3[517] : Assets.floor)
                    : (Assets.tiledTiles != null ? Assets.tiledTiles[17] : Assets.floor);
                g.drawImage(floorT, x, y, TILE_SIZE, TILE_SIZE, null);
                Point pp = new Point(x, y);
                Potion pot201 = (Potion) items.get(pp);
                if (pot201 == null) { items.put(pp, new Potion(4)); pot201 = (Potion) items.get(pp); }
                if (!pot201.beenUsed()) g.drawImage(Assets.potion, x, y, TILE_SIZE, TILE_SIZE, null);
                break;
            }
            case 202: { // usa stanga
                java.awt.image.BufferedImage floorT = useNiv3
                    ? (Assets.tiledTiles3 != null ? Assets.tiledTiles3[517] : Assets.floor)
                    : (Assets.tiledTiles != null ? Assets.tiledTiles[17] : Assets.floor2);
                if (openedDoors.contains(new Point(x, y)))
                    g.drawImage(floorT, x, y, TILE_SIZE, TILE_SIZE, null);
                else
                    g.drawImage(Assets.leftDoor, x - 4, y - 8, TILE_SIZE + 8, TILE_SIZE + 8, null);
                break;
            }
            case 203: { // usa dreapta (exit → VICTORY)
                java.awt.image.BufferedImage floorT = useNiv3
                    ? (Assets.tiledTiles3 != null ? Assets.tiledTiles3[517] : Assets.floor)
                    : (Assets.tiledTiles != null ? Assets.tiledTiles[17] : Assets.floor2);
                if (openedDoors.contains(new Point(x, y)))
                    g.drawImage(floorT, x, y, TILE_SIZE, TILE_SIZE, null);
                else
                    g.drawImage(Assets.rightDoor, x - 4, y - 8, TILE_SIZE + 8, TILE_SIZE + 8, null);
                break;
            }
            case 204: {
                Point p3 = new Point(x, y);
                Sword sword = (Sword)items.get(p3);
                if(sword == null) {
                    items.put(p3, new Sword(3));
                    sword = (Sword)items.get(p3);
                }

                if(!sword.isTaken()) {
                    g.drawImage(Assets.tiledTiles[17], x, y, TILE_SIZE, TILE_SIZE, null);
                    g.drawImage(Assets.sword, x, y, TILE_SIZE, TILE_SIZE, null);
                } else {
                    g.drawImage(Assets.tiledTiles[17], x, y, TILE_SIZE, TILE_SIZE, null);
                }
                break;
            }
            case 13: {
                Point p4 = new Point(x, y);
                Coin coin = (Coin)items.get(p4);
                if(coin == null)
                {
                    items.put(p4, new Coin());
                    coin = (Coin)items.get(p4);
                }

                if(!coin.isTaken())
                {
                    g.drawImage(Assets.tiledTiles[17], x, y, TILE_SIZE, TILE_SIZE, null);
                    g.drawImage(Assets.coin, x, y, TILE_SIZE, TILE_SIZE, null);
                } else {
                    g.drawImage(Assets.tiledTiles[17], x, y, TILE_SIZE, TILE_SIZE, null);
                }
                break;
            }
            default:
                // Tile-uri Tiled (0-79): randate din tileset_gray.png
                if (val >= 0 && val <= 79 && Assets.tiledTiles != null && Assets.tiledTiles[val] != null) {
                    g.drawImage(Assets.tiledTiles[val], x, y, TILE_SIZE, TILE_SIZE, null);
                } else {
                    g.setColor(COLOR_FLOOR1); g.fillRect(x, y, TILE_SIZE, TILE_SIZE);
                    g.setColor(COLOR_GRID);   g.drawRect(x, y, TILE_SIZE, TILE_SIZE);
                }
                break;
        }
    }

    /*! \brief Returneaza true daca tile-ul la (col, row) este solid. */
    public void setUseNiv2(boolean val) { this.useNiv2 = val; }
    public void setUseNiv3(boolean val) { this.useNiv3 = val; }

    public boolean isSolid(int col, int row) {
        if (col < 0 || row < 0 || col >= cols || row >= rows) return true;
        int v = mapData[row][col];
        if (v == -1) return true;
        if (v == 88 || v == 89) return true;
        if (useNiv3) {
            if (v == 202 || v == 203)
                return !openedDoors.contains(new Point(col * TILE_SIZE, row * TILE_SIZE));
            if (v == 517 || v == 200 || v == 201) return false;
            return true; // toate celelalte tile-uri niv3 sunt solide
        }
        if (useNiv2) {
            if (v == 202 || v == 203)
                return !openedDoors.contains(new Point(col * TILE_SIZE, row * TILE_SIZE));
            // pod/scari - walkable
            if (v == 39 || v == 58 || v == 59 || v == 60) return false;
            // restul tile-urilor Tiled (0-79) sunt solide, exceptand podeaua (17) si itemele (200,201)
            if (v >= 0 && v <= 79 && v != 17) return true;
            return false;
        }
        // Level 1
        if (v == 60 || v == 61 || v == 62 || v == 63 || v == 65 || v == 202 || v == 203)
            return !openedDoors.contains(new Point(col * TILE_SIZE, row * TILE_SIZE));
        return false;
    }

    public Point findDoorNear(float px, float py) {
        int tileCol = (int)(px / TILE_SIZE);
        int tileRow = (int)(py / TILE_SIZE);
        for (int dr = -1; dr <= 1; dr++) {
            for (int dc = -1; dc <= 1; dc++) {
                int col = tileCol + dc;
                int row = tileRow + dr;
                if (col < 0 || row < 0 || col >= cols || row >= rows) continue;
                int val = mapData[row][col];
                if ((val == 60 || val == 61 || val == 62 || val == 63 || val == 65 || val == 202 || val == 203) && !openedDoors.contains(new Point(col * TILE_SIZE, row * TILE_SIZE)))
                    return new Point(col * TILE_SIZE, row * TILE_SIZE);
            }
        }
        return null;
    }

    public boolean openDoorsNear(float px, float py) {
        int tileCol = (int)(px / TILE_SIZE);
        int tileRow = (int)(py / TILE_SIZE);
        for (int dr = -1; dr <= 1; dr++) {
            for (int dc = -1; dc <= 1; dc++) {
                int col = tileCol + dc;
                int row = tileRow + dr;
                if (col < 0 || row < 0 || col >= cols || row >= rows) continue;
                int val = mapData[row][col];
                if (val == 60 || val == 61 || val == 65)
                    openedDoors.add(new Point(col * TILE_SIZE, row * TILE_SIZE));

                if (val == 62 || val == 63 || val == 202 || val == 203) {
                    openedDoors.add(new Point(col * TILE_SIZE, row * TILE_SIZE));
                    return true;
                }
            }
        }

        return false;
    }

    public int getWidthPx()  { return cols * TILE_SIZE; }
    public int getHeightPx() { return rows * TILE_SIZE; }
    public int getRows()     { return rows; }
    public int getCols()     { return cols; }
}
