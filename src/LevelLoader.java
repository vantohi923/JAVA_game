package PaooGame;

public class ItemFactory {
    public ItemFactory()
    {

    }

    public Bomb createBomb(int damage, int radius)
    {
        return new Bomb(damage, radius);
    }

    public Potion createPotion(int heal)
    {
        return new Potion(heal);
    }

    public Key createKey(boolean isMainKey, int keyId)
    {
        return new Key(isMainKey, keyId);
    }

    public Sword createSword(int damage) { return new Sword(damage); }
}
