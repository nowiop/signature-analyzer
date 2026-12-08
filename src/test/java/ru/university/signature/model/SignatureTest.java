package ru.university.signature.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Модульные тесты сравнения сигнатуры с заголовком файла.
 */
class SignatureTest {

    /** Проверяет точное совпадение байтов PNG. */
    @Test
    @DisplayName("PNG: точное совпадение байтов")
    void matchesExactPngBytes() {
        Signature png = new Signature("png", "Изображение PNG", 0,
                new String[]{"89", "50", "4E", "47"}, null);
        assertTrue(png.matches(bytes(0x89, 0x50, 0x4E, 0x47, 0x0D)));
    }

    /** Проверяет отказ при несовпадении хотя бы одного байта. */
    @Test
    @DisplayName("PNG: несовпадение байта отклоняется")
    void rejectsWrongByte() {
        Signature png = new Signature("png", "Изображение PNG", 0,
                new String[]{"89", "50", "4E", "47"}, null);
        assertFalse(png.matches(bytes(0x89, 0x50, 0x00, 0x47)));
    }

    /** Проверяет шаблон «??» на обеих версиях GIF. */
    @Test
    @DisplayName("GIF: шаблон «??» покрывает 87a и 89a")
    void matchesWildcardGif() {
        Signature gif = new Signature("gif", "Изображение GIF", 0,
                new String[]{"47", "49", "46", "38", "??", "61"}, null);
        assertTrue(gif.matches("GIF87a".getBytes(StandardCharsets.US_ASCII)));
        assertTrue(gif.matches("GIF89a".getBytes(StandardCharsets.US_ASCII)));
    }

    /** Проверяет учёт смещения при поиске сигнатуры MP4. */
    @Test
    @DisplayName("MP4: сигнатура ищется со смещения 4")
    void matchesMp4WithOffset() {
        Signature mp4 = new Signature("mp4", "Видео MP4", 4,
                new String[]{"66", "74", "79", "70"}, null);
        assertTrue(mp4.matches(bytes(0, 0, 0, 0x20, 0x66, 0x74, 0x79, 0x70)));
    }

    /** Проверяет обязательность текстового маркера для DOCX. */
    @Test
    @DisplayName("DOCX: маркер word/ обязателен")
    void requiresDocxMarker() {
        Signature docx = new Signature("docx", "Документ Word", 0,
                new String[]{"50", "4B", "03", "04"}, "word/");
        assertTrue(docx.matches(bytes(0x50, 0x4B, 0x03, 0x04, 'w', 'o', 'r', 'd', '/')));
        assertFalse(docx.matches(bytes(0x50, 0x4B, 0x03, 0x04, 0, 0, 0, 0)));
    }

    /** Проверяет безопасный отказ при заголовке короче сигнатуры. */
    @Test
    @DisplayName("Короткий заголовок не приводит к ошибке")
    void rejectsShortHeader() {
        Signature png = new Signature("png", "Изображение PNG", 0,
                new String[]{"89", "50", "4E", "47"}, null);
        assertFalse(png.matches(bytes(0x89, 0x50)));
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