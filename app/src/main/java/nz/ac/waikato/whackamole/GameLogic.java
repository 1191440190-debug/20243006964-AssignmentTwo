package nz.ac.waikato.whackamole;

import android.content.Context;
import android.content.Intent;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Random;

/**
 * Contains all of the Whack-a-Mole gameplay rules.
 * <p>
 * The class keeps a {@link Mole} for each of the nine holes. A {@link Handler}
 * makes a random mole appear for {@link #MOLE_DISPLAY_TIME} milliseconds at a
 * time, a {@link CountDownTimer} runs the 30 second game clock and a
 * {@link Random} chooses which hole the mole pops up in. Tapping a visible mole
 * scores one point; when the countdown finishes the player is taken to
 * {@link PlayerActivity} to submit their score.
 */
public class GameLogic {

    /** How long a mole stays up before it hides again (milliseconds). */
    private static final long MOLE_DISPLAY_TIME = 1000L;

    /** Total length of a game in milliseconds (30 seconds). */
    private static final long GAME_DURATION = 30000L;

    /** Milliseconds in one second, used for the timer text and rounding. */
    private static final long ONE_SECOND = 1000L;

    private int currentScore;
    private int timeRemaining;
    private int currentMoleIndex;
    private Handler moleHandler;
    private Runnable moleRunnable;
    private CountDownTimer gameTimer;
    private Random random;
    private ArrayList<Mole> moles;
    private TextView scoreTextView;
    private TextView timerTextView;
    private boolean isGameRunning;
    private Context context;

    /**
     * Creates the game logic and links the nine hole views to their listeners.
     *
     * @param context    the hosting activity (used to start PlayerActivity)
     * @param moleViews  the nine hole ImageViews, in grid order (hole 1 - 9)
     * @param scoreText  TextView that displays the current score
     * @param timerText  TextView that displays the remaining time
     */
    public GameLogic(Context context, ArrayList<ImageView> moleViews,
                     TextView scoreText, TextView timerText) {
        this.context = context;
        this.scoreTextView = scoreText;
        this.timerTextView = timerText;
        this.random = new Random();
        this.moleHandler = new Handler(Looper.getMainLooper());
        this.currentMoleIndex = -1;
        this.moles = new ArrayList<>();

        for (int i = 0; i < moleViews.size(); i++) {
            final Mole mole = new Mole(i, moleViews.get(i));
            mole.getImageView().setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    onMoleTapped(mole);
                }
            });
            moles.add(mole);
        }

        // Task that pops up a new mole, then reschedules itself for the next one.
        moleRunnable = new Runnable() {
            @Override
            public void run() {
                if (!isGameRunning) {
                    return;
                }
                // Remember which mole was showing, hide it, then show the next one
                // in a different hole so the mole never stays in the same place.
                int previousIndex = currentMoleIndex;
                hideMole();
                showMole(pickRandomMoleIndex(previousIndex));
                moleHandler.postDelayed(this, MOLE_DISPLAY_TIME);
            }
        };
    }

    /**
     * Starts a fresh game: resets the score and clock, starts the countdown
     * timer and starts the mole loop.
     */
    public void startGame() {
        if (isGameRunning) {
            return;
        }

        currentScore = 0;
        timeRemaining = (int) (GAME_DURATION / ONE_SECOND);
        currentMoleIndex = -1;
        isGameRunning = true;

        // Make sure every hole starts empty.
        for (Mole mole : moles) {
            mole.setVisible(false);
            mole.getImageView().setImageResource(R.drawable.img_without_mole);
        }

        updateScoreText();
        timerTextView.setText("Timer: " + timeRemaining);

        startTimer();
        startMoleLoop();
    }

    /**
     * Starts the 30 second countdown. The timer text is updated once per second
     * and the game ends when the countdown reaches zero.
     */
    public void startTimer() {
        gameTimer = new CountDownTimer(GAME_DURATION, ONE_SECOND) {
            @Override
            public void onTick(long millisUntilFinished) {
                // Round up so the first tick shows 30 and the last tick shows 1.
                timeRemaining = (int) ((millisUntilFinished + ONE_SECOND - 1) / ONE_SECOND);
                timerTextView.setText("Timer: " + timeRemaining);
            }

            @Override
            public void onFinish() {
                timeRemaining = 0;
                timerTextView.setText("Timer: 0");
                isGameRunning = false;
                stopMoleLoop();
                hideMole();
                startPlayerActivity();
            }
        };
        gameTimer.start();
    }

    /** Starts (or restarts) the repeating mole loop on the UI thread. */
    private void startMoleLoop() {
        moleHandler.removeCallbacks(moleRunnable);
        moleHandler.post(moleRunnable);
    }

    /** Stops the repeating mole loop. */
    private void stopMoleLoop() {
        moleHandler.removeCallbacks(moleRunnable);
    }

    /**
     * Stops the game and releases all pending work (countdown timer and mole loop).
     * Called by {@link GameActivity} when it is destroyed so that leaving the
     * game early cannot leave a timer running in the background.
     */
    public void stopGame() {
        isGameRunning = false;
        if (gameTimer != null) {
            gameTimer.cancel();
        }
        stopMoleLoop();
        hideMole();
    }

    /**
     * Shows a mole in the hole at the given index.
     *
     * @param index zero-based hole index (0 - 8)
     */
    private void showMole(int index) {
        if (index < 0 || index >= moles.size()) {
            return;
        }
        Mole mole = moles.get(index);
        mole.getImageView().setImageResource(R.drawable.img_with_mole);
        mole.setVisible(true);
        currentMoleIndex = index;
    }

    /** Hides the mole that is currently showing (if any). */
    private void hideMole() {
        if (currentMoleIndex < 0 || currentMoleIndex >= moles.size()) {
            return;
        }
        Mole mole = moles.get(currentMoleIndex);
        mole.getImageView().setImageResource(R.drawable.img_without_mole);
        mole.setVisible(false);
        currentMoleIndex = -1;
    }

    /** Refreshes the score TextView with the current score. */
    private void updateScoreText() {
        scoreTextView.setText("Score: " + currentScore);
    }

    /**
     * Handles a tap on a hole. Only a mole that is currently visible and only
     * while the game is running can score.
     *
     * @param mole the mole whose hole was tapped
     */
    private void onMoleTapped(Mole mole) {
        if (!isGameRunning || !mole.isVisible()) {
            return;
        }
        // Hide the mole immediately so a second tap on the same hole cannot score again.
        currentMoleIndex = mole.getIndex();
        currentScore++;
        updateScoreText();
        hideMole();
    }

    /**
     * Picks a random hole index, avoiding the hole used by the previous mole
     * when possible.
     *
     * @param excludedIndex the previous mole's index, or -1 if there was none
     * @return a zero-based hole index
     */
    private int pickRandomMoleIndex(int excludedIndex) {
        int count = moles.size();
        if (count <= 1) {
            return 0;
        }
        int index = random.nextInt(count - 1);
        if (excludedIndex >= 0 && index >= excludedIndex) {
            index++;
        }
        return index;
    }

    /** Opens PlayerActivity and passes the final score to it. */
    private void startPlayerActivity() {
        Intent intent = new Intent(context, PlayerActivity.class);
        intent.putExtra(PlayerActivity.EXTRA_FINAL_SCORE, currentScore);
        context.startActivity(intent);
    }
}