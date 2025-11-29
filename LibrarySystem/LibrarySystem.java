import java.io.*;
import java.util.*;


class Book {
    int id;
    String title, author, isbn, category;
    boolean available;

    public Book(int id, String title, String author, String isbn, String category, boolean available) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.category = category;
        this.available = available;
    }

    @Override
    public String toString() {
        return "ID:" + id + " | " + title + " | " + author + " | ISBN:" + isbn +
                " | " + (available ? "Available" : "Issued");
    }
}

class Member {
    int id;
    String name, email, phone;

    public Member(int id, String name, String email, String phone) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
    }

    @Override
    public String toString() {
        return "ID:" + id + " | " + name + " | " + email + " | " + phone;
    }
}

// ===============================
// DATABASE HANDLER (file-based)
// ===============================
class DatabaseHandler {
    private final String BOOK_FILE = "books.txt";
    private final String MEMBER_FILE = "members.txt";
    private final String TRANS_FILE = "transactions.txt";

    // ----------------------------
    // BOOK FUNCTIONS
    // ----------------------------
    public void addBook(Book b) throws IOException {
        // Check duplicate ISBN
        for (Book bk : getAllBooks()) {
            if (bk.isbn.equals(b.isbn)) {
                System.out.println("\n❌ Duplicate ISBN not allowed.");
                return;
            }
        }

        FileWriter fw = new FileWriter(BOOK_FILE, true);
        fw.write(b.id + "," + b.title + "," + b.author + "," + b.isbn + "," + b.category + "," + b.available + "\n");
        fw.close();
        System.out.println("\n✅ Book added successfully!");
    }

    public List<Book> getAllBooks() throws IOException {
        List<Book> books = new ArrayList<>();
        File file = new File(BOOK_FILE);
        if (!file.exists()) return books;

        BufferedReader br = new BufferedReader(new FileReader(file));
        String line;

        while ((line = br.readLine()) != null) {
            String[] p = line.split(",");
            books.add(new Book(
                    Integer.parseInt(p[0]),
                    p[1], p[2], p[3], p[4],
                    Boolean.parseBoolean(p[5])
            ));
        }

        br.close();
        return books;
    }

    public void updateBooks(List<Book> books) throws IOException {
        FileWriter fw = new FileWriter(BOOK_FILE);
        for (Book b : books) {
            fw.write(b.id + "," + b.title + "," + b.author + "," + b.isbn + "," +
                    b.category + "," + b.available + "\n");
        }
        fw.close();
    }

    // ----------------------------
    // MEMBER FUNCTIONS
    // ----------------------------
    public void addMember(Member m) throws IOException {
        FileWriter fw = new FileWriter(MEMBER_FILE, true);
        fw.write(m.id + "," + m.name + "," + m.email + "," + m.phone + "\n");
        fw.close();
        System.out.println("\n✅ Member added successfully!");
    }

    public List<Member> getAllMembers() throws IOException {
        List<Member> members = new ArrayList<>();
        File file = new File(MEMBER_FILE);
        if (!file.exists()) return members;

        BufferedReader br = new BufferedReader(new FileReader(file));
        String line;

        while ((line = br.readLine()) != null) {
            String[] p = line.split(",");
            members.add(new Member(
                    Integer.parseInt(p[0]),
                    p[1], p[2], p[3]
            ));
        }

        br.close();
        return members;
    }

    // ----------------------------
    // TRANSACTIONS
    // ----------------------------
    public void addTransaction(int memberId, int bookId, String action) throws IOException {
        FileWriter fw = new FileWriter(TRANS_FILE, true);
        fw.write(memberId + "," + bookId + "," + action + "," + new Date() + "\n");
        fw.close();
    }

    public void viewTransactions() throws IOException {
        File f = new File(TRANS_FILE);
        if (!f.exists()) {
            System.out.println("\nNo transactions yet.");
            return;
        }

        BufferedReader br = new BufferedReader(new FileReader(f));
        String line;

        System.out.println("\n---- TRANSACTION LOGS ----");
        while ((line = br.readLine()) != null) {
            System.out.println(line);
        }
        System.out.println("---------------------------");
        br.close();
    }
}

// ===============================
// MAIN SYSTEM
// ===============================
public class LibrarySystem {
    static Scanner sc = new Scanner(System.in);
    static DatabaseHandler db = new DatabaseHandler();

    public static void main(String[] args) throws Exception {

        while (true) {
            System.out.println("""
                
===========================
  LIBRARY MANAGEMENT
===========================
1. Add Book
2. View Books
3. Search Books
4. Add Member
5. View Members
6. Issue Book
7. Return Book
8. View Transactions
9. Exit
""");

            System.out.print("Enter choice: ");
            int choice = sc.nextInt();
            sc.nextLine(); // consume newline

            switch (choice) {
                case 1 -> addBook();
                case 2 -> viewBooks();
                case 3 -> searchBooks();
                case 4 -> addMember();
                case 5 -> viewMembers();
                case 6 -> issueBook();
                case 7 -> returnBook();
                case 8 -> db.viewTransactions();
                case 9 -> {
                    System.out.println("Bye!");
                    return;
                }
                default -> System.out.println("Invalid choice!");
            }
        }
    }

    // ----------------------------
    // MENU FUNCTIONS
    // ----------------------------
    static void addBook() throws Exception {
        System.out.print("Title: ");
        String t = sc.nextLine();
        System.out.print("Author: ");
        String a = sc.nextLine();
        System.out.print("ISBN: ");
        String i = sc.nextLine();
        System.out.print("Category: ");
        String c = sc.nextLine();

        int id = new Random().nextInt(9999);
        db.addBook(new Book(id, t, a, i, c, true));
    }

    static void viewBooks() throws Exception {
        List<Book> books = db.getAllBooks();
        System.out.println("\n------ BOOKS ------");
        for (Book b : books) System.out.println(b);
    }

    static void searchBooks() throws Exception {
        System.out.print("Enter keyword: ");
        String key = sc.nextLine();

        List<Book> books = db.getAllBooks();
        System.out.println("\n---- SEARCH RESULTS ----");
        for (Book b : books) {
            if (b.title.contains(key) || b.author.contains(key) || b.isbn.contains(key))
                System.out.println(b);
        }
    }

    static void addMember() throws Exception {
        System.out.print("Name: ");
        String n = sc.nextLine();
        System.out.print("Email: ");
        String e = sc.nextLine();
        System.out.print("Phone: ");
        String p = sc.nextLine();

        int id = new Random().nextInt(9999);
        db.addMember(new Member(id, n, e, p));
    }

    static void viewMembers() throws Exception {
        List<Member> mem = db.getAllMembers();
        System.out.println("\n------ MEMBERS ------");
        for (Member m : mem) System.out.println(m);
    }

    static void issueBook() throws Exception {
        System.out.print("Member ID: ");
        int m = Integer.parseInt(sc.nextLine());
        System.out.print("Book ID: ");
        int b = Integer.parseInt(sc.nextLine());

        List<Book> books = db.getAllBooks();

        for (Book bk : books) {
            if (bk.id == b) {
                if (!bk.available) {
                    System.out.println("\n❌ Book already issued.");
                    return;
                }
                bk.available = false;
                db.updateBooks(books);
                db.addTransaction(m, b, "ISSUED");
                System.out.println("\n📕 Book Issued!");
                return;
            }
        }
        System.out.println("\n❌ Book not found.");
    }

    static void returnBook() throws Exception {
        System.out.print("Member ID: ");
        int m = Integer.parseInt(sc.nextLine());
        System.out.print("Book ID: ");
        int b = Integer.parseInt(sc.nextLine());

        List<Book> books = db.getAllBooks();

        for (Book bk : books) {
            if (bk.id == b) {
                bk.available = true;
                db.updateBooks(books);
                db.addTransaction(m, b, "RETURNED");
                System.out.println("\n📗 Book Returned!");
                return;
            }
        }
        System.out.println("\n❌ Book not found.");
    }
}

    

