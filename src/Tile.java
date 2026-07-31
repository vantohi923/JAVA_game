package PaooGame;

import PaooGame.Graphics.Assets;

import java.awt.image.BufferedImage;

public class Sword extends Item {
    private int damage;
    private int cooldown;
    private boolean taken = false;

    public Sword(int damage)
    {
        super();
        this.name = "Sabie";
        this.damage = damage;
    }

    public void useOn(Enemy enemy)
    {
        if(enemy instanceof Boss) {
            ((Boss)enemy).takeDamageFromPlayer(this.damage);
        } else {
            enemy.takeDamage(this.damage);
        }
    }

    public void take()
    {
        taken = true;
    }

    public boolean isTaken()
    {
        return taken;
    }

    @Override
    public BufferedImage getImage() {
        return Assets.sword;
    }
}
