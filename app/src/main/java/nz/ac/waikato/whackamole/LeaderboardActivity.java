package nz.ac.waikato.whackamole;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

/**
 * Shows the top five scores from the {@link Leaderboard} singleton: one row per
 * score with the player's avatar, name and score. Empty rows are shown blank
 * when fewer than five games have been played.
 */
public class LeaderboardActivity extends AppCompatActivity {

    /** Resource ids of the five leaderboard rows (avatar, name, score). */
    private static final int[] AVATAR_IDS = {
            R.id.iv_leaderboard_avatar1,
            R.id.iv_leaderboard_avatar2,
            R.id.iv_leaderboard_avatar3,
            R.id.iv_leaderboard_avatar4,
            R.id.iv_leaderboard_avatar5
    };

    private static final int[] NAME_IDS = {
            R.id.tv_leaderboard_name1,
            R.id.tv_leaderboard_name2,
            R.id.tv_leaderboard_name3,
            R.id.tv_leaderboard_name4,
            R.id.tv_leaderboard_name5
    };

    private static final int[] SCORE_IDS = {
            R.id.tv_leaderboard_score1,
            R.id.tv_leaderboard_score2,
            R.id.tv_leaderboard_score3,
            R.id.tv_leaderboard_score4,
            R.id.tv_leaderboard_score5
    };

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_leaderboard);

        ArrayList<Player> players = Leaderboard.getInstance().getLeaderboard();

        for (int i = 0; i < AVATAR_IDS.length; i++) {
            ImageView avatarView = findViewById(AVATAR_IDS[i]);
            TextView nameView = findViewById(NAME_IDS[i]);
            TextView scoreView = findViewById(SCORE_IDS[i]);

            if (i < players.size()) {
                Player player = players.get(i);
                avatarView.setImageDrawable(player.getPlayerAvatar());
                nameView.setText(player.getPlayerName() + " scored:");
                scoreView.setText(String.valueOf(player.getPlayerScore()));
            } else {
                // No score recorded for this row yet - leave it empty.
                avatarView.setImageDrawable(null);
                nameView.setText("");
                scoreView.setText("");
            }
        }
    }
}