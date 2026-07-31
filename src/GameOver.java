package PaooGame;

import PaooGame.GameWindow.GameWindow;
import PaooGame.Graphics.Assets;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferStrategy;
import java.util.ArrayList;

/*! \class Game
    \brief Clasa principala a jocului. Implementeaza Game Loop la 60 FPS.
    Implementeaza Runnable pentru executia pe thread separat.
    Triple buffering pentru eliminarea flickering-ului.
*/
public class Game implements Runnable {

    private MainMenu    menu;
    private Settings    settings;
    private LevelLoader loader;
    private LevelSelector selector;
    private GameState   state, prevState;
    private GameWindow  wnd;
    private KeyManager  keyManager;
    private GameOver    gameOver;
    private Victory     victory;
    private Database    database;
    private Achievements achievements;
    private GameStats    stats;
    private LevelInfo    levelInfo;

    private boolean        runState;
    private Thread         gameThread;
    private BufferStrategy bs;
    private Graphics       g;

    private int            unlockedLevel = 1; // max unlocked level
    private int            prevUnlockedLevel = 1;

    public int getUnlockedLevel()
    {
        return unlockedLevel;
    }

    /*! \brief Constructor. \param title Titlu. \param width Latime. \param height Inaltime. */
    public Game(String title, int width, int height) {
        wnd      = new GameWindow(title, width, height);
        runState = false;
        prevState = GameState.MAIN_MENU;
    }

    /*! \brief Schimba starea jocului si incarca nivelul corespunzator.
        \param state Noua stare.
    */
    public void SetState(GameState state) {
        this.prevState = this.state;
        this.state = state;
        if (state == GameState.LVL1) loader.loadLevel("/maps/Nivel1.csv", "");
        if (state == GameState.LVL2) loader.loadLevel("/maps/Nivel2.csv", "");
        if (state == GameState.LVL3) loader.loadLevel("/maps/Nivel3.csv", "");
        if (state == GameState.VICTORY) unlockedLevel = Math.min(unlockedLevel + 1, 3);
    }

    public GameState GetState()
    {
        return this.state;
    }
    public boolean isAudioOn() { return settings.isAudioOn(); }
    /*! \brief Initializeaza toate componentele jocului. Apelata la pornirea thread-ului. */
    private void InitGame() {
        wnd.BuildGameWindow();
        Assets.Init();
        keyManager = new KeyManager();
        menu       = new MainMenu(wnd, this);
        loader     = new LevelLoader(wnd, this, keyManager);
        settings   = new Settings(wnd, this);
        selector   = new LevelSelector(wnd, this);
        state      = GameState.MAIN_MENU;
        gameOver   = new GameOver(wnd, this);
        victory    = new Victory(wnd, this);
        achievements = new Achievements(wnd, this);
        database   = new Database();

        stats      = database.getGameStats();
        stats.addObserver(achievements);
        stats.triggerRefresh();
        levelInfo = database.getLevelInfo();
        ArrayList<Integer> info = database.getGameInfo();

        int[] arr = info.subList(1,5).stream().mapToInt(Integer::intValue).toArray();
        ArrayList<Integer> l2 = new ArrayList<>();

        for(int i = 1;i < 6;i++)
            l2.add(info.get(i));

        keyManager.setMovementKeys(arr);
        settings.setSettings(l2);
        unlockedLevel = prevUnlockedLevel = info.get(0);

        wnd.GetCanvas().addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { handleMouseClick(e.getPoint()); }
        });

        wnd.GetCanvas().addMouseWheelListener(new MouseWheelListener() {
            @Override
            public void mouseWheelMoved(MouseWheelEvent e) {
                handleMouseWheelMove(e.getWheelRotation());
            }
        });

        wnd.GetCanvas().addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                if (state == GameState.SETTINGS) settings.handleKeyPress(e.getKeyCode());
                if (e.getKeyCode() == KeyEvent.VK_ESCAPE) handleEscKey();
                if (e.getKeyCode() == KeyEvent.VK_R) handleRestart();
                keyManager.keyPressed(e);
            }
            @Override public void keyReleased(KeyEvent e) { keyManager.keyReleased(e); }
        });

        wnd.GetCanvas().setFocusable(true);
        wnd.GetCanvas().requestFocus();
    }

    public void UpdateStats(int coins, int kills, int potions)
    {
        stats.addCoins(coins);
        stats.addKills(kills);
        stats.addPotionsUsed(potions);
    }

    public LevelInfo GetLevelInfo()
    {
        return levelInfo;
    }

    // Salvam informatii in tabelele Entities, GameStats si GameInfo
    public void SaveGame() {
        if (loader != null && state != GameState.MAIN_MENU) {
            loader.prepareLevelInfoForSave();
        }

        ArrayList<Integer> arr = settings.getSettings();
        arr.add(0, unlockedLevel);
        database.updateGameInfo(arr);
        database.saveGameStats(stats);
        database.saveLevelInfo(levelInfo, (unlockedLevel > prevUnlockedLevel));
    }

    private void handleEscKey() {
        if (state != GameState.MAIN_MENU) SetState(GameState.MAIN_MENU);
    }

    private void handleMouseWheelMove(int scroll) {
        {
            loader.handleWheel(scroll);
        }
    }

    private void handleRestart() {
        if(this.state == GameState.GAME_OVER)
            SetState(this.prevState);
    }

    private void handleMouseClick(Point p) {
        switch (state) {
            case MAIN_MENU: menu.handleInput(p);     break;
            case SETTINGS:  settings.handleInput(p); break;
            case LVL_SELECTOR: selector.handleInput(p); break;
            case ACHIEVEMENTS: achievements.handleInput(p); break;
            default: break;
        }
    }

    /*! \brief Actualizeaza starea jocului la fiecare frame. */
    private void Update() {
        switch (state) {
            case LVL1: case LVL2: case LVL3: loader.update(); break;
            default: break;
        }
    }

    /*! \brief Deseneaza cadrul curent cu triple buffering. */
    private void Draw() {
        bs = wnd.GetCanvas().getBufferStrategy();
        if (bs == null) { wnd.GetCanvas().createBufferStrategy(3); return; }
        g = bs.getDrawGraphics();
        g.clearRect(0, 0, wnd.GetWndWidth(), wnd.GetWndHeight());
        switch (state) {
            case MAIN_MENU: menu.draw(g);     break;
            case SETTINGS:  settings.draw(g); break;
            case LVL_SELECTOR: selector.draw(g); break;
            case LVL1: case LVL2: case LVL3: loader.draw(g); break;
            case GAME_OVER: gameOver.draw(g); break;
            case VICTORY: victory.draw(g); break;
            case ACHIEVEMENTS: achievements.draw(g); break;
            default: g.setColor(Color.BLACK); g.fillRect(0,0,wnd.GetWndWidth(),wnd.GetWndHeight()); break;
        }
        g.dispose();
        bs.show();
    }

    /*! \brief Bucla principala - ruleaza Update + Draw la 60 FPS. */
    @Override
    public void run() {
        InitGame();
        long   oldTime   = System.nanoTime();
        double timeFrame = 1_000_000_000.0 / 80;
        while (runState) {
            long now = System.nanoTime();
            if (now - oldTime > timeFrame) { Update(); Draw(); oldTime = now; }
        }

        this.SaveGame(); // cand runState == false
    }

    /*! \brief Porneste thread-ul jocului. */
    public synchronized void StartGame() {
        if (!runState) { runState = true; gameThread = new Thread(this); gameThread.start(); }
    }

    /*! \brief Opreste thread-ul jocului. */
    public synchronized void StopGame() {
        if (runState) { runState = false;
            try { gameThread.join(); } catch (InterruptedException e) { e.printStackTrace(); } }
    }
}
