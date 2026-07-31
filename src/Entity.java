package PaooGame;

import PaooGame.Graphics.Assets;
import PaooGame.Tiles.Tile;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Iterator;

public class Enemy2 extends Enemy {

    private static final int FRAME_W   = 57;
    private static final int FRAME_H   = 88;
    private static final int ANIM_SPEED = 8;

    // distanta de la care trage cu foc (in pixeli)
    private static final int FIRE_RANGE   = 220;
    // cooldown intre focuri (frame-uri)
    private static final int FIRE_COOLDOWN = 90;

    private int     animFrame2  = 0;
    private int     animTimer2  = 0;
    private boolean facingLeft  = false;
    private int     fireCooldown = 0;

    private ArrayList<Fireball> fireballs = new ArrayList<>();

    // referinta la mapa pentru coliziunea mingilor de foc
    private GameMap mapRef;

    public Enemy2(int level, int damage) {
        super(level, damage);
    }

    @Override
    public void setMap(GameMap map) {
        super.setMap(map);
        this.mapRef = map;
    }

    @Override
    public void updateAI() {
        float prevX = this.x;
        if(life == 0) return;
        // miscare mostenita (patrol + BFS chase) - dar fara damage la contact
        // suprascriem doar partea de atac
        super.updateAI();

        if      (this.x < prevX) facingLeft = true;
        else if (this.x > prevX) facingLeft = false;

        // --- atac cu foc de la distanta ---
        if (fireCooldown > 0) fireCooldown--;

        Player player = getPlayer();
        if (player != null) {
            double dx = player.getCenterX() - this.x;
            double dy = player.getCenterY() - this.y;
            double dist = Math.sqrt(dx * dx + dy * dy);

            if (dist < FIRE_RANGE && fireCooldown <= 0) {
                fireballs.add(new Fireball(
                        this.x + FRAME_W / 2f,
                        this.y + FRAME_H / 2f,
                        player.getCenterX(),
                        player.getCenterY(),
                        this.getDamage()
                ));
                fireCooldown = FIRE_COOLDOWN;
            }
        }

        // actualizare proiectile
        if (mapRef != null && player != null) {
            Iterator<Fireball> it = fireballs.iterator();
            while (it.hasNext()) {
                Fireball fb = it.next();
                fb.update(mapRef);
                if (fb.checkHit(player)) {
                    player.takeDamage(fb.getDamage());
                }
                if (!fb.isActive()) it.remove();
            }
        }

        // animatie proprie
        animTimer2++;
        if (animTimer2 >= ANIM_SPEED) {
            animTimer2 = 0;
            int maxFrames = (Assets.enemy2Walk != null) ? Assets.enemy2Walk.length : 1;
            animFrame2 = (animFrame2 + 1) % maxFrames;
        }
    }

    @Override
    public void draw(Graphics g) {
        // deseneaza proiectilele
        if(life == 0) return;
        for (Fireball fb : fireballs) fb.draw(g);

        // deseneaza sprite-ul
        if (Assets.enemy2Walk != null) {
            BufferedImage frame = Assets.enemy2Walk[animFrame2];
            if (facingLeft) {
                g.drawImage(frame, (int) this.x + FRAME_W, (int) this.y, -FRAME_W, FRAME_H, null);
            } else {
                g.drawImage(frame, (int) this.x, (int) this.y, FRAME_W, FRAME_H, null);
            }
        } else {
            g.setColor(new Color(50, 12, 200));
            g.fillRect((int) this.x, (int) this.y, Tile.TILE_WIDTH, Tile.TILE_HEIGHT);
        }

        healthBar.draw(g);
    }
}
