package PaooGame;

import java.awt.*;

public class HealthBar {
    private int x, y;
    private int width = 32;
    private int height = 6;

    private int health;
    private int maxHealth;

    private Player player = null;
    private Enemy enemy = null;

    public HealthBar(Player player, int maxHealth) {
        this.player = player;
        this.maxHealth = maxHealth;
        this.health = maxHealth;
    }

    public HealthBar(Enemy enemy, int maxHealth) {
        this.enemy = enemy;
        this.maxHealth = maxHealth;
        this.health = maxHealth;
    }

    public void update() {
        if(player != null) {
            this.health = Math.max(0, Math.min(player.getLife(), maxHealth));
            x = player.getCenterX() - width / 2;
            y = player.getCenterY() - 30;
        } else {
            this.health = Math.max(0, Math.min(enemy.getHP(), maxHealth));
            x = enemy.x;
            y = enemy.y;
        }
    }

    public void draw(Graphics g) {
        // Calculate how much of the bar to fill
        int healthWidth = (int) ((health / (float) maxHealth) * width);

        // Draw red health bar
        g.setColor(new Color(213, 12, 12));
        g.fillRect(x, y, healthWidth, height);
        g.setColor(Color.BLACK);
        g.drawRect(x, y, width, height);
    }
}