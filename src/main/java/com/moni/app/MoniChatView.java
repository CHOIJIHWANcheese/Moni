package com.moni.app;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.Function;

import com.moni.app.ui.MoniWindowTheme;

import javafx.application.Platform;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

/** Collects one message at a time and keeps recent exchanges for follow-up questions. */
final class MoniChatView {
    static final String RESPONSE_UNAVAILABLE = "응답을 받지 못했어요. 잠시 뒤 다시 보내 주세요.";
    private static final int RECENT_EXCHANGE_LIMIT = 6;

    private final Stage stage = new Stage(StageStyle.UTILITY);
    private final TextField input = new TextField();
    private final Deque<Exchange> recentExchanges = new ArrayDeque<>();
    private final Function<String, CompletableFuture<String>> requestReply;
    private final Consumer<String> showReply;
    private final SimpleBooleanProperty waitingForReply = new SimpleBooleanProperty();
    private boolean disposed;

    MoniChatView(Stage owner, Function<String, CompletableFuture<String>> requestReply, Consumer<String> showReply) {
        this.requestReply = requestReply;
        this.showReply = showReply;
        stage.initOwner(owner);
        stage.setAlwaysOnTop(true);
        stage.setResizable(false);
        stage.setTitle("모니에게 말하기");
        stage.setOnHidden(event -> input.clear());

        input.setPromptText("모니에게 할 말");
        input.setAccessibleText("메시지");
        input.setOnAction(event -> sendMessage());
        Button send = new Button("보내기");
        send.setStyle(MoniWindowTheme.BUTTON_STYLE);
        send.disableProperty().bind(input.textProperty().isEmpty().or(waitingForReply));
        send.setOnAction(event -> sendMessage());

        HBox panel = new HBox(8, input, send);
        HBox.setHgrow(input, Priority.ALWAYS);
        panel.setAlignment(Pos.CENTER_LEFT);
        panel.setPadding(new Insets(12));
        MoniWindowTheme.bindPanel(panel);

        Scene scene = new Scene(panel, 400, 60);
        scene.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                stage.hide();
                event.consume();
            }
        });
        stage.setScene(scene);
    }

    void show() {
        stage.show();
        stage.toFront();
        stage.requestFocus();
        input.requestFocus();
    }

    void dispose() {
        disposed = true;
        stage.close();
    }

    private void sendMessage() {
        String message = input.getText().strip();
        if (message.isEmpty() || waitingForReply.get()) {
            return;
        }

        waitingForReply.set(true);
        input.clear();
        input.requestFocus();
        requestReply.apply(conversationPrompt(message)).whenComplete((reply, error) ->
                Platform.runLater(() -> finishReply(message, error == null ? reply : RESPONSE_UNAVAILABLE)));
    }

    private void finishReply(String message, String reply) {
        if (disposed) {
            return;
        }
        waitingForReply.set(false);
        if (!RESPONSE_UNAVAILABLE.equals(reply)) {
            recentExchanges.addLast(new Exchange(message, reply));
            if (recentExchanges.size() > RECENT_EXCHANGE_LIMIT) {
                recentExchanges.removeFirst();
            }
        }
        showReply.accept(reply);
    }

    private String conversationPrompt(String message) {
        StringBuilder prompt = new StringBuilder(
                "최근 대화의 맥락을 이어서 마지막 사용자 메시지에 모니의 성격으로 답해라.\n\n"
        );
        for (Exchange exchange : recentExchanges) {
            prompt.append("사용자: ").append(exchange.message()).append('\n');
            prompt.append("모니: ").append(exchange.reply()).append('\n');
        }
        return prompt.append("사용자: ").append(message).toString();
    }

    private record Exchange(String message, String reply) {
    }
}
