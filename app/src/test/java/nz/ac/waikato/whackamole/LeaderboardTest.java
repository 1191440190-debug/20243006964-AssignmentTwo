package nz.ac.waikato.whackamole;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;

/**
 * Unit tests for the {@link Leaderboard} singleton: ordering, the five-entry
 * limit and the Singleton behaviour itself.
 */
public class LeaderboardTest {

    private Leaderboard leaderboard;

    @Before
    @SuppressWarnings("unchecked")
    public void setUp() throws Exception {
        leaderboard = Leaderboard.getInstance();
        // The singleton survives between tests, so clear the stored list first.
        Field listField = Leaderboard.class.getDeclaredField("leaderboard");
        listField.setAccessible(true);
        ((ArrayList<Player>) listField.get(leaderboard)).clear();
    }

    private Player player(String name, int score) {
        // The avatar is not used by the leaderboard logic, so null is fine here.
        return new Player(name, null, score);
    }

    @Test
    public void getInstanceAlwaysReturnsTheSameObject() {
        assertSame(Leaderboard.getInstance(), Leaderboard.getInstance());
    }

    @Test
    public void scoresAreKeptInDescendingOrder() {
        leaderboard.updateLeaderboard(player("A", 3));
        leaderboard.updateLeaderboard(player("B", 7));
        leaderboard.updateLeaderboard(player("C", 5));

        ArrayList<Player> list = leaderboard.getLeaderboard();
        assertEquals(3, list.size());
        assertEquals("B", list.get(0).getPlayerName());
        assertEquals("C", list.get(1).getPlayerName());
        assertEquals("A", list.get(2).getPlayerName());
    }

    @Test
    public void equalScoresKeepArrivalOrder() {
        leaderboard.updateLeaderboard(player("First", 10));
        leaderboard.updateLeaderboard(player("Second", 10));

        ArrayList<Player> list = leaderboard.getLeaderboard();
        assertEquals("First", list.get(0).getPlayerName());
        assertEquals("Second", list.get(1).getPlayerName());
    }

    @Test
    public void leaderboardKeepsOnlyTheTopFiveScores() {
        for (int i = 1; i <= 7; i++) {
            leaderboard.updateLeaderboard(player("P" + i, i));
        }

        ArrayList<Player> list = leaderboard.getLeaderboard();
        assertEquals(5, list.size());
        assertEquals(7, list.get(0).getPlayerScore());
        assertEquals(6, list.get(1).getPlayerScore());
        assertEquals(3, list.get(4).getPlayerScore());
    }

    @Test
    public void lowScoreIsDiscardedWhenTheBoardIsFull() {
        for (int i = 1; i <= 5; i++) {
            leaderboard.updateLeaderboard(player("P" + i, i * 2));
        }
        leaderboard.updateLeaderboard(player("Low", 1));

        ArrayList<Player> list = leaderboard.getLeaderboard();
        assertEquals(5, list.size());
        for (Player p : list) {
            assertNotEquals("Low", p.getPlayerName());
        }
        assertTrue(list.get(0).getPlayerScore() >= list.get(4).getPlayerScore());
    }

    @Test
    public void nullPlayerIsIgnored() {
        leaderboard.updateLeaderboard(null);
        assertTrue(leaderboard.getLeaderboard().isEmpty());
    }
}