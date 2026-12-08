package ru.university.signature.service;

/**
 * Проверяемое исключение при анализе или восстановлении файла.
 */
public class FileToolException extends Exception {

    /**
     * Создаёт исключение с сообщением для пользователя.
     * @param message описание проблемы
     */
    public FileToolException(String message) {
        super(message);
    }

    /**
     * Создаёт исключение с сообщением и исходной причиной.
     * @param message описание проблемы
     * @param cause исходное исключение
     */
    public FileToolException(String message, Throwable cause) {
        super(message, cause);
    }
}