import java.io.IOException;
import java.util.logging.*;

/**
 * Централизованная конфигурация логирования для всего приложения.
 * - Отключает родительские обработчики, чтобы избежать дублирования.
 * - Добавляет ConsoleHandler и FileHandler (library.log).
 * - Устанавливает единый формат и уровень логирования.
 */
public final class LoggerConfig {
    private LoggerConfig() {}

    /**
     * Настраивает указанный логгер. Вызывать один раз при старте приложения.
     */
    public static void setup(Logger logger) throws IOException {
        // Чтобы не печатать логи дважды через родительский (root) логгер
        logger.setUseParentHandlers(false);

        // Форматтер: простой читаемый вид
        Formatter formatter = new SimpleFormatter();

        // Консольный обработчик
        ConsoleHandler consoleHandler = new ConsoleHandler();
        consoleHandler.setLevel(Level.ALL);
        consoleHandler.setFormatter(formatter);

        // Файловый обработчик: дописываем в конец файла
        FileHandler fileHandler = new FileHandler("library.log", true);
        fileHandler.setLevel(Level.ALL);
        fileHandler.setFormatter(formatter);

        // Уровень логгера --- максимально подробный, для учебных целей
        logger.setLevel(Level.ALL);

        // Добавляем обработчики
        logger.addHandler(consoleHandler);
        logger.addHandler(fileHandler);
    }
}