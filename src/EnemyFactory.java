package PaooGame;

import PaooGame.Graphics.Assets;
import PaooGame.Tiles.Tile;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.*;
import java.util.List;

public class Enemy extends Entity {

    private int level;
    private int damage;
    protected int life = 10;
    protected HealthBar healthBar = new HealthBar(this, 10);
    private Player player;
    private GameMap map;

    public Rectangle normalBounds;

    private static final int DEFAULT_WIDTH  = 64;
    private static final int DEFAULT_HEIGHT = 64;

    private static final int HB_OX = 8;
    private static final int HB_OY = 8;
    private static final int HB_W  = DEFAULT_WIDTH  - 16;
    private static final int HB_H  = DEFAULT_HEIGHT - 16;

    private int patrolTimer = 0;
    private double patrolDx = 0;
    private double patrolDy = 0;

    private int attackCooldown = 0;
    private final int attackDelay = 60;

    private int animFrame = 0;
    private int animTimer = 0;
    private static final int ANIM_SPEED = 8;
    private boolean chasing = false;
    private boolean prevChasing = false;

    private List<Point> currentPath = new ArrayList<>();
    private int pathIndex = 0;
    private int pathTimer = 0;
    private static final int PATH_RECALC = 30;

    public Enemy(int level, int damage) {
        super();
        this.level = level;
        this.damage = damage;

        this.normalBounds = new Rectangle(HB_OX, HB_OY, HB_W, HB_H);
    }

    public void setPlayer(Player p) {
        this.player = p;
    }

    public void setMap(GameMap map) {
        this.map = map;
    }

    public Player getPlayer() { return player; }
    public int    getDamage() { return damage; }
    public int    getLevel()  { return level; }

    protected boolean canMove(float newX, float newY) {
        int ts = GameMap.TILE_SIZE;

        int entityLeft   = (int)(newX + normalBounds.x);
        int entityRight  = (int)(newX + normalBounds.x + normalBounds.width);
        int entityTop    = (int)(newY + normalBounds.y);
        int entityBottom = (int)(newY + normalBounds.y + normalBounds.height);

        int leftCol   = entityLeft   / ts;
        int rightCol  = entityRight  / ts;
        int topRow    = entityTop    / ts;
        int bottomRow = entityBottom / ts;

        if (map.isSolid(leftCol,  topRow))    return false;
        if (map.isSolid(rightCol, topRow))    return false;
        if (map.isSolid(leftCol,  bottomRow)) return false;
        if (map.isSolid(rightCol, bottomRow)) return false;

        return true;
    }

    private List<Point> findPath(int startCol, int startRow, int targetCol, int targetRow) {
        int rows = map.getRows();
        int cols = map.getCols();

        boolean[][] visited = new boolean[rows][cols];
        Point[][] parent = new Point[rows][cols];

        Queue<Point> queue = new LinkedList<>();
        queue.add(new Point(startCol, startRow));
        visited[startRow][startCol] = true;

        int[][] dirs = {{1,0},{-1,0},{0,1},{0,-1}};

        while (!queue.isEmpty()) {
            Point p = queue.poll();

            if (p.x == targetCol && p.y == targetRow) break;

            for (int[] d : dirs) {
                int nx = p.x + d[0];
                int ny = p.y + d[1];

                if (nx < 0 || ny < 0 || nx >= cols || ny >= rows) continue;
                if (visited[ny][nx]) continue;
                if (map.isSolid(nx, ny)) continue;

                visited[ny][nx] = true;
                parent[ny][nx] = p;
                queue.add(new Point(nx, ny));
            }
        }

        List<Point> path = new ArrayList<>();
        if (!visited[targetRow][targetCol]) return path;

        Point step = new Point(targetCol, targetRow);
        while (step != null && !(step.x == startCol && step.y == startRow)) {
            path.add(step);
            step = parent[step.y][step.x];
        }

        Collections.reverse(path);
        return path;
    }

    private void followPath() {
        if (currentPath.isEmpty() || pathIndex >= currentPath.size()) return;

        Point target = currentPath.get(pathIndex);

        float targetX = target.x * GameMap.TILE_SIZE;
        float targetY = target.y * GameMap.TILE_SIZE;

        float dx = targetX - this.x;
        float dy = targetY - this.y;

        float distance = (float)Math.sqrt(dx*dx + dy*dy);

        if (distance < 2f) {
            pathIndex++;
            return;
        }

        float moveX = (float)((dx / distance) * this.speed);
        float moveY = (float)((dy / distance) * this.speed);

        if (canMove(this.x + moveX, this.y)) this.x += moveX;
        if (canMove(this.x, this.y + moveY)) this.y += moveY;
    }

    private void patrol() {
        if (life == 0) return;
        if (patrolTimer <= 0) {
            double angle = Math.random() * 2 * Math.PI;
            patrolDx = Math.cos(angle);
            patrolDy = Math.sin(angle);
            patrolTimer = 60 + (int)(Math.random() * 60);
        }

        float moveX = (float)(patrolDx * (this.speed * 0.7));
        float moveY = (float)(patrolDy * (this.speed * 0.7));

        if (canMove(this.x + moveX, this.y)) this.x += moveX;
        else patrolTimer = 0;

        if (canMove(this.x, this.y + moveY)) this.y += moveY;
        else patrolTimer = 0;

        patrolTimer--;
    }

    public void updateAI() {
        if (life == 0) return;
        double dx = player.getCenterX() - this.x;
        double dy = player.getCenterY() - this.y;
        double distance = Math.sqrt(dx * dx + dy * dy);

        int enemyCol = (int)this.x / GameMap.TILE_SIZE;
        int enemyRow = (int)this.y / GameMap.TILE_SIZE;

        int playerCol = player.getCenterX() / GameMap.TILE_SIZE;
        int playerRow = player.getCenterY() / GameMap.TILE_SIZE;

        if (distance < 200) {
            chasing = true;

            pathTimer--;
            if (pathTimer <= 0) {
                currentPath = findPath(enemyCol, enemyRow, playerCol, playerRow);
                pathIndex = 0;
                pathTimer = PATH_RECALC;
            }

            followPath();
        } else {
            chasing = false;
            patrol();
        }

        if (attackCooldown > 0) attackCooldown--;

        if (distance < 20 && attackCooldown <= 0) {
            player.takeDamage(damage);
            attackCooldown = attackDelay;
        }

        // animation
        if (chasing != prevChasing) {
            animFrame = 0;
            animTimer = 0;
            prevChasing = chasing;
        }

        animTimer++;
        if (animTimer >= ANIM_SPEED) {
            animTimer = 0;
            int maxFrames = chasing ? 8 : 4;
            animFrame = (animFrame + 1) % maxFrames;
        }
    }

    // ================= DRAW =================
    @Override
    public void draw(Graphics g) {
        if(life == 0) return;
        BufferedImage[] frames = chasing ? Assets.enemyAttack : Assets.enemyIdle;

        if (frames != null) {
            g.drawImage(frames[animFrame], (int)this.x, (int)this.y, DEFAULT_WIDTH, DEFAULT_HEIGHT, null);
        } else {
            g.setColor(new Color(213, 12, 12));
            g.fillRect((int)this.x, (int)this.y, Tile.TILE_WIDTH, Tile.TILE_HEIGHT);
        }

        // DEBUG HITBOX (optional)
        /*
        g.setColor(Color.GREEN);
        g.drawRect(
            (int)this.x + normalBounds.x,
            (int)this.y + normalBounds.y,
            normalBounds.width,
            normalBounds.height
        );
        */

        healthBar.draw(g);
    }

    public void takeDamage(int damage)
    {
        life -= damage;
        if(life <= 0)
            life = 0;
        healthBar.update();
    }

    public void setHP(int hp)
    {
        life = hp;
        healthBar.update();
    }

    public int getHP()
    {
        return life;
    }
}