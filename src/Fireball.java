package PaooGame;

public class EnemyFactory {
    public EnemyFactory()
    {

    }

    public Enemy createEnemy(int level, int damage)
    {
        return new Enemy(level, damage);
    }

    public Enemy2 createEnemy2(int level, int damage)
    {
        return new Enemy2(level, damage);
    }

    public Boss createBoss(int hp, int damage)
    {
        return new Boss(hp, damage);
    }
}
