package com.utsusynth.utsu.common;

import com.utsusynth.utsu.common.utils.PitchUtils;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.util.Optional;

/** Form for the focused note's pitch, start and length: exact values, no key chords needed. */
public final class NoteEditDialog {
    public static final class Result {
        public final String pitch;
        public final int startMs;
        public final int lengthMs;

        Result(String pitch, int startMs, int lengthMs) {
            this.pitch = pitch;
            this.startMs = startMs;
            this.lengthMs = lengthMs;
        }
    }

    private NoteEditDialog() {}

    public static Optional<Result> show(Window owner, String description, String pitch,
            int startMs, int lengthMs, int minLengthMs) {
        Stage dialog = new Stage();
        if (owner != null) {
            dialog.initOwner(owner);
        }
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("Edit Note");

        Label intro = new Label("Editing " + description + ".");
        intro.setWrapText(true);
        intro.setMaxWidth(380);
        intro.setFocusTraversable(true);

        Label noteLabel = new Label("Note:");
        ComboBox<String> noteCombo = new ComboBox<>();
        noteCombo.getItems().addAll(PitchUtils.PITCHES);
        noteCombo.setValue(pitch.substring(0, pitch.length() - 1));
        noteLabel.setLabelFor(noteCombo);

        Label octaveLabel = new Label("Octave:");
        ComboBox<Integer> octaveCombo = new ComboBox<>();
        for (int octave = 1; octave <= PitchUtils.NUM_OCTAVES; octave++) {
            octaveCombo.getItems().add(octave);
        }
        octaveCombo.setValue(Integer.parseInt(pitch.substring(pitch.length() - 1)));
        octaveLabel.setLabelFor(octaveCombo);

        Label startLabel = new Label("Start in milliseconds from the beginning of the song:");
        startLabel.setWrapText(true);
        startLabel.setMaxWidth(380);
        TextField startField = new TextField(Integer.toString(startMs));
        startLabel.setLabelFor(startField);

        Label lengthLabel = new Label("Length in milliseconds (at least " + minLengthMs + "):");
        lengthLabel.setWrapText(true);
        lengthLabel.setMaxWidth(380);
        TextField lengthField = new TextField(Integer.toString(lengthMs));
        lengthLabel.setLabelFor(lengthField);

        Label errorLabel = new Label("");
        errorLabel.setWrapText(true);
        errorLabel.setMaxWidth(380);

        Optional<Result>[] result = new Optional[] {Optional.empty()};
        Button okButton = new Button("OK");
        okButton.setDefaultButton(true);
        okButton.setOnAction(event -> {
            int newStart;
            int newLength;
            try {
                newStart = Integer.parseInt(startField.getText().trim());
                newLength = Integer.parseInt(lengthField.getText().trim());
            } catch (NumberFormatException e) {
                errorLabel.setText("Start and length must be whole numbers of milliseconds.");
                errorLabel.setFocusTraversable(true);
                errorLabel.requestFocus();
                return;
            }
            if (newStart < 0 || newLength < minLengthMs) {
                errorLabel.setText("Start cannot be negative and length must be at least "
                        + minLengthMs + " milliseconds.");
                errorLabel.setFocusTraversable(true);
                errorLabel.requestFocus();
                return;
            }
            result[0] = Optional.of(new Result(
                    noteCombo.getValue() + octaveCombo.getValue(), newStart, newLength));
            dialog.close();
        });
        Button cancelButton = new Button("Cancel");
        cancelButton.setCancelButton(true);
        cancelButton.setOnAction(event -> dialog.close());

        VBox root = new VBox(8, intro, noteLabel, noteCombo, octaveLabel, octaveCombo, startLabel,
                startField, lengthLabel, lengthField, errorLabel,
                new HBox(8, okButton, cancelButton));
        root.setPadding(new Insets(15));
        dialog.setScene(new Scene(root));
        dialog.setOnShown(event -> Platform.runLater(intro::requestFocus));
        dialog.showAndWait();
        return result[0];
    }
}
