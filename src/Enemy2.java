package PaooGame;

import java.util.ArrayList;
import java.util.List;
import java.sql.*;

public class Database {
    private Connection conn = null;

    public Database()
    {
        try {
            Class.forName("org.sqlite.JDBC");
            conn = DriverManager.getConnection("jdbc:sqlite:database.db");
        } catch ( Exception e ) {
            System.err.println( e.getClass().getName() + ": " + e.getMessage() );
            System.exit(0);
        }
    }

    public ArrayList<Integer> getGameInfo()
    {
        ArrayList<Integer> list = new ArrayList<>();
        try {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery( "SELECT * FROM GameInfo;" );
            if(rs.next())
            {
                list.add(rs.getInt("unlockedLevel"));
                list.add(rs.getInt("keyUp"));
                list.add(rs.getInt("keyDown"));
                list.add(rs.getInt("keyLeft"));
                list.add(rs.getInt("keyRight"));
                list.add(rs.getInt("audioOn"));
            }
            rs.close();
            stmt.close();
        } catch(SQLException exception) {
            System.out.println(exception.getMessage());
        }
        return list;
    }

    public GameStats getGameStats()
    {
        GameStats stats = new GameStats();
        try {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM GameStats;");
            if(rs.next())
            {
                stats.addCoins(rs.getInt("coins"));
                stats.addKills(rs.getInt("kills"));
                stats.addPotionsUsed(rs.getInt("potions"));
            }
            rs.close();
            stmt.close();
        } catch(SQLException exception) {
            exception.printStackTrace();
            return stats;
        }
        return stats;
    }

    public LevelInfo getLevelInfo()
    {
        LevelInfo info = new LevelInfo();
        try {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM Entities");
            while (rs.next()) {
                String type = rs.getString("type");

                if (type.equals("player")) {
                    info.playerX = rs.getInt("x");
                    info.playerY = rs.getInt("y");
                    info.playerHP = rs.getInt("hp");
                    info.inventory = rs.getString("inventory");
                } else if (type.equals("enemy")) {
                    info.x.add(rs.getInt("x"));
                    info.y.add(rs.getInt("y"));

                    info.hp.add(rs.getInt("hp"));
                    info.damage.add(rs.getInt("damage"));
                    info.level.add(rs.getInt("level"));
                }
            }

            rs.close();
            stmt.close();
        } catch(SQLException ex) {
            System.out.println(ex.getMessage());
        }

        return info;
    }

    public void saveLevelInfo(LevelInfo info, boolean mustClear) {
        try {
            conn.setAutoCommit(false);
            Statement stmt = conn.createStatement();

            if (mustClear) {
                stmt.executeUpdate("DELETE FROM Entities");
            }

            PreparedStatement psPlayer = conn.prepareStatement(
                    "INSERT INTO Entities(type, x, y, hp, damage, level, inventory) " +
                            "VALUES (?, ?, ?, ?, ?, ?, ?)"
            );

            psPlayer.setString(1, "player");
            psPlayer.setInt(2, info.playerX);
            psPlayer.setInt(3, info.playerY);
            psPlayer.setInt(4, info.playerHP);
            psPlayer.setInt(5, 0); // player damage (if unused)
            psPlayer.setInt(6, 1); // player level (adjust if needed)
            psPlayer.setString(7, info.inventory);

            psPlayer.executeUpdate();
            psPlayer.close();

            PreparedStatement psEnemy = conn.prepareStatement(
                    "INSERT INTO Entities(type, x, y, hp, damage, level, inventory) " +
                            "VALUES (?, ?, ?, ?, ?, ?, ?)"
            );

            for (int i = 0; i < info.x.size(); i++) {
                psEnemy.setString(1, "enemy");
                psEnemy.setInt(2, info.x.get(i));
                psEnemy.setInt(3, info.y.get(i));

                psEnemy.setInt(4, info.hp.get(i));
                psEnemy.setInt(5, info.damage.get(i));
                psEnemy.setInt(6, info.level.get(i));
                psEnemy.setString(7, null);

                psEnemy.addBatch();
            }

            psEnemy.executeBatch();
            psEnemy.close();

            stmt.close();
            conn.commit();
            conn.setAutoCommit(true);

        } catch (SQLException ex) {
            try {
                conn.rollback();
                conn.setAutoCommit(true);
            } catch (SQLException e) {
                System.out.println(e.getMessage());
            }

            System.out.println(ex.getMessage());
        }
    }

    public void saveGameStats(GameStats stats)
    {
        String sql = "UPDATE GameStats SET " +
                "coins = ?, " +
                "kills = ?, " +
                "potions = ? " +
                "WHERE id = 1;";

        try (PreparedStatement stmt = conn.prepareStatement(sql))
        {
            stmt.setInt(1, stats.getCoins());
            stmt.setInt(2, stats.getKills());
            stmt.setInt(3, stats.getPotionsUsed());
            stmt.executeUpdate();
        } catch(SQLException exception) {
            System.out.println(exception.getMessage());
        }
    }

    public void updateGameInfo(ArrayList<Integer> ints)
    {
        String sql = "UPDATE GameInfo SET " +
                "unlockedLevel = ?, " +
                "keyUp = ?, " +
                "keyDown = ?, " +
                "keyLeft = ?, " +
                "keyRight = ?, " +
                "audioOn = ? " +
                "WHERE id = 1;";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, ints.get(0));
            pstmt.setInt(2, ints.get(1));
            pstmt.setInt(3, ints.get(2));
            pstmt.setInt(4, ints.get(3));
            pstmt.setInt(5, ints.get(4));
            pstmt.setInt(6, ints.get(5));

            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }
}
