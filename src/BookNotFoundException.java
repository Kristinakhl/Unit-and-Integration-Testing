/**
 * Кастомное проверяемое исключение.
 * Применяется в случаях, когда книга не найдена по критерию поиска.
 */
public class BookNotFoundException extends Exception {
    public BookNotFoundException(String message) {
        super(message);
    }
}