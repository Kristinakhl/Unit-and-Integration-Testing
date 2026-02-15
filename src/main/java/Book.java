import java.util.Objects;

/**
 * Модель домена: книга.
 * Хранит название и автора. Имеет toString() для удобного логирования и вывода.
 */
public class Book {
    private final String title;
    private final String author;

    /**
     * Конструктор с проверками на пустые значения.
     * Исключения выбрасываются как IllegalArgumentException --- это unchecked ошибки валидации.
     */
    public Book(String title, String author) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Название книги не может быть пустым.");
        }
        if (author == null || author.isBlank()) {
            throw new IllegalArgumentException("Автор книги не может быть пустым.");
        }

        this.title = title.trim();
        this.author = author.trim();
    }

    public String getTitle() { return title; }
    public String getAuthor() { return author; }

    /**
     * toString() облегчает читаемый вывод. Полезно и в логировании, и в консоли.
     */
    @Override
    public String toString() {
        return String.format("\"%s\" (%s)", title, author);
    }

    /**
     * Равенство --- по названию и автору. Это пригодится при проверке на дубликаты.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Book)) return false;
        Book other = (Book) o;
        return title.equalsIgnoreCase(other.title) &&
                author.equalsIgnoreCase(other.author);
    }

    @Override
    public int hashCode() {
        return Objects.hash(title.toLowerCase(), author.toLowerCase());
    }
}