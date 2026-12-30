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

/** Numeric form for the five lyric config values otherwise set by dragging bars on a graph. */
public final class LyricConfigDialog {
    private LyricConfigDialog() {}

    private static String fmt(double value) {
        return value == Math.rint(value) ? Long.toString((long) value) : Double.toString(value);
    }

    /** values = {offset, consonant, cutoff, preutterance, overlap}, all in milliseconds. */
    public static Optional<double[]> show(Window owner, String lyricName, double[] values) {
        Stage dialog = new Stage();
        if (owner != null) {
            dialog.initOwner(owner);
        }
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("Edit Lyric Config");

        Label intro = new Label("Lyric config values of \"" + lyricName + "\", in milliseconds.");
        intro.setWrapText(true);
        intro.setMaxWidth(420);
        intro.setFocusTraversable(true);

        String[] names = {
            "Offset: where the used part of the sample begins",
            "Consonant: length of the fixed (unstretched) consonant part",
            "Cutoff: part removed from the end (a negative value is measured from the sample's end)",
            "Preutterance: how long before the note start the sound begins",
            "Overlap: crossfade with the previous note"};
        TextField[] fields = new TextField[5];
        VBox root = new VBox(8, intro);
        for (int i = 0; i < 5; i++) {
            Label label = new Label(names[i] + ":");
            label.setWrapText(true);
            label.setMaxWidth(420);
            fields[i] = new TextField(fmt(values[i]));
            label.setLabelFor(fields[i]);
            root.getChildren().addAll(label, fields[i]);
        }
        Label errorLabel = new Label("");
        errorLabel.setWrapText(true);
        errorLabel.setMaxWidth(420);

        Optional<double[]>[] result = new Optional[] {Optional.empty()};
        Button okButton = new Button("OK");
        okButton.setDefaultButton(true);
        okButton.setOnAction(event -> {
            double[] parsed = new double[5];
            try {
                for (int i = 0; i < 5; i++) {
                    parsed[i] = Double.parseDouble(fields[i].getText().trim());
                }
            } catch (NumberFormatException e) {
                errorLabel.setText("Every value must be a number of milliseconds.");
                errorLabel.setFocusTraversable(true);
                errorLabel.requestFocus();
                return;
            }
            result[0] = Optional.of(parsed);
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
