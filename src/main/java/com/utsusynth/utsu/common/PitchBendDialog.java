package com.utsusynth.utsu.common;

import com.google.common.collect.ImmutableList;
import com.utsusynth.utsu.common.data.PitchbendData;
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

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Keyboard/screen-reader editor for one note's pitch bend (portamento). The bend starts at an
 * offset relative to the note, then runs through N segments; every segment has a length, a curve
 * type, and (except the last, which always ends at the note's own pitch) a pitch offset at its end.
 * Pitch offsets are shown in cents; the data model stores tenths of a semitone (10 cents).
 */
public final class PitchBendDialog {
    private static final String[] CURVE_CODES = {"", "s", "r", "j"};
    private static final String[] CURVE_NAMES = {"S curve (default)", "Straight", "R curve", "J curve"};

    private PitchBendDialog() {}

    private static String fmt(double value) {
        return value == Math.rint(value) ? Long.toString((long) value) : Double.toString(value);
    }

    public static Optional<PitchbendData> show(
            Window owner, String noteDescription, PitchbendData data) {
        double startValue = data.getPBS().isEmpty() ? 0.0 : data.getPBS().get(0);
        List<Double> widths = new ArrayList<>(data.getPBW());
        List<Double> shifts = new ArrayList<>(data.getPBY());
        List<String> curves = new ArrayList<>(data.getPBM());
        if (widths.isEmpty()) {
            widths.add(50.0);
        }
        while (curves.size() < widths.size()) {
            curves.add("");
        }
        while (curves.size() > widths.size()) {
            curves.remove(curves.size() - 1);
        }
        while (shifts.size() < widths.size() - 1) {
            shifts.add(0.0);
        }
        while (shifts.size() > widths.size() - 1) {
            shifts.remove(shifts.size() - 1);
        }

        Stage dialog = new Stage();
        if (owner != null) {
            dialog.initOwner(owner);
        }
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("Edit Pitch Bend");

        Label intro = new Label("Pitch bend of " + noteDescription + ". The bend starts at an "
                + "offset from the note start and runs through segments. Choose a segment, then "
                + "edit its length, its curve type and the pitch it reaches at its end.");
        intro.setWrapText(true);
        intro.setMaxWidth(420);
        intro.setFocusTraversable(true);

        Label startLabel = new Label(
                "Start offset in milliseconds from the note start (negative = before the note):");
        startLabel.setWrapText(true);
        startLabel.setMaxWidth(420);
        TextField startField = new TextField(fmt(startValue));
        startLabel.setLabelFor(startField);

        Label segLabel = new Label("Segment:");
        ComboBox<String> segCombo = new ComboBox<>();
        segLabel.setLabelFor(segCombo);

        Label widthLabel = new Label("Segment length in milliseconds:");
        TextField widthField = new TextField();
        widthLabel.setLabelFor(widthField);

        Label shiftLabel = new Label("Pitch offset in cents at the end of this segment (positive = "
                + "higher). The last segment always ends at the note's own pitch:");
        shiftLabel.setWrapText(true);
        shiftLabel.setMaxWidth(420);
        TextField shiftField = new TextField();
        shiftLabel.setLabelFor(shiftField);

        Label curveLabel = new Label("Curve type of this segment:");
        ComboBox<String> curveCombo = new ComboBox<>();
        for (String name : CURVE_NAMES) {
            curveCombo.getItems().add(name);
        }
        curveLabel.setLabelFor(curveCombo);

        Label errorLabel = new Label("");
        errorLabel.setWrapText(true);
        errorLabel.setMaxWidth(420);
        errorLabel.setFocusTraversable(true);

        Button addButton = new Button("Add a segment after this one");
        Button removeButton = new Button("Remove this segment");
        Button okButton = new Button("OK");
        okButton.setDefaultButton(true);
        Button cancelButton = new Button("Cancel");
        cancelButton.setCancelButton(true);

        int[] current = {0};
        boolean[] updating = {false};
        Optional<PitchbendData>[] result = new Optional[] {Optional.empty()};

        Runnable refreshCombo = () -> {
            updating[0] = true;
            segCombo.getItems().clear();
            for (int i = 0; i < widths.size(); i++) {
                segCombo.getItems().add("Segment " + (i + 1) + " of " + widths.size());
            }
            segCombo.getSelectionModel().select(current[0]);
            updating[0] = false;
        };
        Runnable loadFields = () -> {
            int i = current[0];
            widthField.setText(fmt(widths.get(i)));
            boolean last = i == widths.size() - 1;
            shiftField.setDisable(last);
            shiftField.setText(last ? "" : fmt(shifts.get(i) * 10.0));
            int curveIndex = 0;
            for (int c = 0; c < CURVE_CODES.length; c++) {
                if (CURVE_CODES[c].equals(curves.get(i))) {
                    curveIndex = c;
                }
            }
            curveCombo.getSelectionModel().select(curveIndex);
        };
        // Writes the visible fields back into the lists; returns an error message or null.
        java.util.function.Supplier<String> commitFields = () -> {
            int i = current[0];
            double width;
            try {
                width = Double.parseDouble(widthField.getText().trim());
            } catch (NumberFormatException e) {
                return "The segment length must be a number of milliseconds.";
            }
            if (width <= 0) {
                return "The segment length must be greater than zero.";
            }
            if (i < widths.size() - 1) {
                double cents;
                try {
                    cents = Double.parseDouble(shiftField.getText().trim());
                } catch (NumberFormatException e) {
                    return "The pitch offset must be a number of cents.";
                }
                shifts.set(i, cents / 10.0);
            }
            widths.set(i, width);
            int curveIndex = Math.max(0, curveCombo.getSelectionModel().getSelectedIndex());
            curves.set(i, CURVE_CODES[curveIndex]);
            return null;
        };
        java.util.function.Consumer<String> showError = message -> {
            errorLabel.setText(message);
            errorLabel.requestFocus();
        };

        refreshCombo.run();
        loadFields.run();

        segCombo.getSelectionModel().selectedIndexProperty().addListener((obs, oldIndex, newIndex) -> {
            if (updating[0] || newIndex.intValue() < 0) {
                return;
            }
            String error = commitFields.get();
            if (error != null) {
                updating[0] = true;
                segCombo.getSelectionModel().select(current[0]);
                updating[0] = false;
                showError.accept(error);
                return;
            }
            errorLabel.setText("");
            current[0] = newIndex.intValue();
            loadFields.run();
        });

        addButton.setOnAction(event -> {
            String error = commitFields.get();
            if (error != null) {
                showError.accept(error);
                return;
            }
            int i = current[0];
            widths.add(i + 1, 50.0);
            curves.add(i + 1, "");
            shifts.add(Math.min(i + 1, shifts.size()), 0.0);
            current[0] = i + 1;
            errorLabel.setText("");
            refreshCombo.run();
            loadFields.run();
            errorLabel.setText("Segment added. Now editing segment " + (current[0] + 1)
                    + " of " + widths.size() + ".");
            errorLabel.requestFocus();
        });
        removeButton.setOnAction(event -> {
            if (widths.size() <= 1) {
                showError.accept("At least one segment is required.");
                return;
            }
            int i = current[0];
            int n = widths.size();
            widths.remove(i);
            curves.remove(i);
            shifts.remove(i < n - 1 ? i : n - 2);
            current[0] = Math.min(i, widths.size() - 1);
            refreshCombo.run();
            loadFields.run();
            errorLabel.setText("Segment removed. Now editing segment " + (current[0] + 1)
                    + " of " + widths.size() + ".");
            errorLabel.requestFocus();
        });
        okButton.setOnAction(event -> {
            String error = commitFields.get();
            double start;
            try {
                start = Double.parseDouble(startField.getText().trim());
            } catch (NumberFormatException e) {
                error = "The start offset must be a number of milliseconds.";
                start = 0.0;
            }
            if (error != null) {
                showError.accept(error);
                return;
            }
            result[0] = Optional.of(new PitchbendData(
                    ImmutableList.of(start, 0.0),
                    ImmutableList.copyOf(widths),
                    ImmutableList.copyOf(shifts),
                    ImmutableList.copyOf(curves)));
            dialog.close();
        });
        cancelButton.setOnAction(event -> dialog.close());

        VBox root = new VBox(8, intro, startLabel, startField, segLabel, segCombo, widthLabel,
                widthField, shiftLabel, shiftField, curveLabel, curveCombo, errorLabel,
                new HBox(8, addButton, removeButton), new HBox(8, okButton, cancelButton));
        root.setPadding(new Insets(15));
        dialog.setScene(new Scene(root));
        dialog.setOnShown(event -> Platform.runLater(intro::requestFocus));
        dialog.showAndWait();
        return result[0];
    }
}
