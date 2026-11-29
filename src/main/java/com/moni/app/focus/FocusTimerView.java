package com.moni.app.focus;

import static com.moni.app.ui.MoniWindowTheme.BUTTON_STYLE;

import java.util.Objects;
import java.util.function.Consumer;

import com.moni.app.ui.MoniWindowTheme;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

/** Focus settings and running countdown window. */
final class FocusTimerView {
    private final Stage stage = new Stage(StageStyle.UTILITY);
    private final VBox root = new VBox(14);
    private final VBox settingsPane = new VBox(12);
    private final VBox runningPane = new VBox(16);
    private final Spinner<Integer> hours = new Spinner<>(0, 12, 0);
    private final Spinner<Integer> minutes = new Spinner<>(0, 59, 25);
    private final Spinner<Integer> reminderMinutes = new Spinner<>(1, 720, 5);
    private final CheckBox showMoni = new CheckBox("집중시간 내 Moni 모습 보이기");
    private final CheckBox movementEnabled = new CheckBox("집중시간 내 Moni 이동 활성화");
    private final Label remainingTime = new Label("25:00");
    private final Button runningAction = new Button("집중 종료");

    private Consumer<FocusTimerSettings> onStart = settings -> { };
    private Runnable onStop = () -> { };
    private boolean running;

    FocusTimerView(Stage owner) {
        stage.initOwner(Objects.requireNonNull(owner, "owner must not be null"));
        stage.initModality(Modality.NONE);
        stage.setAlwaysOnTop(true);
        stage.setResizable(false);
        stage.setTitle("Moni 집중 타이머");

        root.setPadding(new Insets(18));
        MoniWindowTheme.bindPanel(root);
        createSettingsPane();
        createRunningPane();
        root.getChildren().setAll(settingsPane);
        stage.setScene(new Scene(root, 390, 310));
        stage.setOnCloseRequest(event -> {
            event.consume();
            if (running) {
                onStop.run();
            } else {
                stage.hide();
            }
        });
    }

    void setOnStart(Consumer<FocusTimerSettings> onStart) {
        this.onStart = Objects.requireNonNull(onStart, "onStart must not be null");
    }

    void setOnStop(Runnable onStop) {
        this.onStop = Objects.requireNonNull(onStop, "onStop must not be null");
    }

    void showSettings() {
        running = false;
        root.getChildren().setAll(settingsPane);
        stage.setHeight(350);
        showAndRaise();
    }

    void showRunning(int remainingSeconds) {
        running = true;
        runningAction.setText("집중 종료");
        updateRemaining(remainingSeconds);
        root.getChildren().setAll(runningPane);
        stage.setHeight(210);
        showAndRaise();
    }

    void updateRemaining(int remainingSeconds) {
        int hoursPart = remainingSeconds / 3600;
        int minutesPart = (remainingSeconds % 3600) / 60;
        int secondsPart = remainingSeconds % 60;
        remainingTime.setText(hoursPart > 0
                ? String.format("%02d:%02d:%02d", hoursPart, minutesPart, secondsPart)
                : String.format("%02d:%02d", minutesPart, secondsPart));
    }

    void showCompleted() {
        running = false;
        remainingTime.setText("집중 완료!");
        runningAction.setText("닫기");
        root.getChildren().setAll(runningPane);
        stage.setHeight(210);
        showAndRaise();
    }

    void hide() {
        stage.hide();
    }

    void dispose() {
        stage.close();
    }

    private void createSettingsPane() {
        Label title = new Label("집중 타이머 설정");
        title.setStyle("-fx-font-size: 20; -fx-font-weight: bold; -fx-text-fill: #07162F;");

        hours.setMinWidth(74);
        hours.setPrefWidth(74);
        hours.setMaxWidth(74);

        minutes.setMinWidth(74);
        minutes.setPrefWidth(74);
        minutes.setMaxWidth(74);

        reminderMinutes.setMinWidth(120);
        reminderMinutes.setPrefWidth(120);
        reminderMinutes.setMaxWidth(120);

        HBox focusTimeRow = new HBox(
                8,
                fixedLabel("집중 시간"),
                hours,
                fixedLabel("시간"),
                minutes,
                fixedLabel("분")
        );
        focusTimeRow.setAlignment(Pos.CENTER_LEFT);

        HBox reminderRow = new HBox(
                8,
                fixedLabel("알림 간격"),
                reminderMinutes,
                fixedLabel("분마다")
        );
        reminderRow.setAlignment(Pos.CENTER_LEFT);

        VBox timeFields = new VBox(10, focusTimeRow, reminderRow);

        showMoni.setSelected(true);
        movementEnabled.setSelected(false);

        Button start = new Button("집중 시작");
        Button cancel = new Button("취소");
        start.setStyle(BUTTON_STYLE);
        cancel.setStyle(BUTTON_STYLE);
        start.setOnAction(event -> requestStart());
        cancel.setOnAction(event -> stage.hide());
        HBox buttons = new HBox(8, start, cancel);
        buttons.setAlignment(Pos.CENTER_RIGHT);

        settingsPane.getChildren().addAll(title, timeFields, showMoni, movementEnabled, buttons);
    }

    private void createRunningPane() {
        Label title = new Label("집중 중");
        title.setStyle("-fx-font-size: 18; -fx-font-weight: bold; -fx-text-fill: #07162F;");
        remainingTime.setStyle("-fx-font-size: 34; -fx-font-weight: bold; -fx-text-fill: #087F9B;");
        runningAction.setStyle(BUTTON_STYLE);
        runningAction.setOnAction(event -> {
            if (running) {
                onStop.run();
            } else {
                stage.hide();
            }
        });
        runningPane.setAlignment(Pos.CENTER);
        runningPane.getChildren().addAll(title, remainingTime, runningAction);
    }

    private void requestStart() {
        int durationMinutes = hours.getValue() * 60 + minutes.getValue();
        int reminderInterval = reminderMinutes.getValue();
        if (durationMinutes <= 0 || reminderInterval > durationMinutes) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.initOwner(stage);
            alert.setTitle("집중 타이머 설정 확인");
            alert.setHeaderText("시간 설정을 확인해 주세요.");
            alert.setContentText("집중 시간은 1분 이상이어야 하며, 알림 간격은 집중 시간보다 길 수 없습니다.");
            alert.showAndWait();
            return;
        }
        onStart.accept(new FocusTimerSettings(
                durationMinutes,
                reminderInterval,
                showMoni.isSelected(),
                movementEnabled.isSelected()
        ));
    }

    private static Label fixedLabel(String text) {
        Label label = new Label(text);
        label.setMinWidth(Region.USE_PREF_SIZE);
        return label;
    }

    private void showAndRaise() {
        if (!stage.isShowing()) {
            stage.show();
        }
        stage.toFront();
        stage.requestFocus();
    }
}
