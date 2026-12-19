import java.util.Scanner;

// Our own exception for library problems
class LibraryException extends Exception {
    LibraryException(String message) {
        super(message);
    }
}

// A normal member (student): can borrow 2 books
class Member {
    private int id;
    private String name;
    private int borrowedCount;

    Member(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int getBorrowedCount() { return borrowedCount; }
    public void borrowed() { borrowedCount++; }
    public void returned() { borrowedCount--; }
    public int getLimit() { return 2; }
}

// Teacher inherits everything from Member, but overrides the limit
class Teacher extends Member {
    Teacher(int id, String name) {
        super(id, name);
    }

    public int getLimit() { return 5; }
}

// A book. If issuedTo is null, the book is on the shelf.
class Book {
    private int id;
    private String title;
    private Member issuedTo;

    Book(int id, String title) {
        this.id = id;
        this.title = title;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public Member getIssuedTo() { return issuedTo; }
    public void setIssuedTo(Member m) { issuedTo = m; }

    public String getStatus() {
        if (issuedTo == null) return "Available";
        return "Issued to " + issuedTo.getName();
    }
}

// The library keeps arrays of books and members
class Library {
    private Book[] books = new Book[20];
    private Member[] members = new Member[20];
    private int bookCount = 0;
    private int memberCount = 0;

    public void addBook(Book b) { books[bookCount++] = b; }
    public void addMember(Member m) { members[memberCount++] = m; }

    private Book findBook(int id) throws LibraryException {
        for (int i = 0; i < bookCount; i++) {
            if (books[i].getId() == id) return books[i];
        }
        throw new LibraryException("Book not found.");
    }

    private Member findMember(int id) throws LibraryException {
        for (int i = 0; i < memberCount; i++) {
            if (members[i].getId() == id) return members[i];
        }
        throw new LibraryException("Member not found.");
    }

    public void issueBook(int bookId, int memberId) throws LibraryException {
        Book b = findBook(bookId);
        Member m = findMember(memberId);

        if (b.getIssuedTo() != null) throw new LibraryException("Book is already issued.");
        if (m.getBorrowedCount() >= m.getLimit())
            throw new LibraryException(m.getName() + " reached the limit of " + m.getLimit() + " books.");

        b.setIssuedTo(m);
        m.borrowed();
        System.out.println("  OK: '" + b.getTitle() + "' issued to " + m.getName());
    }

    public void returnBook(int bookId) throws LibraryException {
        Book b = findBook(bookId);
        Member m = b.getIssuedTo();
        if (m == null) throw new LibraryException("This book was not issued.");

        b.setIssuedTo(null);
        m.returned();
        System.out.println("  OK: '" + b.getTitle() + "' returned by " + m.getName());
    }

    public void checkAvailability(int bookId) throws LibraryException {
        Book b = findBook(bookId);
        System.out.println("  '" + b.getTitle() + "' -> " + b.getStatus());
    }

    public void showBooks() {
        for (int i = 0; i < bookCount; i++) {
            Book b = books[i];
            System.out.println("  [" + b.getId() + "] " + b.getTitle() + " - " + b.getStatus());
        }
    }

    public void showMembers() {
        for (int i = 0; i < memberCount; i++) {
            Member m = members[i];
            System.out.println("  [" + m.getId() + "] " + m.getName()
                    + " - borrowed " + m.getBorrowedCount() + " of " + m.getLimit());
        }
    }
}

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Library lib = new Library();

        lib.addBook(new Book(1, "Java Basics"));
        lib.addBook(new Book(2, "Data Structures"));
        lib.addBook(new Book(3, "Operating Systems"));

        lib.addMember(new Member(101, "Asha"));
        lib.addMember(new Member(102, "Ravi"));
        lib.addMember(new Teacher(201, "Prof. Mehta"));  // a Teacher stored as a Member

        int choice = -1;
        while (choice != 0) {
            System.out.print("\n1. Show books\n2. Show members\n3. Issue book\n"
                    + "4. Return book\n5. Check availability\n0. Exit\nEnter choice: ");
            try {
                choice = Integer.parseInt(sc.nextLine().trim());
                switch (choice) {
                    case 1: lib.showBooks(); break;
                    case 2: lib.showMembers(); break;
                    case 3:
                        System.out.print("Enter book id: ");
                        int bookId = Integer.parseInt(sc.nextLine().trim());
                        System.out.print("Enter member id: ");
                        int memberId = Integer.parseInt(sc.nextLine().trim());
                        lib.issueBook(bookId, memberId);
                        break;
                    case 4:
                        System.out.print("Enter book id: ");
                        lib.returnBook(Integer.parseInt(sc.nextLine().trim()));
                        break;
                    case 5:
                        System.out.print("Enter book id: ");
                        lib.checkAvailability(Integer.parseInt(sc.nextLine().trim()));
                        break;
                    case 0: System.out.println("Goodbye!"); break;
                    default: System.out.println("  Invalid choice.");
                }
            } catch (LibraryException e) {
                System.out.println("  ERROR: " + e.getMessage());
            } catch (NumberFormatException e) {
                System.out.println("  Please enter a number.");
                choice = -1;
            } catch (java.util.NoSuchElementException e) {
                System.out.println("  No more input. Exiting.");
                choice = 0;
            }
        }
        sc.close();
    }
}