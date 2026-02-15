import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Хранилище книг и операции над ними.
 * Демонстрирует:
 * - Логирование событий (INFO, WARNING, SEVERE, CONFIG, FINE/FINEST)
 * - Генерацию и обработку собственных исключений
 * - Поиск по точному названию, части названия и автору
 * - Проверку дубликатов и удаление
 */
public class Library {
    private static final Logger logger = Logger.getLogger(Library.class.getName());
    private final List<Book> books = new ArrayList<>();

    public Library() {
        // CONFIG: сообщение о конфигурации/инициализации
        logger.config("Инициализация библиотеки завершена.");
    }

    /**
     * Добавляет книгу в библиотеку.
     * - Логирует успешное добавление на уровне INFO.
     * - Проверяет на дубликат (equals/hashCode реализованы в Book).
     * - В случае дубликата генерирует DuplicateBookException и пишет WARNING.
     */
    public void addBook(Book book) throws DuplicateBookException {
        Objects.requireNonNull(book, "Книга не может быть null.");

        if (books.contains(book)) {
            String msg = "Книга уже существует: " + book;
            logger.log(Level.WARNING, msg);
            throw new DuplicateBookException(msg);
        }

        books.add(book);
        logger.log(Level.INFO, "Добавлена книга: {0}", book.toString());
        logger.fine(() -> "Текущее количество книг: " + books.size());
    }

    /**
     * Поиск по точному названию (без учёта регистра).
     * @throws BookNotFoundException если книга не найдена
     */
    public Book findByExactTitle(String title) throws BookNotFoundException {
        Objects.requireNonNull(title, "Название не может быть null.");

        for (Book b : books) {
            if (b.getTitle().equalsIgnoreCase(title)) {
                logger.log(Level.INFO, "Успешный поиск по точному названию: {0}", b.toString());
                return b;
            }
        }

        String msg = "Книга с точным названием \"" + title + "\" не найдена.";
        logger.log(Level.WARNING, msg);
        throw new BookNotFoundException(msg);
    }

    /**
     * Поиск по части названия (contains, без учёта регистра).
     * Возвращает список подходящих книг. Если пусто --- генерирует исключение.
     */
    public List<Book> findByTitlePart(String part) throws BookNotFoundException {
        Objects.requireNonNull(part, "Часть названия не может быть null.");

        String q = part.toLowerCase();
        List<Book> result = new ArrayList<>();

        for (Book b : books) {
            if (b.getTitle().toLowerCase().contains(q)) {
                result.add(b);
            }
        }

        if (result.isEmpty()) {
            String msg = "По части названия \"" + part + "\" книги не найдены.";
            logger.log(Level.WARNING, msg);
            throw new BookNotFoundException(msg);
        }

        logger.log(Level.INFO, "Поиск по части названия дал {0} результат(ов).", result.size());
        logger.finest(() -> "Найденные книги: " + result);
        return result;
    }

    /**
     * Поиск по автору (без учёта регистра).
     * Возвращает список книг. Если пусто --- генерирует исключение.
     */
    public List<Book> findByAuthor(String author) throws BookNotFoundException {
        Objects.requireNonNull(author, "Автор не может быть null.");

        String a = author.toLowerCase();
        List<Book> result = new ArrayList<>();

        for (Book b : books) {
            if (b.getAuthor().toLowerCase().contains(a)) {
                result.add(b);
            }
        }

        if (result.isEmpty()) {
            String msg = "По автору \"" + author + "\" книги не найдены.";
            logger.log(Level.WARNING, msg);
            throw new BookNotFoundException(msg);
        }

        logger.log(Level.INFO, "Поиск по автору дал {0} результат(ов).", result.size());
        logger.finest(() -> "Найденные книги: " + result);
        return result;
    }

    /**
     * Удаляет книгу. Если такой книги нет --- генерирует BookNotFoundException.
     * Логирование:
     * - INFO при успешном удалении
     * - WARNING, если не найдена
     */
    public void remove(Book book) throws BookNotFoundException {
        Objects.requireNonNull(book, "Книга не может быть null.");

        boolean removed = books.remove(book);
        if (removed) {
            logger.log(Level.INFO, "Удалена книга: {0}", book.toString());
            logger.fine(() -> "Текущее количество книг: " + books.size());
        } else {
            String msg = "Удаление не выполнено: книга не найдена --- " + book;
            logger.log(Level.WARNING, msg);
            throw new BookNotFoundException(msg);
        }
    }

    /**
     * Возвращает копию текущего каталога.
     * Полезно для вывода списка, не раскрывая внутреннюю коллекцию.
     */
    public List<Book> listAll() {
        logger.fine("Запрошен список всех книг.");
        return new ArrayList<>(books);
    }

    /**
     * Возвращает количество книг в библиотеке
     */
    public int getBookCount() {
        return books.size();
    }
}