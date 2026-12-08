package ru.university.signature.repository;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.university.signature.model.Signature;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Репозиторий сигнатур: загружает базу из JSON-ресурса и хранит её в памяти.
 */
public class SignatureRepository {

    private static final Logger LOG = LogManager.getLogger(SignatureRepository.class);
    private static final String DEFAULT_RESOURCE = "/signatures.json";

    private final List<Signature> signatures;

    /**
     * Загружает базу сигнатур из стандартного ресурса /signatures.json.
     * @throws IOException если ресурс не найден, пуст или повреждён
     */
    public SignatureRepository() throws IOException {
        this(DEFAULT_RESOURCE);
    }

    /**
     * Загружает базу сигнатур из указанного ресурса classpath.
     * @param resourcePath путь к JSON-ресурсу
     * @throws IOException если ресурс не найден, пуст или повреждён
     */
    public SignatureRepository(String resourcePath) throws IOException {
        Signature[] loaded = load(resourcePath);
        validateAll(loaded);
        signatures = List.of(loaded);
        LOG.info("База сигнатур загружена: {} записей", signatures.size());
    }

    /**
     * Возвращает все сигнатуры в порядке проверки.
     * @return неизменяемый список сигнатур
     */
    public List<Signature> getAll() {
        return signatures;
    }

    /**
     * Читает и разбирает JSON-массив сигнатур.
     * @param resourcePath путь к JSON-ресурсу
     * @return массив загруженных сигнатур
     * @throws IOException если ресурс отсутствует или JSON некорректен
     */
    private Signature[] load(String resourcePath) throws IOException {
        try (InputStream input = openResource(resourcePath);
             Reader reader = new InputStreamReader(input, StandardCharsets.UTF_8)) {
            Signature[] loaded = new Gson().fromJson(reader, Signature[].class);
            if (loaded == null || loaded.length == 0) {
                throw new IOException("База сигнатур пуста: " + resourcePath);
            }
            return loaded;
        } catch (JsonParseException e) {
            throw new IOException("Некорректный JSON в базе сигнатур: " + resourcePath, e);
        }
    }

    /**
     * Открывает поток JSON-ресурса.
     * @param resourcePath путь к ресурсу
     * @return поток ресурса
     * @throws IOException если ресурс не найден
     */
    private InputStream openResource(String resourcePath) throws IOException {
        InputStream input = SignatureRepository.class.getResourceAsStream(resourcePath);
        if (input == null) {
            throw new IOException("Ресурс не найден: " + resourcePath);
        }
        return input;
    }

    /**
     * Проверяет корректность всех загруженных записей.
     * @param loaded массив сигнатур
     * @throws IOException если хотя бы одна запись некорректна
     */
    private void validateAll(Signature[] loaded) throws IOException {
        for (Signature signature : loaded) {
            validate(signature);
        }
    }

    /**
     * Проверяет обязательные поля и формат байтов одной сигнатуры.
     * @param signature проверяемая сигнатура
     * @throws IOException если поля пусты или байты заданы неверно
     */
    private void validate(Signature signature) throws IOException {
        if (signature == null || signature.extension() == null || signature.extension().isBlank()
                || signature.description() == null || signature.magic() == null
                || signature.magic().length == 0 || signature.offset() < 0) {
            throw new IOException("Некорректная запись сигнатуры в базе");
        }
        for (String hex : signature.magic()) {
            if (!Signature.WILDCARD.equals(hex) && !hex.matches("[0-9A-Fa-f]{2}")) {
                throw new IOException("Некорректный байт сигнатуры: " + hex);
            }
        }
    }
}