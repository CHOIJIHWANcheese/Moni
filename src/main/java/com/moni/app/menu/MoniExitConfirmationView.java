package com.moni.app.menu;

import java.util.Objects;

import com.moni.app.ui.MoniWindowTheme;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

/** Moni-styled confirmation window shown before the application exits. */
final class MoniExitConfirmationView {
    private final Stage stage = new Stage(StageStyle.UTILITY);
    private Runnable onConfirm = () -> { };

    MoniExitConfirmationView(Stage owner) {
        stage.initOwner(Objects.requireNonNull(owner, "owner must not be null"));
        stage.initModality(Modality.WINDOW_MODAL);
        stage.setAlwaysOnTop(true);
        stage.setResizable(false);
        stage.setTitle("모니 종료");

        Label title = new Label("모니 종료");
        title.setStyle(
                "-fx-font-size: 20; "
                        + "-fx-font-weight: bold; "
                        + "-fx-text-fill: #07162F;"
        );

        Label message = new Label("정말 모니를 종료할까요?");
        message.setWrapText(true);

        Button yes = new Button("예");
        Button no = new Button("아니요");
        yes.setStyle(MoniWindowTheme.BUTTON_STYLE);
        no.setStyle(MoniWindowTheme.BUTTON_STYLE);

        yes.setOnAction(event -> {
            Runnable confirmedAction = onConfirm;
            hide();
            confirmedAction.run();
        });
        no.setOnAction(event -> hide());

        HBox buttons = new HBox(8, yes, no);
        buttons.setAlignment(Pos.CENTER_RIGHT);

        VBox root = new VBox(18, title, message, buttons);
        root.setPadding(new Insets(18));
        MoniWindowTheme.bindPanel(root);

        stage.setScene(new Scene(root, 390, 180));
        stage.setOnCloseRequest(event -> {
            event.consume();
            hide();
        });
    }

    void show(Runnable onConfirm) {
        this.onConfirm = Objects.requireNonNull(onConfirm, "onConfirm must not be null");
        if (!stage.isShowing()) {
            stage.show();
        }
        stage.toFront();
        stage.requestFocus();
    }

    void dispose() {
        stage.close();
    }

    private void hide() {
        stage.hide();
        onConfirm = () -> { };
    }
}
