package PaooGame;

import PaooGame.Graphics.Assets;

import java.awt.image.BufferedImage;

public class Item {
    protected String name;
    protected boolean used;
    protected int x, y;

    public void use(Player player)
    {
        if(used) {
            System.out.println("Item already used!");
            return;
        }
        used = true;
    }

    public Item()
    {
        name = "<unknown item>";
        used = false;
    }

    public void setPosition(int x, int y)
    {
        this.x = x;
        this.y = y;
    }

    public boolean beenUsed()
    {
        return used;
    }

    public BufferedImage getImage()
    {
        return Assets.key;
    }
}
