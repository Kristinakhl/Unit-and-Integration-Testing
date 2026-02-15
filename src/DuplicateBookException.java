/**
 * Кастомное проверяемое исключение.
 * Генерируется при попытке добавить книгу, которая уже есть в библиотеке.
 */
public class DuplicateBookException extends Exception {
    public DuplicateBookException(String message) {
        super(message);
    }
}