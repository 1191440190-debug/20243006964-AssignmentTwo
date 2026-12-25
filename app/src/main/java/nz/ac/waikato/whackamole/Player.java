package nz.ac.waikato.whackamole;

import android.graphics.drawable.Drawable;

/**
 * Stores the result of one completed game: the player's name, chosen avatar
 * colour image and final score.
 */
public class Player {

    private String playerName;
    private Drawable playerAvatar;
    private int playerScore;

    /**
     * @param name   the name entered by the player
     * @param avatar the chosen avatar image
     * @param score  the score reached when the game finished
     */
    public Player(String name, Drawable avatar, int score) {
        this.playerName = name;
        this.playerAvatar = avatar;
        this.playerScore = score;
    }

    /** @return the player's name */
    public String getPlayerName() {
        return playerName;
    }

    /** @return the avatar image chosen by the player */
    public Drawable getPlayerAvatar() {
        return playerAvatar;
    }

    /** @return the player's final score */
    public int getPlayerScore() {
        return playerScore;
    }
}