package nz.ac.waikato.whackamole;

import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

/**
 * End-of-game screen. Shows the score reached in the round, lets the player
 * enter a name and choose an avatar colour, and saves the result to the
 * {@link Leaderboard} when the Submit button is pressed.
 */
public class PlayerActivity extends AppCompatActivity {

    /** Intent extra used by GameActivity to pass the final score to this activity. */
    public static final String EXTRA_FINAL_SCORE = "nz.ac.waikato.whackamole.FINAL_SCORE";

    private TextView tv_playerscore;
    private EditText et_playername;
    private RadioGroup rg_avatar;
    private int finalScore;
    private Leaderboard leaderboardInstance;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_player);

        tv_playerscore = findViewById(R.id.tv_playerscore);
        et_playername = findViewById(R.id.et_playername);
        rg_avatar = findViewById(R.id.rg_avatar);
        leaderboardInstance = Leaderboard.getInstance();

        // The score is passed in by GameLogic when the countdown finishes.
        finalScore = getIntent().getIntExtra(EXTRA_FINAL_SCORE, 0);
        tv_playerscore.setText("Score: " + finalScore);
    }

    /**
     * Called when the Submit button is clicked. Validates the name and avatar
     * choice, adds the player to the leaderboard and opens LeaderboardActivity.
     *
     * @param view the button that was clicked
     */
    public void onclickSubmit(View view) {
        String playerName = et_playername.getText().toString().trim();
        if (playerName.isEmpty()) {
            et_playername.setError("Please enter your name");
            et_playername.requestFocus();
            return;
        }

        int selectedAvatarId = rg_avatar.getCheckedRadioButtonId();
        if (selectedAvatarId == -1) {
            Toast.makeText(this, "Please choose an avatar colour", Toast.LENGTH_SHORT).show();
            return;
        }

        Drawable avatar = ContextCompat.getDrawable(this, getAvatarForColour(selectedAvatarId));
        Player player = new Player(playerName, avatar, finalScore);
        leaderboardInstance.updateLeaderboard(player);

        startActivity(new Intent(this, LeaderboardActivity.class));
        finish();
    }

    /**
     * Maps the selected avatar RadioButton to the matching mole image.
     *
     * @param radioButtonId id of the checked RadioButton
     * @return drawable resource id of the avatar image
     */
    private int getAvatarForColour(int radioButtonId) {
        if (radioButtonId == R.id.rb_blue) {
            return R.drawable.img_blue_mole;
        } else if (radioButtonId == R.id.rb_orange) {
            return R.drawable.img_orange_mole;
        } else if (radioButtonId == R.id.rb_green) {
            return R.drawable.img_green_mole;
        } else if (radioButtonId == R.id.rb_purple) {
            return R.drawable.img_purple_mole;
        } else if (radioButtonId == R.id.rb_pink) {
            return R.drawable.img_pink_mole;
        } else {
            return R.drawable.img_grey_mole;
        }
    }
}