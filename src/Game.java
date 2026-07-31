package PaooGame;

public class FogOfWar {

    private final boolean[][] explored;

    private final int width;
    private final int height;

    private int playerTileX;
    private int playerTileY;

    private static final int RADIUS = 5;

    public FogOfWar(int width, int height, int playerX, int playerY) {
        this.width = width;
        this.height = height;

        this.explored = new boolean[width][height];

        setPlayerPosition(playerX, playerY);
    }

    // 🚀 FAST: mark explored + store player tile only
    public void setPlayerPosition(int pixelX, int pixelY) {
        this.playerTileX = pixelX / GameMap.TILE_SIZE;
        this.playerTileY = pixelY / GameMap.TILE_SIZE;

        markExplored();
    }

    // 🌍 only expands explored area (no full recompute)
    private void markExplored() {
        for (int x = playerTileX - RADIUS; x <= playerTileX + RADIUS; x++) {
            for (int y = playerTileY - RADIUS; y <= playerTileY + RADIUS; y++) {

                if (x < 0 || y < 0 || x >= width || y >= height) continue;

                int dx = x - playerTileX;
                int dy = y - playerTileY;

                if (dx * dx + dy * dy <= RADIUS * RADIUS) {
                    explored[x][y] = true;
                }
            }
        }
    }

    public boolean isVisible(int x, int y) {
        int dx = x - playerTileX;
        int dy = y - playerTileY;

        return dx * dx + dy * dy <= RADIUS * RADIUS;
    }

    public boolean isExplored(int x, int y) {
        if (x < 0 || y < 0 || x >= width || y >= height) return false;
        return explored[x][y];
    }
}