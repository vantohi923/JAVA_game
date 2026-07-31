package PaooGame;

import java.awt.*;

public class Fireball {

    public float x, y;
    private float dx, dy;
    private int damage;
    private boolean active = true;
    private int lifetime = 200;

    private static final int RADIUS = 7;
    private static final float SPEED = 4f;

    private int glowTick = 0;

    public Fireball(float startX, float startY, float targetX, float targetY, int damage) {
        this.x = startX;
        this.y = startY;
        this.damage = damage;

        float dist = (float) Math.sqrt((targetX - startX) * (targetX - startX)
                                     + (targetY - startY) * (targetY - startY));
        if (dist == 0) dist = 1;
        this.dx = (targetX - startX) / dist * SPEED;
        this.dy = (targetY - startY) / dist * SPEED;
    }

    public void update(GameMap map) {
        if (!active) return;
        x += dx;
        y += dy;
        glowTick++;
        lifetime--;
        if (lifetime <= 0) { active = false; return; }

        int ts = GameMap.TILE_SIZE;
        if (map.isSolid((int) x / ts, (int) y / ts)) active = false;
    }

    public boolean checkHit(Player player) {
        if (!active) return false;
        float px = player.getCenterX();
        float py = player.getCenterY();
        double dist = Math.sqrt((px - x) * (px - x) + (py - y) * (py - y));
        if (dist < 18) { active = false; return true; }
        return false;
    }

    public boolean isActive() { return active; }
    public int getDamage()    { return damage; }

    public void draw(Graphics g) {
        if (!active) return;
        // puls de glow
        int pulse = (int)(Math.sin(glowTick * 0.4) * 3);

        g.setColor(new Color(255, 80, 0, 60));
        g.fillOval((int) x - RADIUS * 2 - pulse, (int) y - RADIUS * 2 - pulse,
                   (RADIUS * 4) + pulse * 2, (RADIUS * 4) + pulse * 2);

        g.setColor(new Color(255, 140, 0));
        g.fillOval((int) x - RADIUS, (int) y - RADIUS, RADIUS * 2, RADIUS * 2);

        g.setColor(new Color(255, 240, 120));
        g.fillOval((int) x - RADIUS / 2, (int) y - RADIUS / 2, RADIUS, RADIUS);
    }
}
