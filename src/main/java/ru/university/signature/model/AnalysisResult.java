package ru.university.signature.model;

import java.nio.file.Path;
import java.util.Optional;

/**
 * Результат анализа файла.
 *
 * @param path путь к проанализированному файлу
 * @param currentExtension текущее расширение из имени файла (пустая строка, если его нет)
 * @param signature найденная сигнатура или Optional.empty() для неизвестного формата
 */
public record AnalysisResult(Path path, String currentExtension, Optional<Signature> signature) {

    /**
     * Проверяет, распознан ли формат файла.
     * @return true, если сигнатура найдена
     */
    public boolean identified() {
        return signature.isPresent();
    }

    /**
     * Проверяет, совпадает ли текущее расширение с определённым форматом.
     * @return true, если расширение уже корректно
     */
    public boolean extensionCorrect() {
        return signature.map(s -> s.extension().equalsIgnoreCase(currentExtension)).orElse(false);
    }
}