import java.util.ArrayList;

public class Main {
    public static void main(String[] args) {
        Library library = new Library();
        library.addBook(new FictionBook("Капитанская дочка", "А. Пушкин", 1836));
        library.addBook(new NonFictionBook("Краткая история времени", "С. Хокинг", 1988));
        library.addBook(new FictionBook("Дубровский", "А. Пушкин", 1841));

        System.out.println("Поиск по названию");
        Book book = library.findByTitle("краткая история времени");
        if (book != null) {
            System.out.println(book);
        }

        System.out.println("\nХудожественные книги");
        for (Book item : library.findByGenre(Genre.FICTION)) {
            System.out.println(item);
        }

        System.out.println("\nВыдача и возврат");
        library.borrowBook("Дубровский");
        library.borrowBook("Дубровский");
        library.returnBook("Дубровский");
        library.returnBook("Дубровский");
        library.borrowBook("Краткая история времени");
        library.returnBook("Краткая история времени");
        library.borrowBook("Война и мир");
    }
}

enum Genre {
    FICTION, NON_FICTION
}

interface Readable {
    void read();
}

abstract class Book implements Readable {
    private String title;
    private String author;
    private int year;
    private Genre genre;
    private boolean available = true;

    public Book(String title, String author, int year, Genre genre) {
        this.title = title;
        this.author = author;
        this.year = year;
        this.genre = genre;
    }

    public String getTitle() {
        return title;
    }

    public Genre getGenre() {
        return genre;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    @Override
    public String toString() {
        return author + ", «" + title + "», " + year + " г.";
    }
}

class FictionBook extends Book {
    public FictionBook(String title, String author, int year) {
        super(title, author, year, Genre.FICTION);
    }

    @Override
    public void read() {
        System.out.println("Читаю художественную книгу «" + getTitle() + "»");
    }
}

class NonFictionBook extends Book {
    public NonFictionBook(String title, String author, int year) {
        super(title, author, year, Genre.NON_FICTION);
    }

    @Override
    public void read() {
        System.out.println("Читаю научно-популярную книгу «" + getTitle() + "»");
    }
}

class BookUnavailableException extends Exception {
    public BookUnavailableException(String message) {
        super(message);
    }
}

class Library {
    private ArrayList<Book> books = new ArrayList<>();

    public void addBook(Book book) {
        books.add(book);
    }

    static class LibraryHelper {
        static Book findByTitle(ArrayList<Book> books, String title) {
            for (Book book : books) {
                if (book.getTitle().equalsIgnoreCase(title)) {
                    return book;
                }
            }
            return null;
        }
    }

    public Book findByTitle(String title) {
        return LibraryHelper.findByTitle(books, title);
    }

    private interface BookFilter {
        boolean matches(Book book);
    }

    public ArrayList<Book> findByGenre(Genre genre) {
        BookFilter filter = new BookFilter() {
            @Override
            public boolean matches(Book book) {
                return book.getGenre() == genre;
            }
        };

        ArrayList<Book> res = new ArrayList<>();
        for (Book book : books) {
            if (filter.matches(book)) {
                res.add(book);
            }
        }
        return res;
    }

    private Book getBook(String title) throws BookUnavailableException {
        Book book = findByTitle(title);
        if (book == null) {
            throw new BookUnavailableException("Книги «" + title + "» нет в каталоге");
        }
        return book;
    }

    public void borrowBook(String title) {
        try {
            Book book = getBook(title);
            if (!book.isAvailable()) {
                throw new BookUnavailableException("Книгу «" + title + "» уже выдали");
            }
            book.setAvailable(false);
            System.out.println("Выдана книга «" + title + "»");
            book.read();
        } catch (BookUnavailableException e) {
            System.out.println(e.getMessage());
        }
    }

    public void returnBook(String title) {
        try {
            Book book = getBook(title);
            if (book.isAvailable()) {
                throw new BookUnavailableException("Книга «" + title + "» уже на полке");
            }
            book.setAvailable(true);
            System.out.println("Вернули книгу «" + title + "»");
        } catch (BookUnavailableException e) {
            System.out.println(e.getMessage());
        }
    }
}
