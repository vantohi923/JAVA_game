package PaooGame;

import PaooGame.GameWindow.GameWindow;

import java.awt.*;
import java.util.ArrayList;

public class Inventory {
    private final int slotCount = 5;
    private int activeSlot = 0;

    private int barHeight = 60;
    private final float barWidthRatio = 0.6f; // 60% din lungime
    private int bottomMargin = 5;    // 10 px fata de marginea de jos

    private int padding = 15;
    private int slotSize = 40;

    private ArrayList<Item> items = new ArrayList<>();

    public void addItem(Item i) throws InventoryFullException
    {
        if(items.size() == 5)
        {
            // nothing (throw)
            throw new InventoryFullException("", null);
        }

        items.add(i);
    }

    public void reset() {
        items.clear();
    }

    public boolean hasKey() {
        for (Item i : items)
            if (i instanceof Key) return true;
        return false;
    }

    public boolean hasSword() {
        for (Item i : items)
            if (i instanceof Sword) return true;
        return false;
    }

    public void removeItem(Item i) {
        items.remove(i);
    }

    public void removeItem(int id) {
        items.remove(id);
    }

    // item.use() + removeCurrent() -> full item use
    public void removeCurrent() {
        items.remove(this.activeSlot);
    }

    public void removeKey(int keyId)
    {
        for(int i = 0;i < items.size();i++)
        {
            Item it = items.get(i);
            if(it instanceof Key && ((Key)it).getKeyId() == keyId)
            {
                items.remove(i);
                break;
            }
        }
    }

    public void draw(Graphics g, GameWindow window) {
        Graphics2D g2d = (Graphics2D) g;

        int wndWidth = window.GetWndWidth();
        int wndHeight = window.GetWndHeight();

        int barWidth = (int)(wndWidth * barWidthRatio);
        int barX = (wndWidth - barWidth) / 2;
        int barY = wndHeight - barHeight - bottomMargin;

        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.8f));
        g2d.setColor(Color.DARK_GRAY);
        g2d.fillRect(barX, barY, barWidth, barHeight);

        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));

        int totalSlotsWidth = slotCount * slotSize + (slotCount - 1) * padding;
        int startX = barX + (barWidth - totalSlotsWidth) / 2;
        int slotY = barY + (barHeight - slotSize) / 2;

        for (int i = 0; i < slotCount; i++) {
            int x = startX + i * (slotSize + padding);

            g2d.setColor(new Color(50, 50, 50));
            g2d.fillRect(x, slotY, slotSize, slotSize);

            g2d.setColor(Color.WHITE);

            if(activeSlot == i) {
                g2d.setStroke(new BasicStroke(3));
            }
            g2d.drawRect(x, slotY, slotSize, slotSize);
            if(activeSlot == i) {
                g2d.setStroke(new BasicStroke(1));
            }

            if(i < items.size())
            {
                g2d.drawImage(items.get(i).getImage(), x + 1, slotY + 1, slotSize - 1, slotSize - 1, null);
            }
        }
    }

    public void handleScroll(int i)
    {
        int rotation = -i;

        activeSlot = (activeSlot + rotation) % slotCount;
        if (activeSlot < 0) {
            activeSlot += slotCount;
        }
    }
}