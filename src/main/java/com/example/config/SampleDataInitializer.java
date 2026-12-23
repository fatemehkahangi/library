package com.example.config;

import com.example.domain.Book;
import com.example.service.BookService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Registers sample books on startup so the book list is not empty
 * during development and reviews. Only runs when the database has no books yet.
 * Disable with {@code library.sample-data.enabled=false}.
 * Page counts are approximate.
 */
@Component
@ConditionalOnProperty(name = "library.sample-data.enabled", havingValue = "true", matchIfMissing = true)
public class SampleDataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(SampleDataInitializer.class);

    private final BookService bookService;

    public SampleDataInitializer(BookService bookService) {
        this.bookService = bookService;
    }

    @Override
    public void run(String... args) {
        if (!bookService.findAllBooks().isEmpty()) {
            return;
        }

        addBook("Clean Code", "Robert C. Martin", 2008, "1st Edition", "Prentice Hall", 3,
                "Software Engineering", "United States", 464, "9780132350884",
                "A practical guide to writing readable, maintainable code, with many before-and-after examples.");
        addBook("Effective Java", "Joshua Bloch", 2018, "3rd Edition", "Addison-Wesley", 2,
                "Software Engineering", "United States", 416, "9780134685991",
                "Best practices for using the Java language and its core libraries well, written as short, focused items.");
        addBook("Domain-Driven Design", "Eric Evans", 2003, null, "Addison-Wesley", 1,
                "Software Engineering", "United States", 560, "9780321125217",
                "Shows how to model complex business problems by building software around the language of the domain.");
        addBook("The Pragmatic Programmer", "Andrew Hunt, David Thomas", 2019, "20th Anniversary Edition",
                "Addison-Wesley", 4,
                "Software Engineering", "United States", 352, "9780135957059",
                "Down-to-earth advice on the habits and attitudes that make developers more effective.");
        addBook("Design Patterns", "Erich Gamma et al.", 1994, "1st Edition", "Addison-Wesley", 0,
                "Software Engineering", "United States", 395, "9780201633610",
                "The classic catalog of 23 reusable object-oriented design patterns.");

        addBook("1984", "George Orwell", 1949, "Paperback", "Signet Classics", 3,
                "Dystopian Fiction", "United Kingdom", 328, "9780451524935",
                "In a country ruled by constant surveillance, a low-ranking official begins to doubt the Party.");
        addBook("To Kill a Mockingbird", "Harper Lee", 1960, "Paperback", "Harper Perennial", 2,
                "Classic Fiction", "United States", 336, "9780061120084",
                "A young girl in the American South watches her father defend a man accused of a crime he did not commit.");
        addBook("Pride and Prejudice", "Jane Austen", 1813, "Paperback", "Penguin Classics", 3,
                "Romance", "United Kingdom", 480, "9780141439518",
                "Elizabeth Bennet and Mr Darcy must overcome pride and first impressions before they can understand each other.");
        addBook("The Great Gatsby", "F. Scott Fitzgerald", 1925, "Paperback", "Scribner", 2,
                "Classic Fiction", "United States", 180, "9780743273565",
                "A mysterious millionaire throws lavish parties on Long Island in pursuit of his lost love.");
        addBook("The Hobbit", "J.R.R. Tolkien", 1937, "Paperback", "Houghton Mifflin Harcourt", 4,
                "Fantasy", "United Kingdom", 300, "9780547928227",
                "A quiet hobbit is pulled into a quest with thirteen dwarves to win back a treasure guarded by a dragon.");
        addBook("Harry Potter and the Philosopher's Stone", "J.K. Rowling", 1997, "Paperback", "Bloomsbury", 5,
                "Fantasy", "United Kingdom", 352, "9781408855652",
                "An orphan discovers he is a wizard and starts his first year at a school of magic.");
        addBook("The Alchemist", "Paulo Coelho", 1988, "Paperback", "HarperOne", 2,
                "Philosophical Fiction", "Brazil", 208, "9780062315007",
                "A young shepherd travels from Spain to Egypt in search of a treasure and learns to follow his dreams.");
        addBook("Brave New World", "Aldous Huxley", 1932, "Paperback", "Harper Perennial", 2,
                "Dystopian Fiction", "United Kingdom", 288, "9780060850524",
                "A future society keeps everyone content through technology and conditioning, until one man refuses to fit in.");
        addBook("Fahrenheit 451", "Ray Bradbury", 1953, "Paperback", "Simon & Schuster", 1,
                "Science Fiction", "United States", 249, "9781451673319",
                "In a future where books are banned, a fireman whose job is to burn them starts to question his work.");
        addBook("The Catcher in the Rye", "J.D. Salinger", 1951, "Paperback", "Little, Brown", 2,
                "Coming-of-Age", "United States", 277, "9780316769488",
                "A teenager wanders New York for a few days after leaving his school, telling his story in his own voice.");
        addBook("Dune", "Frank Herbert", 1965, "Paperback", "Ace", 3,
                "Science Fiction", "United States", 612, "9780441172719",
                "On a desert planet that produces the most valuable substance in the universe, a noble family fights for survival.");
        addBook("Sapiens", "Yuval Noah Harari", 2011, "Paperback", "Harper", 3,
                "History", "Israel", 464, "9780062316110",
                "A broad history of humankind, from early humans to the modern age.");
        addBook("The Little Prince", "Antoine de Saint-Exupery", 1943, "Paperback", "Mariner Books", 2,
                "Fable", "France", 96, "9780156012195",
                "A pilot stranded in the desert meets a small prince who tells him about the planets he has visited.");
        addBook("Crime and Punishment", "Fyodor Dostoevsky", 1866, "Paperback", "Penguin Classics", 1,
                "Psychological Fiction", "Russia", 576, "9780140449136",
                "A poor student in St Petersburg commits a crime and is slowly worn down by guilt.");
        addBook("One Hundred Years of Solitude", "Gabriel Garcia Marquez", 1967, "Paperback", "Harper Perennial", 2,
                "Magical Realism", "Colombia", 417, "9780060883287",
                "The story of seven generations of the Buendia family in the fictional town of Macondo.");
        addBook("The Da Vinci Code", "Dan Brown", 2003, "Paperback", "Anchor", 3,
                "Thriller", "United States", 489, "9780307474278",
                "A symbologist races across Europe to solve a murder and uncover a centuries-old secret.");
        addBook("Moby-Dick", "Herman Melville", 1851, "Paperback", "Penguin Classics", 0,
                "Adventure", "United States", 720, "9780142437247",
                "Captain Ahab leads his crew on an obsessive hunt for the white whale that took his leg.");
        addBook("Jane Eyre", "Charlotte Bronte", 1847, "Paperback", "Penguin Classics", 2,
                "Gothic Romance", "United Kingdom", 532, "9780141441146",
                "An orphaned governess falls in love with her mysterious employer and uncovers a secret in his house.");
        addBook("Animal Farm", "George Orwell", 1945, "Paperback", "Signet Classics", 3,
                "Political Satire", "United Kingdom", 144, "9780451526342",
                "The animals of a farm drive out their owner, but the new society soon goes wrong.");
        addBook("A Brief History of Time", "Stephen Hawking", 1988, "Paperback", "Bantam", 2,
                "Popular Science", "United Kingdom", 212, "9780553380163",
                "An introduction to black holes, the Big Bang and the nature of time for general readers.");

        log.info("Registered 25 sample books");
    }

    private void addBook(String title, String author, int year, String edition, String publisher, int copies,
                         String genre, String country, int pages, String isbn, String description) {
        Book book = bookService.registerBook(title, author, year, edition, publisher, copies);
        bookService.updateDetails(book.getId(), description, "English", pages, country, isbn, genre);
    }
}