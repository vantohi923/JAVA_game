package PaooGame;

import java.util.ArrayList;

public class LevelInfo {
    ArrayList<Integer> x, y; // positions of player + enemies
    ArrayList<Integer> hp, damage, level; // enemy stats (+ player hp)

    int playerX, playerY, playerHP;
    String inventory; // serialized inventory

    public LevelInfo()
    {
        x = new ArrayList<>();
        y = new ArrayList<>();
        hp = new ArrayList<>();
        damage = new ArrayList<>();
        level = new ArrayList<>();
        playerHP = playerX = playerY = 0;
        inventory = "";
    }
}
