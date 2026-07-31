package PaooGame;

import PaooGame.Graphics.Assets;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Iterator;

/*! \class Boss
    \brief Boss-ul nivelului 3 cu state machine complet.

    State-uri: APPEAR → IDLE → WALK/RUN → SHOUT/ATTACK_xx → HIT → DEATH
    Boss-ul este confinat la zona definita prin setBounds().
*/
public class Boss extends Enemy {

    public enum BossState {
        APPEAR, IDLE, WALK, RUN, SHOUT,
        ATTACK_01, ATTACK_02, ATTACK_03, ATTACK_03_FIRE,
        HIT, DEATH
    }

    private static final int IDX_APPEAR = 0;
    private static final int IDX_ATK1   = 1;
    private static final int IDX_ATK2   = 2;
    private static final int IDX_ATK3   = 3;
    private static final int IDX_FIRE   = 4;
    private static final int IDX_DEATH  = 5;
    private static final int IDX_HIT    = 6;
    private static final int IDX_IDLE   = 7;
    private static final int IDX_RUN    = 9;
    private static final int IDX_SHOUT  = 10;
    private static final int IDX_WALK   = 11;

    public static final int FRAME_W = 256;
    public static final int FRAME_H = 192;
    private static final int ANIM_SPEED = 4;

    private static final double DIST_NOTICE   = 480;
    private static final double DIST_RUN      = 200;
    private static final double DIST_RUN_EXIT = 280;
    private static final double DIST_ATK      = 80;
    private static final double DIST_FIRE     = 140;

    private static final int SHOUT_CD  = 420;
    private static final int ATTACK_CD = 90;

    private BossState state     = BossState.APPEAR;
    private int       animFrame = 0;
    private int       animTimer = 0;
    private boolean   facingLeft = false;

    private int     hp;
    private int     maxHp;
    private boolean dead = false;

    private int     shoutCd    = 0;
    private int     attackCd   = 0;
    private boolean fireShot   = false;
    private boolean damageDone = false;

    private final ArrayList<Fireball> fireballs = new ArrayList<>();
    private GameMap mapRef;


    public Boss(int hp, int damage) {
        super(1, damage);
        this.hp    = hp;
        this.maxHp = hp;
        // Hitbox proportional cu frame-ul de 256x192
        this.normalBounds = new Rectangle(64, 48, 128, 112);
    }

    @Override
    public void setMap(GameMap map) {
        super.setMap(map);
        this.mapRef = map;
    }

    public int       getHp()        { return hp; }
    public int       getMaxHp()     { return maxHp; }
    public boolean   isDead()       { return dead; }
    public BossState getBossState() { return state; }

    public void takeDamageFromPlayer(int dmg) {
        if (dead || state == BossState.DEATH || state == BossState.APPEAR) return;
        hp -= dmg;
        if (hp <= 0) {
            hp = 0;
            transition(BossState.DEATH);
        } else {
            transition(BossState.HIT);
        }
    }

    private void transition(BossState next) {
        if (state == next) return;
        state      = next;
        animFrame  = 0;
        animTimer  = 0;
        fireShot   = false;
        damageDone = false;
    }

    private BufferedImage[] anim(int idx) {
        if (Assets.bossFrames == null || idx >= Assets.bossFrames.length) return null;
        return Assets.bossFrames[idx];
    }

    private int maxF(int idx) {
        BufferedImage[] a = anim(idx);
        return (a != null) ? a.length : 1;
    }

    private int animIdx() {
        switch (state) {
            case APPEAR:         return IDX_APPEAR;
            case ATTACK_01:      return IDX_ATK1;
            case ATTACK_02:      return IDX_ATK2;
            case ATTACK_03:      return IDX_ATK3;
            case ATTACK_03_FIRE: return IDX_FIRE;
            case DEATH:          return IDX_DEATH;
            case HIT:            return IDX_HIT;
            case RUN:            return IDX_RUN;
            case SHOUT:          return IDX_SHOUT;
            case WALK:           return IDX_WALK;
            default:             return IDX_IDLE;
        }
    }

    private boolean advanceOnce() {
        animTimer++;
        if (animTimer >= ANIM_SPEED) {
            animTimer = 0;
            if (animFrame < maxF(animIdx()) - 1) { animFrame++; return false; }
            return true;
        }
        return false;
    }

    private void advanceLoop() {
        animTimer++;
        if (animTimer >= ANIM_SPEED) {
            animTimer = 0;
            animFrame = (animFrame + 1) % maxF(animIdx());
        }
    }

    private void moveToward(Player player, double mult) {
        double dx   = player.getCenterX() - this.x;
        double dy   = player.getCenterY() - this.y;
        double dist = Math.sqrt(dx * dx + dy * dy);
        if (dist < 1) return;
        float mx = (float)(dx / dist * this.speed * mult);
        float my = (float)(dy / dist * this.speed * mult);
        if (canMove(this.x + mx, this.y)) this.x += mx;
        if (canMove(this.x, this.y + my)) this.y += my;
    }

    @Override
    public void updateAI() {
        if (dead) return;

        Player player = getPlayer();
        if (player == null) return;

        double dx   = player.getCenterX() - this.x;
        double dy   = player.getCenterY() - this.y;
        double dist = Math.sqrt(dx * dx + dy * dy);

        if (dx < 0) facingLeft = true;
        else if (dx > 0) facingLeft = false;

        if (shoutCd  > 0) shoutCd--;
        if (attackCd > 0) attackCd--;

        switch (state) {

            case APPEAR:
                if (advanceOnce()) transition(BossState.IDLE);
                break;

            case IDLE:
                advanceLoop();
                if (dist < DIST_NOTICE) {
                    transition(BossState.SHOUT);
                    shoutCd = SHOUT_CD;
                }
                break;

            case SHOUT:
                if (advanceOnce())
                    transition(dist < DIST_RUN ? BossState.RUN : BossState.WALK);
                break;

            case WALK:
                advanceLoop();
                moveToward(player, 0.8);
                if (dist < DIST_RUN)    { transition(BossState.RUN);  break; }
                if (dist >= DIST_NOTICE){ transition(BossState.IDLE); break; }
                if (shoutCd <= 0) {
                    transition(BossState.SHOUT);
                    shoutCd = SHOUT_CD;
                }
                break;

            case RUN:
                advanceLoop();
                moveToward(player, 1.8);
                if (dist >= DIST_RUN_EXIT) {
                    transition(BossState.WALK);
                    break;
                }
                if (attackCd <= 0) {
                    if (dist < DIST_ATK) {
                        int r = (int)(Math.random() * 3);
                        transition(r == 0 ? BossState.ATTACK_01
                                 : r == 1 ? BossState.ATTACK_02
                                          : BossState.ATTACK_03);
                    } else if (dist < DIST_FIRE) {
                        transition(BossState.ATTACK_03_FIRE);
                    }
                }
                break;

            case ATTACK_01:
            case ATTACK_02:
            case ATTACK_03: {
                int mid = maxF(animIdx()) / 2;
                if (animFrame == mid && !damageDone && dist < DIST_ATK + 30) {
                    player.takeDamage(getDamage());
                    damageDone = true;
                }
                if (advanceOnce()) {
                    attackCd = ATTACK_CD;
                    transition(dist < DIST_RUN ? BossState.RUN : BossState.WALK);
                }
                break;
            }

            case ATTACK_03_FIRE: {
                int trigger = maxF(IDX_FIRE) / 3;
                if (animFrame >= trigger && !fireShot) {
                    fireballs.add(new Fireball(
                        this.x + FRAME_W / 2f, this.y + FRAME_H / 2f,
                        player.getCenterX(), player.getCenterY(),
                        getDamage()
                    ));
                    fireShot = true;
                }
                if (advanceOnce()) {
                    attackCd = ATTACK_CD;
                    transition(dist < DIST_RUN ? BossState.RUN : BossState.WALK);
                }
                break;
            }

            case HIT:
                if (advanceOnce())
                    transition(dist < DIST_RUN ? BossState.RUN : BossState.WALK);
                break;

            case DEATH:
                if (advanceOnce()) dead = true;
                break;
        }

        if (mapRef != null) {
            Iterator<Fireball> it = fireballs.iterator();
            while (it.hasNext()) {
                Fireball fb = it.next();
                fb.update(mapRef);
                if (fb.checkHit(player)) player.takeDamage(fb.getDamage());
                if (!fb.isActive()) it.remove();
            }
        }
    }

    @Override
    public void draw(Graphics g) {
        for (Fireball fb : fireballs) fb.draw(g);
        if (dead) return;

        BufferedImage[] frames = anim(animIdx());
        if (frames != null && animFrame < frames.length && frames[animFrame] != null) {
            BufferedImage frame = frames[animFrame];
            int drawW, drawH, drawX, drawY;
            if (state == BossState.ATTACK_03_FIRE) {
                // Frame-urile de foc (2048x1536->512x384) au boss-ul in sfertul stanga-jos.
                // Offset calculat: boss in fire la (234,312) vs boss normal la (122,129).
                // Deplasam originea cu (-112,-183) ca boss-ul sa ramana pe loc.
                drawW = FRAME_W * 2; drawH = FRAME_H * 2;
                drawX = (int)this.x - 112;
                drawY = (int)this.y - 183;
            } else {
                drawW = FRAME_W; drawH = FRAME_H;
                drawX = (int)this.x; drawY = (int)this.y;
            }
            if (facingLeft)
                g.drawImage(frame, drawX + drawW, drawY, -drawW, drawH, null);
            else
                g.drawImage(frame, drawX, drawY, drawW, drawH, null);
        }
    }

    public void drawHpBar(Graphics2D g2d, int screenW) {
        if (dead) return;
        int barW = 320, barH = 20;
        int barX = (screenW - barW) / 2;
        int barY = 32;

        g2d.setColor(new Color(40, 0, 0, 200));
        g2d.fillRoundRect(barX - 2, barY - 2, barW + 4, barH + 4, 8, 8);

        int filled = (int)((double)hp / maxHp * barW);
        Color barColor = hp > maxHp * 0.5 ? new Color(200, 30, 30)
                       : hp > maxHp * 0.2 ? new Color(220, 120, 0)
                       :                    new Color(255, 50, 50);
        g2d.setColor(barColor);
        g2d.fillRoundRect(barX, barY, filled, barH, 6, 6);

        g2d.setColor(new Color(255, 80, 80));
        g2d.drawRoundRect(barX, barY, barW, barH, 6, 6);

        g2d.setFont(new Font("Monospaced", Font.BOLD, 11));
        g2d.setColor(Color.WHITE);
        String txt = "BOSS  " + hp + " / " + maxHp;
        FontMetrics fm = g2d.getFontMetrics();
        g2d.drawString(txt, barX + (barW - fm.stringWidth(txt)) / 2, barY + barH - 3);
    }
}
