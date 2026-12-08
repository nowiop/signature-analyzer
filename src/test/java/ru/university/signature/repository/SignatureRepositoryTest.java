package ru.university.signature.repository;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.university.signature.model.Signature;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Модульные тесты загрузки базы сигнатур из JSON-ресурса.
 */
class SignatureRepositoryTest {

    /**
     * Проверяет, что база содержит не менее 20 различных форматов.
     * @throws IOException если база сигнатур не загрузилась
     */
    @Test
    @DisplayName("База содержит не менее 20 форматов")
    void containsAtLeastTwentyFormats() throws IOException {
        SignatureRepository repository = new SignatureRepository();
        long count = repository.getAll().stream().map(Signature::extension).distinct().count();
        assertTrue(count >= 20);
    }

    /**
     * Проверяет наличие всех обязательных форматов из задания.
     * @throws IOException если база сигнатур не загрузилась
     */
    @Test
    @DisplayName("Все обязательные форматы присутствуют")
    void containsRequiredFormats() throws IOException {
        SignatureRepository repository = new SignatureRepository();
        List<String> extensions = repository.getAll().stream().map(Signature::extension).toList();
        assertTrue(extensions.containsAll(
                List.of("png", "jpg", "gif", "pdf", "zip", "rar", "7z", "exe", "elf", "mp3", "mp4", "docx", "xlsx")));
    }

    /** Проверяет понятную ошибку при отсутствии ресурса. */
    @Test
    @DisplayName("Отсутствующий ресурс вызывает IOException")
    void throwsOnMissingResource() {
        assertThrows(IOException.class, () -> new SignatureRepository("/absent.json"));
    }
}