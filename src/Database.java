package PaooGame;

import PaooGame.Graphics.Assets;

import java.awt.image.BufferedImage;

public class Chest extends Item {

    public Chest() {
        name = "Cufaras";
    }

    @Override
    public void use(Player player) {
        super.use(player);
        System.out.println("Ai deschis cufarul!");
    }

    @Override
    public BufferedImage getImage() {
        return Assets.chest;
    }
}