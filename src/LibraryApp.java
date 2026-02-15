import java.io.IOException;
import java.util.List;
import java.util.Scanner;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Точка входа в приложение.
 * - Настраивает логгер через LoggerConfig
 * - Регистрирует shutdown hook для фиксации завершения
 * - Демонстрирует работу с исключениями и логированием через простое консольное меню
 */
public class LibraryApp {
    private static final Logger logger = Logger.getLogger(LibraryApp.class.getName());

    public static void main(String[] args) {
        try {
            // Централизованная настройка логирования
            LoggerConfig.setup(logger);

            // Shutdown hook: фиксируем окончание работы (гарантированная запись финального сообщения)
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                logger.info("Программа завершена. Логи сохранены (shutdown hook).");
            }));

            logger.info("Старт приложения LibraryApp.");

            // Инициализация библиотеки и начальных данных
            Library library = new Library();
            initializeSampleData(library);

            // Запуск интерактивного меню
            runConsoleMenu(library);

        } catch (IOException e) {
            logger.log(Level.SEVERE, "Ошибка конфигурации логирования: {0}", e.getMessage());
        } catch (SecurityException e) {
            logger.log(Level.SEVERE, "Ограничение безопасности при работе с логами: {0}", e.getMessage());
        } catch (Exception e) {
            // Финальная сетка безопасности для прочих непросмотренных ошибок
            logger.log(Level.SEVERE, "Необработанная ошибка приложения: {0}", e.getMessage());
        } finally {
            logger.info("Выход из main().");
        }
    }

    /**
     * Инициализация библиотеки начальными данными
     */
    private static void initializeSampleData(Library library) {
        try {
            library.addBook(new Book("1984", "George Orwell"));
            library.addBook(new Book("Brave New World", "Aldous Huxley"));
            library.addBook(new Book("Fahrenheit 451", "Ray Bradbury"));
            library.addBook(new Book("Мастер и Маргарита", "Михаил Булгаков"));
            library.addBook(new Book("Преступление и наказание", "Федор Достоевский"));

            // Демонстрация дубликата - закомментировано чтобы не прерывать инициализацию
            // library.addBook(new Book("1984", "George Orwell"));

        } catch (DuplicateBookException e) {
            logger.log(Level.WARNING, "Дубликат при инициализации: {0}", e.getMessage());
        } catch (IllegalArgumentException e) {
            logger.log(Level.SEVERE, "Ошибка валидации при инициализации: {0}", e.getMessage());
        }
    }

    /**
     * Консольное меню для взаимодействия:
     * - Добавить книгу
     * - Найти по точному названию
     * - Найти по части названия
     * - Найти по автору
     * - Удалить книгу
     * - Показать все книги
     * - Выход
     *
     * В каждом кейсе демонстрируется корректная обработка исключений и логирование.
     */
    private static void runConsoleMenu(Library library) {
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            System.out.println("\n=== МЕНЮ БИБЛИОТЕКИ ===");
            System.out.println("1. Добавить книгу");
            System.out.println("2. Найти книгу по точному названию");
            System.out.println("3. Найти книги по части названия");
            System.out.println("4. Найти книги по автору");
            System.out.println("5. Удалить книгу");
            System.out.println("6. Показать все книги");
            System.out.println("7. Статистика");
            System.out.println("0. Выход");
            System.out.print("Выберите пункт: ");

            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1":
                        addBookInteractive(library, scanner);
                        break;
                    case "2":
                        searchByExactTitleInteractive(library, scanner);
                        break;
                    case "3":
                        searchByTitlePartInteractive(library, scanner);
                        break;
                    case "4":
                        searchByAuthorInteractive(library, scanner);
                        break;
                    case "5":
                        removeBookInteractive(library, scanner);
                        break;
                    case "6":
                        showAllBooks(library);
                        break;
                    case "7":
                        showStatistics(library);
                        break;
                    case "0":
                        running = false;
                        System.out.println("Выход...");
                        logger.info("Пользователь выбрал выход из программы.");
                        break;
                    default:
                        System.out.println("Некорректный пункт меню.");
                        logger.log(Level.FINE, "Некорректный ввод: {0}", choice);
                }
            } catch (Exception e) {
                // Защитный catch для нетипичных ситуаций в обработке меню
                System.out.println("Произошла ошибка: " + e.getMessage());
                logger.log(Level.SEVERE, "Ошибка в обработке меню: {0}", e.getMessage());
            }
        }

        scanner.close();
    }

    private static void addBookInteractive(Library library, Scanner scanner) {
        System.out.print("Введите название: ");
        String title = scanner.nextLine();
        System.out.print("Введите автора: ");
        String author = scanner.nextLine();

        try {
            library.addBook(new Book(title, author));
            System.out.println("Книга успешно добавлена!");
        } catch (DuplicateBookException e) {
            System.out.println("Ошибка: " + e.getMessage());
            logger.log(Level.WARNING, "Попытка добавить дубликат: {0}", e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка валидации: " + e.getMessage());
            logger.log(Level.SEVERE, "Ошибка валидации при добавлении: {0}", e.getMessage());
        }
    }

    private static void searchByExactTitleInteractive(Library library, Scanner scanner) {
        System.out.print("Введите точное название: ");
        String exactTitle = scanner.nextLine();

        try {
            Book found = library.findByExactTitle(exactTitle);
            System.out.println("Найдена книга: " + found);
        } catch (BookNotFoundException e) {
            System.out.println("Книга не найдена: " + e.getMessage());
            logger.log(Level.WARNING, "Неуспешный точный поиск: {0}", e.getMessage());
        }
    }

    private static void searchByTitlePartInteractive(Library library, Scanner scanner) {
        System.out.print("Введите часть названия: ");
        String part = scanner.nextLine();

        try {
            List<Book> byPart = library.findByTitlePart(part);
            System.out.println("Найдено книг: " + byPart.size());
            byPart.forEach(b -> System.out.println(" - " + b));
        } catch (BookNotFoundException e) {
            System.out.println("Книги не найдены: " + e.getMessage());
            logger.log(Level.WARNING, "Неуспешный поиск по части названия: {0}", e.getMessage());
        }
    }

    private static void searchByAuthorInteractive(Library library, Scanner scanner) {
        System.out.print("Введите автора: ");
        String author = scanner.nextLine();

        try {
            List<Book> byAuthor = library.findByAuthor(author);
            System.out.println("Найдено книг: " + byAuthor.size());
            byAuthor.forEach(b -> System.out.println(" - " + b));
        } catch (BookNotFoundException e) {
            System.out.println("Книги не найдены: " + e.getMessage());
            logger.log(Level.WARNING, "Неуспешный поиск по автору: {0}", e.getMessage());
        }
    }

    private static void removeBookInteractive(Library library, Scanner scanner) {
        System.out.print("Введите точное название для удаления: ");
        String delTitle = scanner.nextLine();

        try {
            Book toRemove = library.findByExactTitle(delTitle);
            library.remove(toRemove);
            System.out.println("Книга успешно удалена!");
        } catch (BookNotFoundException e) {
            System.out.println("Удаление невозможно: " + e.getMessage());
            logger.log(Level.WARNING, "Удаление не выполнено: {0}", e.getMessage());
        }
    }

    private static void showAllBooks(Library library) {
        List<Book> all = library.listAll();
        if (all.isEmpty()) {
            System.out.println("Библиотека пуста.");
        } else {
            System.out.println("Список всех книг (" + all.size() + "):");
            all.forEach(b -> System.out.println(" - " + b));
        }
    }

    private static void showStatistics(Library library) {
        System.out.println("Статистика библиотеки:");
        System.out.println("Количество книг: " + library.getBookCount());
    }
}