package PaooGame;

import PaooGame.Graphics.Assets;

import java.awt.image.BufferedImage;

public class Bomb extends Item {
    private int damage;
    private int radius;

    public Bomb(int damage, int radius)
    {
        super();
        this.damage = damage;
        this.radius = radius;
    }

    @Override
    public void use(Player player)
    {
        if(!this.used)
        {
            double distance = Math.sqrt((player.getCenterX() - x) * (player.getCenterX() - x) + (player.getCenterY() - y) * (player.getCenterY() - y));
            if(distance < radius)
            {
                player.takeDamage(damage);
            }
        }
    }

    @Override
    public BufferedImage getImage()
    {
        return Assets.rockLeft;
    }
}
