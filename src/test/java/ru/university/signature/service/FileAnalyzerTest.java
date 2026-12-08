package ru.university.signature.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ru.university.signature.model.AnalysisResult;
import ru.university.signature.repository.SignatureRepository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Модульные тесты определения формата файла по содержимому.
 */
class FileAnalyzerTest {

    /** Временная папка, автоматически удаляемая после тестов. */
    @TempDir
    Path tempDir;

    private FileAnalyzer analyzer;

    /**
     * Создаёт анализатор с реальной базой сигнатур перед каждым тестом.
     * @throws IOException если база сигнатур не загрузилась
     */
    @BeforeEach
    void setUp() throws IOException {
        analyzer = new FileAnalyzer(new SignatureRepository());
    }

    /**
     * Проверяет распознавание PNG.
     * @throws IOException если временный файл не создан
     * @throws FileToolException если анализ завершился ошибкой
     */
    @Test
    @DisplayName("PNG определяется по сигнатуре")
    void detectsPng() throws IOException, FileToolException {
        Path file = file("image.bin", bytes(0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A));
        assertEquals("png", analyzer.analyze(file).signature().orElseThrow().extension());
    }

    /**
     * Проверяет отличение DOCX от обычного ZIP по маркеру.
     * @throws IOException если временный файл не создан
     * @throws FileToolException если анализ завершился ошибкой
     */
    @Test
    @DisplayName("DOCX определяется по маркеру word/")
    void detectsDocxByMarker() throws IOException, FileToolException {
        Path file = file("document.bin", zipWith("word/document.xml"));
        assertEquals("docx", analyzer.analyze(file).signature().orElseThrow().extension());
    }

    /**
     * Проверяет отличение XLSX от обычного ZIP по маркеру.
     * @throws IOException если временный файл не создан
     * @throws FileToolException если анализ завершился ошибкой
     */
    @Test
    @DisplayName("XLSX определяется по маркеру xl/")
    void detectsXlsxByMarker() throws IOException, FileToolException {
        Path file = file("book.bin", zipWith("xl/workbook.xml"));
        assertEquals("xlsx", analyzer.analyze(file).signature().orElseThrow().extension());
    }

    /**
     * Проверяет распознавание обычного ZIP без офисных маркеров.
     * @throws IOException если временный файл не создан
     * @throws FileToolException если анализ завершился ошибкой
     */
    @Test
    @DisplayName("Обычный ZIP определяется как zip")
    void detectsPlainZip() throws IOException, FileToolException {
        Path file = file("archive.bin", zipWith("data.txt"));
        assertEquals("zip", analyzer.analyze(file).signature().orElseThrow().extension());
    }

    /**
     * Проверяет поиск сигнатуры MP4 со смещением 4.
     * @throws IOException если временный файл не создан
     * @throws FileToolException если анализ завершился ошибкой
     */
    @Test
    @DisplayName("MP4 определяется по ftyp со смещения 4")
    void detectsMp4AtOffset() throws IOException, FileToolException {
        Path file = file("video.bin", bytes(0, 0, 0, 0x20, 0x66, 0x74, 0x79, 0x70, 0x69, 0x73, 0x6F, 0x6D));
        assertEquals("mp4", analyzer.analyze(file).signature().orElseThrow().extension());
    }

    /**
     * Проверяет распознавание обеих версий GIF.
     * @throws IOException если временный файл не создан
     * @throws FileToolException если анализ завершился ошибкой
     */
    @Test
    @DisplayName("GIF87a и GIF89a определяются одинаково")
    void detectsGifBothVersions() throws IOException, FileToolException {
        Path a = file("a.bin", "GIF87a".getBytes(StandardCharsets.US_ASCII));
        Path b = file("b.bin", "GIF89a".getBytes(StandardCharsets.US_ASCII));
        assertEquals("gif", analyzer.analyze(a).signature().orElseThrow().extension());
        assertEquals("gif", analyzer.analyze(b).signature().orElseThrow().extension());
    }

    /**
     * Проверяет корректный результат для неизвестного формата.
     * @throws IOException если временный файл не создан
     * @throws FileToolException если анализ завершился ошибкой
     */
    @Test
    @DisplayName("Неизвестный формат даёт пустой результат")
    void unknownFormatGivesEmptyResult() throws IOException, FileToolException {
        Path file = file("text.bin", "Just plain text".getBytes(StandardCharsets.US_ASCII));
        assertFalse(analyzer.analyze(file).identified());
    }

    /**
     * Проверяет извлечение текущего расширения из имени файла.
     * @throws IOException если временный файл не создан
     * @throws FileToolException если анализ завершился ошибкой
     */
    @Test
    @DisplayName("Текущее расширение читается из имени")
    void readsCurrentExtension() throws IOException, FileToolException {
        Path file = file("photo.dat", bytes(0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A));
        AnalysisResult result = analyzer.analyze(file);
        assertEquals("dat", result.currentExtension());
        assertFalse(result.extensionCorrect());
    }

    /**
     * Проверяет ошибку при анализе пустого файла.
     * @throws IOException если временный файл не создан
     */
    @Test
    @DisplayName("Пустой файл вызывает FileToolException")
    void emptyFileThrows() throws IOException {
        Path file = file("empty.bin", new byte[0]);
        assertThrows(FileToolException.class, () -> analyzer.analyze(file));
    }

    /** Проверяет ошибку при несуществующем пути. */
    @Test
    @DisplayName("Несуществующий путь вызывает FileToolException")
    void missingFileThrows() {
        Path missing = tempDir.resolve("missing.bin");
        assertThrows(FileToolException.class, () -> analyzer.analyze(missing));
    }

    /** Проверяет ошибку при передаче папки вместо файла. */
    @Test
    @DisplayName("Папка вместо файла вызывает FileToolException")
    void directoryThrows() {
        assertThrows(FileToolException.class, () -> analyzer.analyze(tempDir));
    }

    /**
     * Создаёт временный файл с заданным содержимым.
     * @param name имя файла
     * @param content содержимое файла
     * @return путь созданного файла
     * @throws IOException если запись не удалась
     */
    private Path file(String name, byte[] content) throws IOException {
        Path path = tempDir.resolve(name);
        Files.write(path, content);
        return path;
    }

    /**
     * Собирает заголовок ZIP-подобного файла с указанным именем записи.
     * @param entry имя записи внутри архива
     * @return байты файла
     */
    private byte[] zipWith(String entry) {
        byte[] name = entry.getBytes(StandardCharsets.US_ASCII);
        byte[] content = new byte[4 + name.length];
        content[0] = 0x50;
        content[1] = 0x4B;
        content[2] = 0x03;
        content[3] = 0x04;
        System.arraycopy(name, 0, content, 4, name.length);
        return content;
    }

    /**
     * Преобразует значения 0–255 в массив байтов.
     * @param values целые значения байтов
     * @return массив байтов
     */
    private byte[] bytes(int... values) {
        byte[] result = new byte[values.length];
        for (int i = 0; i < values.length; i++) {
            result[i] = (byte) values[i];
        }
        return result;
    }
}