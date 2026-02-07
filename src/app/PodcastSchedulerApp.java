package app;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import model.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class PodcastSchedulerApp extends Application {

    private EpisodeRepository repository = new EpisodeRepository();

    private TextField titleField;
    private TextField durationField;
    private ComboBox<String> typeCombo;
    private DatePicker datePicker;
    private TextField timeField;
    private ListView<Episode> listView;
    private Label messageLabel;


    @Override
    public void start(Stage stage) {

        // -------------------------------
        // INPUT FIELDS
        // -------------------------------
        titleField = new TextField();
        titleField.setPromptText("Episode title");

        durationField = new TextField();
        durationField.setPromptText("Duration (minutes)");

        typeCombo = new ComboBox<>();
        typeCombo.getItems().addAll("Regular", "Bonus");
        typeCombo.setValue("Regular");

        datePicker = new DatePicker();
        timeField = new TextField();
        timeField.setPromptText("HH:MM (24-hour)");

        listView = new ListView<>();
        messageLabel = new Label();


        // -------------------------------
        // BUTTONS
        // -------------------------------
        Button createBtn = new Button("Create & Schedule Episode");
        createBtn.setOnAction(e -> createAndSchedule());

        Button publishBtn = new Button("Publish Selected Episode");
        publishBtn.setOnAction(e -> publishSelected());

        Button saveBtn = new Button("Save All Episodes");
        saveBtn.setOnAction(e -> saveEpisodes());


        // -------------------------------
        // LAYOUT
        // -------------------------------
        VBox root = new VBox(12);
        root.setPadding(new Insets(15));

        root.getChildren().addAll(
                new Label("Episode Title:"), titleField,
                new Label("Duration (minutes):"), durationField,
                new Label("Episode Type:"), typeCombo,
                new Label("Schedule Date:"), datePicker,
                new Label("Schedule Time:"), timeField,
                createBtn,
                new Label("Episodes:"),
                listView,
                publishBtn,
                saveBtn,
                messageLabel
        );

        stage.setScene(new Scene(root, 400, 600));
        stage.setTitle("Podcast Scheduler App");
        stage.show();

        // Try loading existing episodes on startup
        try {
            repository.loadFromFile();
            listView.getItems().setAll(repository.getAllEpisodes());
        } catch (EpisodePersistenceException e) {
            messageLabel.setText("Warning: Could not load file.");
        }
    }


    // -------------------------------
    // Create + Schedule Episode
    // -------------------------------
    private void createAndSchedule() {

        try {
            String title = titleField.getText();
            int duration = Integer.parseInt(durationField.getText());
            String type = typeCombo.getValue();
            String id =typeCombo.getValue();

            if (title.isEmpty()) {
                messageLabel.setText("Title cannot be empty.");
                return;
            }

            if (datePicker.getValue() == null || timeField.getText().isEmpty()) {
                messageLabel.setText("Please select date and time.");
                return;
            }

            LocalDate date = datePicker.getValue();
            LocalTime time = LocalTime.parse(timeField.getText());
            LocalDateTime dateTime = LocalDateTime.of(date, time);

            Episode ep = repository.createEpisode(type, id ,title, duration);

            try {
                repository.scheduleEpisode(ep, dateTime);
                messageLabel.setText("Episode scheduled!");
            } catch (ScheduleConflictException ex) {
                messageLabel.setText("Error: " + ex.getMessage());
            }

            listView.getItems().setAll(repository.getAllEpisodes());

        } catch (Exception e) {
            messageLabel.setText("Invalid input: " + e.getMessage());
        }
    }


    // -------------------------------
    // Publish Episode
    // -------------------------------
    private void publishSelected() {

        Episode ep = listView.getSelectionModel().getSelectedItem();

        if (ep == null) {
            messageLabel.setText("Please select an episode.");
            return;
        }

        if (ep.canPublish(LocalDateTime.now())) {
            ep.publish();
            messageLabel.setText("Episode published!");
        } else {
            messageLabel.setText("Cannot publish yet — scheduled time not arrived.");
        }

        listView.refresh();
    }


    // -------------------------------
    // Save to File
    // -------------------------------
    private void saveEpisodes() {
        try {
            repository.saveToFile();
            messageLabel.setText("Episodes saved!");
        } catch (EpisodePersistenceException e) {
            messageLabel.setText("Save failed: " + e.getMessage());
        }
    }


    public static void main(String[] args) {
        launch(args);
    }

}
