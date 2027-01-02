package com.utsusynth.utsu.common;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.util.Optional;

/**
 * Form for one note's vibrato, replacing the on-screen drag handles. The vibrato is an array of
 * ten integers; the indices used here and their ranges are the ones the bulk editor uses.
 */
public final class VibratoDialog {
    private static final int[] INDEX = {0, 1, 2, 3, 4, 5, 6, 8};
    private static final int[] MIN = {1, 10, 5, 0, 0, 0, -100, -100};
    private static final int[] MAX = {100, 512, 200, 100, 100, 100, 100, 100};
    private static final String[] NAMES = {
        "Length, percent of the note",
        "Cycle length in milliseconds (shorter = faster vibrato)",
        "Amplitude in cents",
        "Fade in, percent of the vibrato",
        "Fade out, percent of the vibrato",
        "Phase shift, percent of a cycle",
        "Pitch shift in cents",
        "Frequency slope"};

    private VibratoDialog() {}

    public static Optional<int[]> show(Window owner, String description, int[] vibrato) {
        Stage dialog = new Stage();
        if (owner != null) {
            dialog.initOwner(owner);
        }
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("Edit Vibrato");

        Label intro = new Label("Vibrato of " + description + ".");
        intro.setWrapText(true);
        intro.setMaxWidth(420);
        intro.setFocusTraversable(true);
        VBox root = new VBox(8, intro);
        TextField[] fields = new TextField[INDEX.length];
        for (int i = 0; i < INDEX.length; i++) {
            Label label = new Label(NAMES[i] + " (" + MIN[i] + " to " + MAX[i] + "):");
            label.setWrapText(true);
            label.setMaxWidth(420);
            fields[i] = new TextField(Integer.toString(vibrato[INDEX[i]]));
            label.setLabelFor(fields[i]);
            root.getChildren().addAll(label, fields[i]);
        }
        Label errorLabel = new Label("");
        errorLabel.setWrapText(true);
        errorLabel.setMaxWidth(420);

        Optional<int[]>[] result = new Optional[] {Optional.empty()};
        Button okButton = new Button("OK");
        okButton.setDefaultButton(true);
        okButton.setOnAction(event -> {
            int[] updated = vibrato.clone();
            for (int i = 0; i < INDEX.length; i++) {
                int value;
                try {
                    value = Integer.parseInt(fields[i].getText().trim());
                } catch (NumberFormatException e) {
                    errorLabel.setText(NAMES[i] + " must be a whole number.");
                    errorLabel.setFocusTraversable(true);
                    errorLabel.requestFocus();
                    return;
                }
                if (value < MIN[i] || value > MAX[i]) {
                    errorLabel.setText(NAMES[i] + " must be between " + MIN[i] + " and "
                            + MAX[i] + ".");
                    errorLabel.setFocusTraversable(true);
                    errorLabel.requestFocus();
                    return;
                }
                updated[INDEX[i]] = value;
            }
            result[0] = Optional.of(updated);
            dialog.close();
        });
        Button cancelButton = new Button("Cancel");
        cancelButton.setCancelButton(true);
        cancelButton.setOnAction(event -> dialog.close());
        root.getChildren().addAll(errorLabel, new HBox(8, okButton, cancelButton));
        root.setPadding(new Insets(15));
        dialog.setScene(new Scene(root));
        dialog.setOnShown(event -> Platform.runLater(intro::requestFocus));
        dialog.showAndWait();
        return result[0];
    }
}
