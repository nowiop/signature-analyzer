package ru.university.signature.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.university.signature.model.Signature;
import ru.university.signature.util.FileNameUtils;

import java.io.IOException;
import java.nio.file.AccessDeniedException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Восстановитель расширения: переименовывает файл в соответствии с определённым форматом.
 */
public class FileRestorer {

    private static final Logger LOG = LogManager.getLogger(FileRestorer.class);

    /**
     * Восстанавливает расширение файла переименованием.
     * @param source исходный файл
     * @param signature определённая сигнатура формата
     * @return путь к файлу с корректным расширением
     * @throws FileToolException если файл недоступен или переименование запрещено
     */
    public Path restore(Path source, Signature signature) throws FileToolException {
        validate(source, signature);
        String targetName = FileNameUtils.replaceExtension(source.getFileName().toString(), signature.extension());
        if (targetName.equalsIgnoreCase(source.getFileName().toString())) {
            LOG.info("Расширение файла {} уже корректно", source.getFileName());
            return source;
        }
        Path target = uniqueTarget(source.resolveSibling(targetName), signature.extension());
        return move(source, target);
    }

    /**
     * Проверяет возможность восстановления.
     * @param source исходный файл
     * @param signature сигнатура формата
     * @throws FileToolException если сигнатура не задана или файл не существует
     */
    private void validate(Path source, Signature signature) throws FileToolException {
        if (signature == null) {
            throw new FileToolException("Формат не определён, восстановление невозможно");
        }
        if (source == null || Files.notExists(source) || !Files.isRegularFile(source)) {
            throw new FileToolException("Файл не существует: " + source);
        }
    }

    /**
     * Подбирает свободное имя, добавляя числовой суффикс при конфликте.
     * @param target желаемый путь
     * @param extension новое расширение
     * @return свободный путь для переименования
     */
    private Path uniqueTarget(Path target, String extension) {
        Path candidate = target;
        String base = FileNameUtils.removeExtension(target.getFileName().toString());
        int index = 1;
        while (Files.exists(candidate)) {
            candidate = target.resolveSibling(base + "_" + index + "." + extension);
            index++;
        }
        return candidate;
    }

    /**
     * Переименовывает файл.
     * @param source исходный путь
     * @param target целевой путь
     * @return путь переименованного файла
     * @throws FileToolException если переименование не удалось
     */
    private Path move(Path source, Path target) throws FileToolException {
        try {
            Path moved = Files.move(source, target);
            LOG.info("Файл переименован: {} -> {}", source.getFileName(), moved.getFileName());
            return moved;
        } catch (AccessDeniedException e) {
            throw new FileToolException("Нет прав на переименование файла: " + source.getFileName(), e);
        } catch (IOException e) {
            throw new FileToolException("Не удалось переименовать файл: " + e.getMessage(), e);
        }
    }
}