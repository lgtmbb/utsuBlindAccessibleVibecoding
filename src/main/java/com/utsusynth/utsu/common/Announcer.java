package com.utsusynth.utsu.common;

import javafx.scene.control.Label;
import javafx.scene.layout.Pane;

/**
 * Speaks a short message to a screen-reader user without a dialog: moves real keyboard focus onto
 * a hidden Label carrying the text (NVDA reads whatever receives focus). Two labels alternate, so
 * every announcement is a genuine focus change even when the same kind of message repeats. The
 * editor's key handling is global and works on logical state, so focus resting on a hidden label
 * does not disturb any shortcut.
 */
public final class Announcer {
    private final Label[] labels = new Label[2];
    private int next = 0;

    public Announcer(Pane host) {
        for (int i = 0; i < labels.length; i++) {
            Label label = new Label();
            // requestFocus() works without focusTraversable; staying out of the Tab order keeps
            // these hidden labels from ever being a Tab stop.
            label.setFocusTraversable(false);
            label.setManaged(false);
            label.setOpacity(0);
            label.setMouseTransparent(true);
            host.getChildren().add(label);
            labels[i] = label;
        }
    }

    public void announce(String text) {
        Label label = labels[next];
        next = 1 - next;
        label.setText(text);
        label.setAccessibleText(text);
        label.requestFocus();
    }
}
