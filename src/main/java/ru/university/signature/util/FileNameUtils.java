package ru.university.signature.util;

import java.util.Locale;

/**
 * Утилиты для работы с расширениями в именах файлов.
 */
public final class FileNameUtils {

    /** Закрытый конструктор утилитного класса. */
    private FileNameUtils() {
    }

    /**
     * Извлекает расширение из имени файла в нижнем регистре.
     * @param fileName имя файла
     * @return расширение без точки или пустая строка, если расширения нет
     */
    public static String getExtension(String fileName) {
        int dot = fileName.lastIndexOf('.');
        if (dot <= 0 || dot == fileName.length() - 1) {
            return "";
        }
        return fileName.substring(dot + 1).toLowerCase(Locale.ROOT);
    }

    /**
     * Удаляет расширение из имени файла.
     * @param fileName имя файла
     * @return имя без расширения
     */
    public static String removeExtension(String fileName) {
        int dot = fileName.lastIndexOf('.');
        return dot > 0 ? fileName.substring(0, dot) : fileName;
    }

    /**
     * Заменяет расширение в имени файла.
     * @param fileName имя файла
     * @param newExtension новое расширение без точки
     * @return имя файла с новым расширением
     */
    public static String replaceExtension(String fileName, String newExtension) {
        return removeExtension(fileName) + "." + newExtension;
    }
}