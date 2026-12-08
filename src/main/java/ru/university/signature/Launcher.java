package ru.university.signature;

import ru.university.signature.ui.MainApp;

/**
 * Точка входа fat-JAR: запускает JavaFX через отдельный класс,
 * чтобы обойти проверку модулей JavaFX при запуске из classpath.
 */
public final class Launcher {

    /** Закрытый конструктор утилитного класса. */
    private Launcher() {
    }

    /**
     * Делегирует запуск главному классу приложения.
     * @param args аргументы командной строки
     */
    public static void main(String[] args) {
        MainApp.main(args);
    }
}
