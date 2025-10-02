import java.util.*;
import java.sql.*;

// ---------------- Abstract Class ----------------
abstract class Page {
    protected String url;
    public Page(String url) { this.url = url; }
    public abstract void visit();
}

// ---------------- Concrete Class ----------------
class WebPage extends Page {
    public WebPage(String url) { super(url); }
    @Override
    public void visit() { System.out.println("Visited: " + url); }
    public String getUrl() { return url; }
}

// ---------------- Database Manager ----------------
class DatabaseManager {
    private static final String URL = "jdbc:mysql://localhost:3306/browserDB";
    private static final String USER = "root";
    private static final String PASS = "yourpassword"; // change this
    private Connection conn;

    public DatabaseManager() {
        try { conn = DriverManager.getConnection(URL, USER, PASS); }
        catch (SQLException e) { System.out.println("DB connection failed: " + e.getMessage()); }
    }

    public void savePage(String url) {
        String sql = "INSERT INTO history(url) VALUES(?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, url);
            stmt.executeUpdate();
        } catch (SQLException e) { System.out.println("Error saving page: " + e.getMessage()); }
    }

    public void fetchHistory() {
        String sql = "SELECT * FROM history ORDER BY id";
        try (Statement stmt = conn.createStatement()) {
            ResultSet rs = stmt.executeQuery(sql);
            System.out.println("\n--- Browser History from DB ---");
            while (rs.next()) {
                System.out.println(rs.getString("url") + " at " + rs.getTimestamp("visit_time"));
            }
        } catch (SQLException e) { System.out.println("Error fetching history: " + e.getMessage()); }
    }

    public void clearHistory() {
        String sql = "DELETE FROM history";
        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sql);
            System.out.println("All DB history cleared!");
        } catch (SQLException e) { System.out.println("Error clearing history: " + e.getMessage()); }
    }
}

// ---------------- Browser History ----------------
class BrowserHistory {
    private ArrayList<WebPage> history;
    private int currentIndex;
    private DatabaseManager db;

    public BrowserHistory() {
        history = new ArrayList<>();
        currentIndex = -1;
        db = new DatabaseManager();
    }

    public void visitPage(String url) {
        if (url.trim().isEmpty()) { System.out.println("URL cannot be empty!"); return; }
        WebPage page = new WebPage(url);

        while (history.size() > currentIndex + 1) history.remove(history.size() - 1);

        history.add(page);
        currentIndex++;
        page.visit();

        db.savePage(url);
    }

    public void moveBackward() {
        if (currentIndex > 0) { currentIndex--; System.out.println("Moved Backward: " + history.get(currentIndex).getUrl()); }
        else System.out.println("No backward history!");
    }

    public void moveForward() {
        if (currentIndex < history.size() - 1) { currentIndex++; System.out.println("Moved Forward: " + history.get(currentIndex).getUrl()); }
        else System.out.println("No forward history!");
    }

    public void displayHistory() {
        if (history.isEmpty()) System.out.println("Memory history is empty!");
        else {
            System.out.println("\n--- Browser History (Memory) ---");
            for (WebPage page : history) System.out.println(page.getUrl());
        }
        db.fetchHistory();
    }

    public void deletePage(String url) {
        if (url.trim().isEmpty()) { System.out.println("URL cannot be empty!"); return; }
        Iterator<WebPage> it = history.iterator();
        while (it.hasNext()) {
            WebPage page = it.next();
            if (page.getUrl().equals(url)) { 
                it.remove(); 
                if (currentIndex >= history.size()) currentIndex = history.size() - 1; 
                System.out.println("Deleted: " + url); 
                return; 
            }
        }
        System.out.println("Page not found!");
    }

    public void clearHistory() {
        history.clear();
        currentIndex = -1;
        db.clearHistory();
    }
}

// ---------------- Main Class ----------------
public class BrowserManager {
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        BrowserHistory history = new BrowserHistory();
        int choice = 0;

        do {
            System.out.println("\n====== Browser History Manager ======");
            System.out.println("1. Visit Page");
            System.out.println("2. Delete Page");
            System.out.println("3. Display History");
            System.out.println("4. Move Forward");
            System.out.println("5. Move Backward");
            System.out.println("6. Clear History");
            System.out.println("7. Exit");
            System.out.print("Enter your choice: ");

            try { choice = Integer.parseInt(scanner.nextLine()); }
            catch (Exception e) { System.out.println("Invalid input! Enter number 1–7."); continue; }

            switch (choice) {
                case 1: System.out.print("Enter URL: "); history.visitPage(scanner.nextLine()); break;
                case 2: System.out.print("Enter URL to delete: "); history.deletePage(scanner.nextLine()); break;
                case 3: history.displayHistory(); break;
                case 4: history.moveForward(); break;
                case 5: history.moveBackward(); break;
                case 6: history.clearHistory(); break;
                case 7: System.out.println("Exiting..."); break;
                default: System.out.println("Invalid choice!"); break;
            }

        } while (choice != 7);
    }
}
