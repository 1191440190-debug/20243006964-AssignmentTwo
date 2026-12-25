package nz.ac.waikato.whackamole;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Entry screen of the app. Shows the Whack-a-Mole banner and two buttons:
 * "Play Game" opens {@link GameActivity} and "Leaderboard" opens
 * {@link LeaderboardActivity}.
 */
public class MainActivity extends AppCompatActivity {

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
    }

    /**
     * Called when the "Play Game" button is clicked.
     * (android:onClick handlers must be public methods that take a single View parameter.)
     *
     * @param view the button that was clicked
     */
    public void onClickPlay(View view) {
        startActivity(new Intent(this, GameActivity.class));
    }

    /**
     * Called when the "Leaderboard" button is clicked.
     *
     * @param view the button that was clicked
     */
    public void onClickLeaderboard(View view) {
        startActivity(new Intent(this, LeaderboardActivity.class));
    }
}