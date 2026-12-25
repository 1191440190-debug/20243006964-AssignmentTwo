package nz.ac.waikato.whackamole;

import java.util.ArrayList;

/**
 * Singleton that stores the top five scores in descending order.
 * <p>
 * Only one {@code Leaderboard} exists for the whole application, so scores
 * survive while the user moves between activities.
 */
public class Leaderboard {

    /** The single leaderboard instance (Singleton pattern). */
    private static Leaderboard leaderboardInstance;

    /** Players currently on the leaderboard, highest score first. */
    private ArrayList<Player> leaderboard;

    /** Maximum number of players kept on the leaderboard. */
    private static final int MAX_LEADERBOARD_SIZE = 5;

    /** Private constructor: instances are only created through {@link #getInstance()}. */
    private Leaderboard() {
        leaderboard = new ArrayList<>();
    }

    /**
     * @return the single Leaderboard instance, creating it on first use
     */
    public static Leaderboard getInstance() {
        if (leaderboardInstance == null) {
            leaderboardInstance = new Leaderboard();
        }
        return leaderboardInstance;
    }

    /**
     * Inserts a new player into the leaderboard in score order (highest first)
     * and discards the lowest score if the board grows beyond five entries.
     *
     * @param newPlayer the player to add
     */
    public void updateLeaderboard(Player newPlayer) {
        if (newPlayer == null) {
            return;
        }

        // Find the first entry with a lower score; equal scores keep their arrival order.
        int position = 0;
        while (position < leaderboard.size()
                && leaderboard.get(position).getPlayerScore() >= newPlayer.getPlayerScore()) {
            position++;
        }
        leaderboard.add(position, newPlayer);

        // Keep only the top five scores.
        while (leaderboard.size() > MAX_LEADERBOARD_SIZE) {
            leaderboard.remove(leaderboard.size() - 1);
        }
    }

    /**
     * @return the players on the leaderboard ordered from highest to lowest score
     */
    public ArrayList<Player> getLeaderboard() {
        return leaderboard;
    }
}