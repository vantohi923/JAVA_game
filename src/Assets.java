package PaooGame;

import java.util.ArrayList;

public class GameStats {
    private ArrayList<Observer<Integer>> observers = new ArrayList<>();
    private int totalCoins = 0;
    private int totalPotionsUsed = 0;
    private int totalKills = 0;

    public void addObserver(Observer<Integer> obs)
    {
        observers.add(obs);
    }

    public void removeObserver(Observer<Integer> obs)
    {
        observers.remove(obs);
    }

    public void notifyObservers(Integer data)
    {
        for(Observer<Integer> o: observers)
        {
            o.update(data);
        }
    }

    public void addCoins(int coins)
    {
        totalCoins += coins;
        checkCoinAchievements();
    }

    public void addKills(int kills)
    {
        totalKills += kills;
        checkKillAchievements();
    }

    public void addPotionsUsed(int potions)
    {
        totalPotionsUsed += potions;
        checkPotionAchievements();
    }

    private void checkCoinAchievements() {
        if(totalCoins >= 25) notifyObservers(1);
        if(totalCoins >= 10) notifyObservers(0);
    }

    private void checkKillAchievements() {
        if(totalKills >= 5) notifyObservers(4); // Corectat: se verifica totalKills, nu parametrul local
        if(totalKills >= 1) notifyObservers(3);
    }

    private void checkPotionAchievements() {
        if(totalPotionsUsed >= 1) notifyObservers(2);
    }

    public void triggerRefresh() {
        checkCoinAchievements();
        checkKillAchievements();
        checkPotionAchievements();
    }

    public int getCoins() { return totalCoins; }
    public int getKills() { return totalKills; }
    public int getPotionsUsed() { return totalPotionsUsed; }
}
