package com.moni.app.settings;

import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.util.Objects;
import java.util.function.Consumer;

import com.moni.app.persona.MoniPersona;
import com.moni.app.ui.MoniWindowTheme;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.DirectoryChooser;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.StringConverter;

/** Moni-styled settings window with navigation between setting pages. */
final class MoniSettingsView {
    private static final URI ASSET_SHARING_SITE =
            URI.create("https://moni-workshop-dtpet.choijheese.chatgpt.site");
    private static final String SELECTED_NAVIGATION_STYLE = MoniWindowTheme.BUTTON_STYLE
            + " -fx-background-color: #087F9B; -fx-text-fill: white;";

    private final Stage stage = new Stage(StageStyle.UTILITY);
    private final Spinner<Integer> characterSize = new Spinner<>(
            MoniSettings.MIN_SIZE_PERCENT,
            MoniSettings.MAX_SIZE_PERCENT,
            MoniSettings.DEFAULT_SIZE_PERCENT,
            10
    );
    private final ColorPicker popupColor = new ColorPicker(
            Color.web(MoniSettings.DEFAULT_POPUP_COLOR)
    );
    private final Button sizeNavigation = new Button("모니 크기");
    private final Button colorNavigation = new Button("팝업 색상");
    private final Button assetNavigation = new Button("에셋");
    private final Button personaNavigation = new Button("성격");
    private final Button aiNavigation = new Button("AI");
    private final TextField assetDirectory = new TextField();
    private final Label assetStatus = new Label();
    private final ComboBox<MoniPersona> persona = new ComboBox<>();
    private final PasswordField apiKey = new PasswordField();
    private final Label aiStatus = new Label();
    private final Button saveApiKey = new Button("API 키 저장");
    private final Button testAiConnection = new Button("연결 테스트");
    private final Button deleteApiKey = new Button("API 키 삭제");
    private final VBox content = new VBox();
    private final VBox sizePage;
    private final VBox colorPage;
    private final VBox assetPage;
    private final VBox personaPage;
    private final VBox aiPage;

    private Consumer<MoniSettings> onSave = settings -> { };
    private Runnable onReset = () -> { };
    private Consumer<String> onSaveApiKey = key -> { };
    private Runnable onTestAiConnection = () -> { };
    private Runnable onDeleteApiKey = () -> { };

    MoniSettingsView() {
        stage.initModality(Modality.NONE);
        stage.setAlwaysOnTop(true);
        stage.setResizable(false);
        stage.setTitle("Moni 설정");

        Label title = new Label("Moni 설정");
        title.setStyle("-fx-font-size: 20; -fx-font-weight: bold; -fx-text-fill: #07162F;");

        sizeNavigation.setOnAction(event -> showSizePage());
        colorNavigation.setOnAction(event -> showColorPage());
        assetNavigation.setOnAction(event -> showAssetPage());
        personaNavigation.setOnAction(event -> showPersonaPage());
        aiNavigation.setOnAction(event -> showAiPage());
        HBox navigation = new HBox(
                8,
                sizeNavigation,
                colorNavigation,
                assetNavigation,
                personaNavigation,
                aiNavigation
        );
        navigation.setAlignment(Pos.CENTER_LEFT);

        sizePage = createSizePage();
        colorPage = createColorPage();
        assetPage = createAssetPage();
        personaPage = createPersonaPage();
        aiPage = createAiPage();
        content.setMinHeight(188);

        Button save = new Button("저장");
        Button reset = new Button("초기화");
        Button cancel = new Button("취소");
        save.setStyle(MoniWindowTheme.BUTTON_STYLE);
        reset.setStyle(MoniWindowTheme.BUTTON_STYLE);
        cancel.setStyle(MoniWindowTheme.BUTTON_STYLE);
        save.setOnAction(event -> onSave.accept(new MoniSettings(
                characterSize.getValue(),
                toHex(popupColor.getValue()),
                assetDirectory.getText(),
                persona.getValue().id()
        )));
        reset.setOnAction(event -> onReset.run());
        cancel.setOnAction(event -> hide());

        HBox buttons = new HBox(8, save, reset, cancel);
        buttons.setAlignment(Pos.CENTER_RIGHT);

        VBox root = new VBox(14, title, navigation, content, buttons);
        root.setPadding(new Insets(18));
        MoniWindowTheme.bindPanel(root);

        stage.setScene(new Scene(root, 430, 380));
        stage.setOnCloseRequest(event -> {
            event.consume();
            hide();
        });
        showSizePage();
    }

    void setOnSave(Consumer<MoniSettings> onSave) {
        this.onSave = Objects.requireNonNull(onSave, "onSave must not be null");
    }

    void setOnReset(Runnable onReset) {
        this.onReset = Objects.requireNonNull(onReset, "onReset must not be null");
    }

    void setOnSaveApiKey(Consumer<String> onSaveApiKey) {
        this.onSaveApiKey = Objects.requireNonNull(
                onSaveApiKey,
                "onSaveApiKey must not be null"
        );
    }

    void setOnTestAiConnection(Runnable onTestAiConnection) {
        this.onTestAiConnection = Objects.requireNonNull(
                onTestAiConnection,
                "onTestAiConnection must not be null"
        );
    }

    void setOnDeleteApiKey(Runnable onDeleteApiKey) {
        this.onDeleteApiKey = Objects.requireNonNull(
                onDeleteApiKey,
                "onDeleteApiKey must not be null"
        );
    }

    void show(MoniSettings settings) {
        setSettings(settings);
        showSizePage();
        if (!stage.isShowing()) {
            stage.show();
        }
        stage.toFront();
        stage.requestFocus();
    }

    void setSettings(MoniSettings settings) {
        MoniSettings checkedSettings = Objects.requireNonNull(settings, "settings must not be null");
        characterSize.getValueFactory().setValue(checkedSettings.characterSizePercent());
        popupColor.setValue(Color.web(checkedSettings.popupColorHex()));
        assetDirectory.setText(checkedSettings.assetDirectory());
        persona.setValue(MoniPersona.find(checkedSettings.personaId()));
        assetStatus.setText("");
    }

    void hide() {
        stage.hide();
    }

    void dispose() {
        stage.close();
    }

    void showAssetError(String message) {
        assetStatus.setStyle("-fx-text-fill: #B00020; -fx-font-weight: bold;");
        assetStatus.setText(Objects.requireNonNullElse(message, "에셋을 적용하지 못했습니다."));
        showAssetPage();
    }

    void showAssetStatus(String message) {
        assetStatus.setStyle("-fx-text-fill: #07162F;");
        assetStatus.setText(Objects.requireNonNull(message, "message must not be null"));
    }

    void setAiRegistered(boolean registered) {
        apiKey.clear();
        apiKey.setPromptText(registered
                ? "등록된 API 키가 있습니다. 변경할 때만 새 키를 입력하세요."
                : "Gemini API 키를 입력하세요.");
        showAiStatus(registered
                ? "상태: API 키 등록됨"
                : "상태: API 키 미등록");
    }

    void clearApiKeyInput() {
        apiKey.clear();
    }

    void setAiBusy(boolean busy) {
        saveApiKey.setDisable(busy);
        testAiConnection.setDisable(busy);
        deleteApiKey.setDisable(busy);
    }

    void showAiStatus(String message) {
        aiStatus.setStyle("-fx-text-fill: #07162F;");
        aiStatus.setText(Objects.requireNonNull(message, "message must not be null"));
    }

    void showAiError(String message) {
        aiStatus.setStyle("-fx-text-fill: #B00020; -fx-font-weight: bold;");
        aiStatus.setText(Objects.requireNonNullElse(message, "Gemini 설정을 처리하지 못했습니다."));
        showAiPage();
    }

    private VBox createSizePage() {
        Label section = sectionLabel("캐릭터");
        characterSize.setEditable(false);
        characterSize.setMinWidth(100);
        characterSize.setPrefWidth(100);
        characterSize.setMaxWidth(100);
        HBox sizeRow = new HBox(
                8,
                fixedLabel("모니 크기"),
                characterSize,
                fixedLabel("%")
        );
        sizeRow.setAlignment(Pos.CENTER_LEFT);
        return new VBox(12, section, sizeRow);
    }

    private VBox createColorPage() {
        Label section = sectionLabel("팝업창 색상");
        popupColor.setMinWidth(150);
        popupColor.setPrefWidth(150);
        HBox colorRow = new HBox(8, fixedLabel("배경 색상"), popupColor);
        colorRow.setAlignment(Pos.CENTER_LEFT);
        return new VBox(12, section, colorRow);
    }

    private VBox createAssetPage() {
        Label section = sectionLabel("모니 에셋");
        assetDirectory.setEditable(false);
        assetDirectory.setPromptText("기본 Moni 에셋");
        assetDirectory.setPrefWidth(350);

        Button choose = new Button("폴더 선택");
        Button useDefault = new Button("기본 에셋 사용");
        Button sharingSite = new Button("에셋 공유 사이트");
        choose.setStyle(MoniWindowTheme.BUTTON_STYLE);
        useDefault.setStyle(MoniWindowTheme.BUTTON_STYLE);
        sharingSite.setStyle(MoniWindowTheme.BUTTON_STYLE);
        choose.setOnAction(event -> chooseAssetDirectory());
        useDefault.setOnAction(event -> {
            assetDirectory.clear();
            showAssetStatus("저장하면 기본 Moni 에셋을 사용합니다.");
        });
        sharingSite.setOnAction(event -> {
            try {
                Desktop.getDesktop().browse(ASSET_SHARING_SITE);
            } catch (IOException | UnsupportedOperationException | SecurityException error) {
                showAssetError("기본 브라우저에서 모니 작업실을 열지 못했습니다.");
            }
        });

        HBox assetButtons = new HBox(8, choose, useDefault);
        Label guide = new Label("필수 PNG 파일 8개 · 각 파일 크기 512×160");
        guide.setWrapText(true);
        assetStatus.setWrapText(true);
        assetStatus.setMinHeight(34);
        return new VBox(8, section, assetDirectory, assetButtons, sharingSite, guide, assetStatus);
    }

    private VBox createPersonaPage() {
        Label section = sectionLabel("성격");
        persona.getItems().setAll(MoniPersona.builtIns());
        persona.setConverter(new StringConverter<>() {
            @Override
            public String toString(MoniPersona value) {
                return value == null ? "" : value.name();
            }

            @Override
            public MoniPersona fromString(String text) {
                return MoniPersona.find(text);
            }
        });
        persona.setPrefWidth(180);
        persona.setValue(MoniPersona.CHEERFUL);

        Label guide = new Label(
                "추후 에셋 공유 사이트에서 사용자 제작 성격을 업로드하고 변경할 수 있습니다.\n"
                        + "AI API 키를 등록해야 선택한 성격의 대사가 정상적으로 생성됩니다."
        );
        guide.setWrapText(true);
        return new VBox(10, section, persona, guide);
    }

    private VBox createAiPage() {
        Label section = sectionLabel("Gemini AI");
        apiKey.setPromptText("Gemini API 키를 입력하세요.");
        apiKey.setPrefWidth(390);

        saveApiKey.setStyle(MoniWindowTheme.BUTTON_STYLE);
        testAiConnection.setStyle(MoniWindowTheme.BUTTON_STYLE);
        deleteApiKey.setStyle(MoniWindowTheme.BUTTON_STYLE);
        saveApiKey.setOnAction(event -> onSaveApiKey.accept(apiKey.getText()));
        testAiConnection.setOnAction(event -> onTestAiConnection.run());
        deleteApiKey.setOnAction(event -> onDeleteApiKey.run());

        HBox apiButtons = new HBox(8, saveApiKey, testAiConnection, deleteApiKey);
        Label model = new Label("사용 모델: gemini-3.5-flash-lite");
        Label privacyGuide = new Label(
                "무료 등급에 보낸 대화는 Google 제품 개선에 사용될 수 있습니다. "
                        + "민감한 정보는 입력하지 마세요."
        );
        privacyGuide.setWrapText(true);
        aiStatus.setWrapText(true);
        aiStatus.setMinHeight(34);
        return new VBox(8, section, apiKey, apiButtons, model, privacyGuide, aiStatus);
    }

    private void showSizePage() {
        content.getChildren().setAll(sizePage);
        sizeNavigation.setStyle(SELECTED_NAVIGATION_STYLE);
        colorNavigation.setStyle(MoniWindowTheme.BUTTON_STYLE);
        assetNavigation.setStyle(MoniWindowTheme.BUTTON_STYLE);
        personaNavigation.setStyle(MoniWindowTheme.BUTTON_STYLE);
        aiNavigation.setStyle(MoniWindowTheme.BUTTON_STYLE);
    }

    private void showColorPage() {
        content.getChildren().setAll(colorPage);
        sizeNavigation.setStyle(MoniWindowTheme.BUTTON_STYLE);
        colorNavigation.setStyle(SELECTED_NAVIGATION_STYLE);
        assetNavigation.setStyle(MoniWindowTheme.BUTTON_STYLE);
        personaNavigation.setStyle(MoniWindowTheme.BUTTON_STYLE);
        aiNavigation.setStyle(MoniWindowTheme.BUTTON_STYLE);
    }

    private void showAssetPage() {
        content.getChildren().setAll(assetPage);
        sizeNavigation.setStyle(MoniWindowTheme.BUTTON_STYLE);
        colorNavigation.setStyle(MoniWindowTheme.BUTTON_STYLE);
        assetNavigation.setStyle(SELECTED_NAVIGATION_STYLE);
        personaNavigation.setStyle(MoniWindowTheme.BUTTON_STYLE);
        aiNavigation.setStyle(MoniWindowTheme.BUTTON_STYLE);
    }

    private void showPersonaPage() {
        content.getChildren().setAll(personaPage);
        sizeNavigation.setStyle(MoniWindowTheme.BUTTON_STYLE);
        colorNavigation.setStyle(MoniWindowTheme.BUTTON_STYLE);
        assetNavigation.setStyle(MoniWindowTheme.BUTTON_STYLE);
        personaNavigation.setStyle(SELECTED_NAVIGATION_STYLE);
        aiNavigation.setStyle(MoniWindowTheme.BUTTON_STYLE);
    }

    private void showAiPage() {
        content.getChildren().setAll(aiPage);
        sizeNavigation.setStyle(MoniWindowTheme.BUTTON_STYLE);
        colorNavigation.setStyle(MoniWindowTheme.BUTTON_STYLE);
        assetNavigation.setStyle(MoniWindowTheme.BUTTON_STYLE);
        personaNavigation.setStyle(MoniWindowTheme.BUTTON_STYLE);
        aiNavigation.setStyle(SELECTED_NAVIGATION_STYLE);
    }

    private void chooseAssetDirectory() {
        DirectoryChooser chooser = new DirectoryChooser();
        chooser.setTitle("Moni 에셋 폴더 선택");
        if (!assetDirectory.getText().isBlank()) {
            File currentDirectory = new File(assetDirectory.getText());
            if (currentDirectory.isDirectory()) {
                chooser.setInitialDirectory(currentDirectory);
            }
        }
        File selectedDirectory = chooser.showDialog(stage);
        if (selectedDirectory != null) {
            assetDirectory.setText(selectedDirectory.getAbsolutePath());
            showAssetStatus("저장을 누르면 선택한 에셋을 적용합니다.");
        }
    }

    private static Label sectionLabel(String text) {
        Label label = new Label(text);
        label.setStyle("-fx-font-size: 15; -fx-font-weight: bold; -fx-text-fill: #087F9B;");
        return label;
    }

    private static Label fixedLabel(String text) {
        Label label = new Label(text);
        label.setMinWidth(Region.USE_PREF_SIZE);
        return label;
    }

    private static String toHex(Color color) {
        return String.format(
                "#%02X%02X%02X",
                Math.round(color.getRed() * 255),
                Math.round(color.getGreen() * 255),
                Math.round(color.getBlue() * 255)
        );
    }
}
