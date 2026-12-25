package nz.ac.waikato.whackamole;

import android.widget.ImageView;

/**
 * Represents a single mole hole in the 3 x 3 game grid.
 * <p>
 * A {@code Mole} wraps the {@link ImageView} that displays the hole on screen and
 * keeps track of whether a mole is currently visible in that hole.
 */
public class Mole {

    private int index;
    private ImageView imageView;
    private boolean isVisible;

    /**
     * Creates a mole for the hole at the given grid position.
     *
     * @param index     zero-based position of the hole in the grid (0 - 8)
     * @param imageView the ImageView used to draw the hole
     */
    public Mole(int index, ImageView imageView) {
        this.index = index;
        this.imageView = imageView;
        this.isVisible = false;
    }

    /** @return the zero-based position of this hole in the grid */
    public int getIndex() {
        return index;
    }

    /** @return the ImageView that shows this hole */
    public ImageView getImageView() {
        return imageView;
    }

    /** @return true if a mole is currently showing in this hole */
    public boolean isVisible() {
        return isVisible;
    }

    /**
     * Marks whether a mole is currently showing in this hole.
     *
     * @param visible true when the mole is shown, false when it is hidden
     */
    public void setVisible(boolean visible) {
        this.isVisible = visible;
    }
}