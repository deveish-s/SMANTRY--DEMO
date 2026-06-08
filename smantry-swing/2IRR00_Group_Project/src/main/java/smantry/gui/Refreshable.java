package smantry.gui;

/**
 * Implemented by every content panel so MainFrame can trigger a data
 * reload whenever the panel becomes visible.
 */
public interface Refreshable {

    /** Reloads all data from the service layer and repaints the panel. */
    void refresh();
}
