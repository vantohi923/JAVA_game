package PaooGame;

import java.util.ArrayList;

public class InventoryFullException extends Exception{
    private ArrayList<Item> items;

    public InventoryFullException(String msg, ArrayList<Item> containedItems)
    {
        super(msg);
        items = containedItems;
    }

    public ArrayList<Item> getItems()
    {
        return items;
    }
}
