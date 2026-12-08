package ru.university.signature.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.university.signature.model.AnalysisResult;
import ru.university.signature.model.Signature;
import ru.university.signature.repository.SignatureRepository;
import ru.university.signature.util.FileNameUtils;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.AccessDeniedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

/**
 * Анализатор файлов: определяет формат по сигнатуре в первых 64 КБ содержимого.
 */
public class FileAnalyzer {

    private static final Logger LOG = LogManager.getLogger(FileAnalyzer.class);
    private static final int HEADER_SIZE = 65_536;

    private final SignatureRepository repository;

    /**
     * Создаёт анализатор с заданной базой сигнатур.
     * @param repository репозиторий сигнатур
     */
    public FileAnalyzer(SignatureRepository repository) {
        this.repository = repository;
    }

    /**
     * Определяет формат файла по его содержимому.
     * @param path путь к файлу
     * @return результат анализа с найденной сигнатурой или без неё
     * @throws FileToolException если файл не существует, пуст или недоступен для чтения
     */
    public AnalysisResult analyze(Path path) throws FileToolException {
        byte[] header = readHeader(path);
        Optional<Signature> signature = repository.getAll().stream()
                .filter(candidate -> candidate.matches(header))
                .findFirst();
        String extension = FileNameUtils.getExtension(path.getFileName().toString());
        AnalysisResult result = new AnalysisResult(path, extension, signature);
        logResult(result);
        return result;
    }

    /**
     * Читает начальные байты файла.
     * @param path путь к файлу
     * @return массив прочитанных байтов (не более 64 КБ)
     * @throws FileToolException если файл пуст или чтение не удалось
     */
    private byte[] readHeader(Path path) throws FileToolException {
        validatePath(path);
        try (InputStream input = Files.newInputStream(path)) {
            byte[] header = input.readNBytes(HEADER_SIZE);
            if (header.length == 0) {
                throw new FileToolException("Файл пуст: " + path.getFileName());
            }
            return header;
        } catch (AccessDeniedException e) {
            throw new FileToolException("Нет прав доступа к файлу: " + path.getFileName(), e);
        } catch (IOException e) {
            throw new FileToolException("Не удалось прочитать файл: " + path.getFileName(), e);
        }
    }

    /**
     * Проверяет существование пути, тип и доступность файла.
     * @param path путь к файлу
     * @throws FileToolException если путь не существует, не является файлом или не читается
     */
    private void validatePath(Path path) throws FileToolException {
        if (path == null || Files.notExists(path)) {
            throw new FileToolException("Файл не существует: " + path);
        }
        if (!Files.isRegularFile(path)) {
            throw new FileToolException("Указанный путь не является файлом: " + path);
        }
        if (!Files.isReadable(path)) {
            throw new FileToolException("Нет прав на чтение файла: " + path);
        }
    }

    /**
     * Записывает итог анализа в журнал.
     * @param result результат анализа файла
     */
    private void logResult(AnalysisResult result) {
        result.signature().ifPresentOrElse(
                s -> LOG.info("Файл {}: определён формат {} ({})", result.path().getFileName(), s.extension(), s.description()),
                () -> LOG.warn("Файл {}: сигнатура не найдена", result.path().getFileName()));
    }
}