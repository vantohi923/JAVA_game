package PaooGame;

import PaooGame.Graphics.Assets;

import java.awt.image.BufferedImage;

public class Potion extends Item {
    private int healAmount;

    public Potion(int healAmount)
    {
        super();
        this.healAmount = healAmount;
        this.name = "potion";
    }

    @Override
    public void use(Player player)
    {
        super.use(player);
        player.takeDamage(-healAmount);
    }

    @Override
    public BufferedImage getImage() {
        return Assets.potion;
    }
}
