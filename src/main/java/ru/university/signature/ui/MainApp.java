package ru.university.signature.ui;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.university.signature.model.AnalysisResult;
import ru.university.signature.model.Signature;
import ru.university.signature.repository.SignatureRepository;
import ru.university.signature.service.FileAnalyzer;
import ru.university.signature.service.FileRestorer;
import ru.university.signature.service.FileToolException;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;

/**
 * Графический интерфейс приложения анализа и восстановления расширения файла.
 */
public class MainApp extends Application {

    private static final Logger LOG = LogManager.getLogger(MainApp.class);

    private final Label fileLabel = new Label("Файл: —");
    private final Label extensionLabel = new Label("Текущее расширение: —");
    private final Label typeLabel = new Label("Определённый тип: —");
    private final Label statusLabel = new Label();
    private final Button restoreButton = new Button("Восстановить расширение");

    private FileAnalyzer analyzer;
    private FileRestorer restorer;
    private AnalysisResult result;

    /**
     * Инициализирует сервисы и отображает главное окно.
     * @param stage главное окно приложения
     */
    @Override
    public void start(Stage stage) {
        LOG.info("Запуск графического интерфейса");
        initServices();
        restoreButton.setDisable(true);
        statusLabel.setWrapText(true);
        stage.setTitle("Анализатор сигнатур файлов");
        stage.setScene(new Scene(createLayout(), 620, 280));
        stage.show();
    }

    /**
     * Создаёт репозиторий, анализатор и восстановитель; при ошибке показывает сообщение.
     */
    private void initServices() {
        try {
            SignatureRepository repository = new SignatureRepository();
            analyzer = new FileAnalyzer(repository);
            restorer = new FileRestorer();
        } catch (IOException e) {
            LOG.error("Не удалось загрузить базу сигнатур", e);
            showError("База сигнатур недоступна: " + e.getMessage());
        }
    }

    /**
     * Собирает вертикальную панель с элементами управления.
     * @return корневой контейнер сцены
     */
    private VBox createLayout() {
        Button chooseButton = new Button("Выбрать файл");
        chooseButton.setOnAction(event -> chooseFile());
        restoreButton.setOnAction(event -> restoreExtension());
        VBox root = new VBox(12, chooseButton, fileLabel, extensionLabel, typeLabel, restoreButton, statusLabel);
        root.setPadding(new Insets(16));
        return root;
    }

    /**
     * Открывает диалог выбора файла и запускает анализ.
     */
    private void chooseFile() {
        if (analyzer == null) {
            showError("База сигнатур не загружена, анализ невозможен");
            return;
        }
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Выберите файл для анализа");
        File file = chooser.showOpenDialog(fileLabel.getScene().getWindow());
        if (file != null) {
            analyzeFile(file.toPath());
        }
    }

    /**
     * Анализирует файл и обновляет интерфейс.
     * @param path путь к выбранному файлу
     */
    private void analyzeFile(Path path) {
        try {
            result = analyzer.analyze(path);
            updateLabels();
        } catch (FileToolException e) {
            LOG.error("Ошибка анализа файла {}", path, e);
            result = null;
            resetLabels();
            showError(e.getMessage());
        }
    }

    /**
     * Отображает результаты анализа в подписях окна.
     */
    private void updateLabels() {
        fileLabel.setText("Файл: " + result.path().getFileName());
        extensionLabel.setText("Текущее расширение: " + currentExtensionText());
        typeLabel.setText("Определённый тип: " + detectedTypeText());
        restoreButton.setDisable(!result.identified() || result.extensionCorrect());
        if (result.identified()) {
            showInfo(result.extensionCorrect() ? "Расширение уже корректно" : "Нажмите «Восстановить расширение»");
        } else {
            showError("Неизвестный формат: восстановление недоступно");
        }
    }

    /**
     * Формирует текст текущего расширения.
     * @return расширение с точкой или пометка об его отсутствии
     */
    private String currentExtensionText() {
        return result.currentExtension().isEmpty() ? "(нет)" : "." + result.currentExtension();
    }

    /**
     * Формирует описание определённого типа.
     * @return описание типа или пометка «неизвестен»
     */
    private String detectedTypeText() {
        return result.signature()
                .map(s -> s.description() + " (." + s.extension() + ")")
                .orElse("неизвестен");
    }

    /**
     * Сбрасывает подписи к исходному состоянию.
     */
    private void resetLabels() {
        fileLabel.setText("Файл: —");
        extensionLabel.setText("Текущее расширение: —");
        typeLabel.setText("Определённый тип: —");
        restoreButton.setDisable(true);
    }

    /**
     * Восстанавливает расширение выбранного файла и повторно анализирует его.
     */
    private void restoreExtension() {
        Signature signature = result == null ? null : result.signature().orElse(null);
        if (signature == null) {
            showError("Сначала выберите файл с распознанным форматом");
            return;
        }
        try {
            Path restored = restorer.restore(result.path(), signature);
            analyzeFile(restored);
            showInfo("Расширение восстановлено: " + restored.getFileName());
        } catch (FileToolException e) {
            LOG.error("Ошибка восстановления расширения", e);
            showError(e.getMessage());
        }
    }

    /**
     * Показывает сообщение об ошибке красным цветом.
     * @param message текст сообщения
     */
    private void showError(String message) {
        statusLabel.setTextFill(Color.FIREBRICK);
        statusLabel.setText(message);
    }

    /**
     * Показывает информационное сообщение зелёным цветом.
     * @param message текст сообщения
     */
    private void showInfo(String message) {
        statusLabel.setTextFill(Color.DARKGREEN);
        statusLabel.setText(message);
    }

    /**
     * Логирует завершение приложения.
     */
    @Override
    public void stop() {
        LOG.info("Приложение завершено");
    }

    /**
     * Запускает JavaFX-приложение.
     * @param args аргументы командной строки
     */
    public static void main(String[] args) {
        launch(args);
    }
}