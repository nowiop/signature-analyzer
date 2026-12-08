package ru.university.signature.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ru.university.signature.model.Signature;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Модульные тесты восстановления расширения файла переименованием.
 */
class FileRestorerTest {

    /** Сигнатура PNG для тестов восстановления. */
    private static final Signature PNG = new Signature("png", "Изображение PNG", 0, new String[]{"89"}, null);

    /** Временная папка, автоматически удаляемая после тестов. */
    @TempDir
    Path tempDir;

    private final FileRestorer restorer = new FileRestorer();

    /**
     * Проверяет переименование файла с неверным расширением.
     * @throws IOException если временный файл не создан
     * @throws FileToolException если восстановление завершилось ошибкой
     */
    @Test
    @DisplayName("Неверное расширение заменяется на png")
    void renamesWrongExtension() throws IOException, FileToolException {
        Path source = file("photo.bin");
        Path restored = restorer.restore(source, PNG);
        assertEquals("photo.png", restored.getFileName().toString());
        assertTrue(Files.exists(restored));
        assertFalse(Files.exists(source));
    }

    /**
     * Проверяет, что корректное расширение не меняется.
     * @throws IOException если временный файл не создан
     * @throws FileToolException если восстановление завершилось ошибкой
     */
    @Test
    @DisplayName("Корректное расширение остаётся без изменений")
    void keepsCorrectExtension() throws IOException, FileToolException {
        Path source = file("photo.png");
        assertEquals(source, restorer.restore(source, PNG));
    }

    /**
     * Проверяет подбор свободного имени при конфликте.
     * @throws IOException если временный файл не создан
     * @throws FileToolException если восстановление завершилось ошибкой
     */
    @Test
    @DisplayName("Занятое имя получает суффикс _1")
    void addsSuffixWhenTargetExists() throws IOException, FileToolException {
        Path source = file("photo.bin");
        file("photo.png");
        Path restored = restorer.restore(source, PNG);
        assertEquals("photo_1.png", restored.getFileName().toString());
    }

    /**
     * Проверяет добавление расширения файлу без расширения.
     * @throws IOException если временный файл не создан
     * @throws FileToolException если восстановление завершилось ошибкой
     */
    @Test
    @DisplayName("Файлу без расширения оно добавляется")
    void appendsExtensionWhenAbsent() throws IOException, FileToolException {
        Path source = file("README");
        assertEquals("README.png", restorer.restore(source, PNG).getFileName().toString());
    }

    /**
     * Проверяет ошибку при неопределённом формате.
     * @throws IOException если временный файл не создан
     */
    @Test
    @DisplayName("Без сигнатуры восстановление невозможно")
    void throwsOnNullSignature() throws IOException {
        Path source = file("photo.bin");
        assertThrows(FileToolException.class, () -> restorer.restore(source, null));
    }

    /** Проверяет ошибку при несуществующем файле. */
    @Test
    @DisplayName("Несуществующий файл вызывает FileToolException")
    void throwsOnMissingFile() {
        Path missing = tempDir.resolve("ghost.bin");
        assertThrows(FileToolException.class, () -> restorer.restore(missing, PNG));
    }

    /**
     * Создаёт временный файл с произвольным содержимым.
     * @param name имя файла
     * @return путь созданного файла
     * @throws IOException если запись не удалась
     */
    private Path file(String name) throws IOException {
        Path path = tempDir.resolve(name);
        Files.write(path, new byte[]{1, 2, 3});
        return path;
    }
}