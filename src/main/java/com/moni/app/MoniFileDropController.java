package com.moni.app;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Consumer;

import com.moni.app.ui.MoniWindowTheme;

import javafx.application.Platform;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.input.DragEvent;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

/** Accepts Explorer drops and asks before permanently deleting the selected file. */
final class MoniFileDropController {
    private static final ButtonType PERMANENT_DELETE = new ButtonType(
            "영구 삭제", ButtonBar.ButtonData.OTHER
    );

    private final Stage owner;
    private final Consumer<String> showMessage;
    private final Runnable onFileDeleted;
    private boolean dropPending;

    MoniFileDropController(Stage owner, Consumer<String> showMessage, Runnable onFileDeleted) {
        this.owner = owner;
        this.showMessage = showMessage;
        this.onFileDeleted = onFileDeleted;
    }

    void acceptFileDrop(DragEvent event) {
        if (!dropPending && event.getDragboard().hasFiles()) {
            // The drag source must never move or remove the file as part of the drop.
            event.acceptTransferModes(TransferMode.COPY);
            event.consume();
        }
    }

    void confirmFileDeletion(DragEvent event) {
        if (!event.getDragboard().hasFiles()) {
            return;
        }
        if (dropPending || event.getTransferMode() != TransferMode.COPY) {
            event.setDropCompleted(false);
            event.consume();
            return;
        }

        List<File> dropped = event.getDragboard().getFiles();
        if (dropped.size() != 1) {
            event.setDropCompleted(false);
            event.consume();
            Platform.runLater(() -> showMessage.accept("파일 한 개만 끌어다 놓아 주세요."));
            return;
        }

        Path path = dropped.getFirst().toPath();
        dropPending = true;
        event.setDropCompleted(true);
        event.consume();
        Platform.runLater(() -> confirmFileDeletion(path));
    }

    private void confirmFileDeletion(Path path) {
        try {
            if (!owner.isShowing()) {
                return;
            }
            try (var file = WindowsFileDeletion.open(path)) {
                if (!confirm(file.path()) || !owner.isShowing()) {
                    return;
                }
                file.markForDeletion();
            }
            onFileDeleted.run();
        } catch (IOException exception) {
            showMessage.accept(exception.getMessage());
        } finally {
            dropPending = false;
        }
    }

    private boolean confirm(Path path) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.initOwner(owner);
        dialog.initModality(Modality.WINDOW_MODAL);
        dialog.setTitle("파일 영구 삭제");
        dialog.setHeaderText("이 파일을 영구 삭제할까요?");

        Label filename = new Label(path.getFileName().toString());
        filename.setWrapText(true);
        filename.setStyle("-fx-font-weight: bold;");
        TextArea fullPath = new TextArea(path.toString());
        fullPath.setEditable(false);
        fullPath.setWrapText(true);
        fullPath.setPrefRowCount(3);
        Label warning = new Label("Windows 휴지통을 거치지 않습니다.");

        var pane = dialog.getDialogPane();
        pane.setPrefWidth(420);
        pane.setContent(new VBox(8, filename, fullPath, warning));
        pane.getButtonTypes().setAll(ButtonType.CANCEL, PERMANENT_DELETE);
        MoniWindowTheme.bindPanel(pane);

        Button cancel = (Button) pane.lookupButton(ButtonType.CANCEL);
        cancel.setText("취소");
        cancel.setDefaultButton(true);
        cancel.setStyle(MoniWindowTheme.BUTTON_STYLE);
        Button delete = (Button) pane.lookupButton(PERMANENT_DELETE);
        delete.setDefaultButton(false);
        delete.setStyle(MoniWindowTheme.BUTTON_STYLE);
        dialog.setOnShown(event -> {
            if (pane.getScene().getWindow() instanceof Stage stage) {
                stage.setAlwaysOnTop(true);
            }
            cancel.requestFocus();
        });

        return dialog.showAndWait().filter(PERMANENT_DELETE::equals).isPresent();
    }
}
