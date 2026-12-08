package ru.university.signature.model;

import java.nio.charset.StandardCharsets;

/**
 * Сигнатура («магическое число») формата файла.
 *
 * @param extension каноническое расширение формата (например, "png")
 * @param description человекочитаемое описание типа файла
 * @param offset смещение сигнатуры от начала файла в байтах
 * @param magic массив байтов в шестнадцатеричном виде; "??" означает любой байт
 * @param marker дополнительный текстовый маркер внутри файла (может быть null)
 */
public record Signature(String extension, String description, int offset, String[] magic, String marker) {

    /** Обозначение произвольного байта в массиве сигнатуры. */
    public static final String WILDCARD = "??";

    /**
     * Проверяет, соответствует ли заголовок файла данной сигнатуре.
     * @param header начальные байты файла
     * @return true, если совпали и байты сигнатуры, и текстовый маркер
     */
    public boolean matches(byte[] header) {
        return matchesMagic(header) && matchesMarker(header);
    }

    /**
     * Сравнивает байты сигнатуры с байтами заголовка с учётом смещения.
     * @param header начальные байты файла
     * @return true, если все байты совпали
     */
    private boolean matchesMagic(byte[] header) {
        if (header.length < offset + magic.length) {
            return false;
        }
        for (int i = 0; i < magic.length; i++) {
            if (!byteMatches(magic[i], header[offset + i])) {
                return false;
            }
        }
        return true;
    }

    /**
     * Сравнивает один байт сигнатуры с байтом файла.
     * @param hex ожидаемый байт в hex или шаблон "??"
     * @param actual фактический байт файла
     * @return true, если байт совпал или задан шаблон
     */
    private boolean byteMatches(String hex, byte actual) {
        return WILDCARD.equals(hex) || (byte) Integer.parseInt(hex, 16) == actual;
    }

    /**
     * Проверяет наличие текстового маркера в заголовке файла.
     * @param header начальные байты файла
     * @return true, если маркер не задан или найден в заголовке
     */
    private boolean matchesMarker(byte[] header) {
        return marker == null || new String(header, StandardCharsets.ISO_8859_1).contains(marker);
    }
}