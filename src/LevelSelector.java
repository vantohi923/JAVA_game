package PaooGame;

public class Key extends Item {
    private boolean mainKey;
    private int keyId;

    public boolean isMainKey()
    {
        return mainKey;
    }

    public int getKeyId()
    {
        return keyId;
    }

    public Key(boolean mainKey, int keyId)
    {
        super();
        this.name = "key";
    }
}
