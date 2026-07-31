package PaooGame;

import PaooGame.Graphics.Assets;

import java.awt.image.BufferedImage;

public class Coin extends Item {
    private boolean taken = false;

    public Coin()
    {
        super();
        this.name = "Coin";
    }

    public void take(Player p)
    {
        taken = true;
    }

    public boolean isTaken()
    {
        return taken;
    }

    @Override
    public BufferedImage getImage()
    {
        return Assets.coin;
    }
}
