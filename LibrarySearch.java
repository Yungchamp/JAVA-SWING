import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

public class LibrarySearch extends JFrame {
    private JTextField searchField;
    private JButton searchButton;
    private JTable resultTable;
    private DefaultTableModel tableModel;
    private DefaultListModel<String> historyModel;
    private JList<String> historyList;
    private List<Book> books;

    public LibrarySearch() {
        super("Library Search");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 500);
        setLocationRelativeTo(null);
        initializeData();
        initializeUI();
    }

    private void initializeData() {
        books = new ArrayList<>();
        books.add(new Book("To Kill a Mockingbird", "Harper Lee", "9780446310789", "Available"));
        books.add(new Book("1984", "George Orwell", "9780451524935", "Checked Out"));
        books.add(new Book("Pride and Prejudice", "Jane Austen", "9781936594290", "Available"));
        books.add(new Book("The Great Gatsby", "F. Scott Fitzgerald", "9780743273565", "Available"));
        books.add(new Book("Moby Dick", "Herman Melville", "9781503280786", "Checked Out"));
        books.add(new Book("The Hobbit", "J.R.R. Tolkien", "9780547928227", "Available"));
        books.add(new Book("Jane Eyre", "Charlotte Brontë", "9780142437209", "Available"));
        books.add(new Book("Brave New World", "Aldous Huxley", "9780060850524", "Checked Out"));
        books.add(new Book("The Catcher in the Rye", "J.D. Salinger", "9780316769488", "Available"));
        books.add(new Book("The Chronicles of Narnia", "C.S. Lewis", "9780066238500", "Available"));
    }

    private void initializeUI() {
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("File");
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> System.exit(0));
        fileMenu.add(exitItem);

        JMenu viewMenu = new JMenu("View");
        JMenuItem clearHistoryItem = new JMenuItem("Clear History");
        clearHistoryItem.addActionListener(e -> historyModel.clear());
        viewMenu.add(clearHistoryItem);

        JMenu helpMenu = new JMenu("Help");
        JMenuItem aboutItem = new JMenuItem("About");
        aboutItem.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Library Book Search GUI\nDeveloped with Java Swing.",
                "About", JOptionPane.INFORMATION_MESSAGE));
        helpMenu.add(aboutItem);

        menuBar.add(fileMenu);
        menuBar.add(viewMenu);
        menuBar.add(helpMenu);
        setJMenuBar(menuBar);

        JPanel northPanel = new JPanel(new BorderLayout(8, 8));
        searchField = new JTextField();
        searchButton = new JButton("Search");
        northPanel.add(searchField, BorderLayout.CENTER);
        northPanel.add(searchButton, BorderLayout.EAST);
        northPanel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        String[] columns = {"Title", "Author", "ISBN", "Availability"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        resultTable = new JTable(tableModel);
        JScrollPane tableScrollPane = new JScrollPane(resultTable);

        historyModel = new DefaultListModel<>();
        historyList = new JList<>(historyModel);
        JScrollPane historyScrollPane = new JScrollPane(historyList);
        historyScrollPane.setBorder(BorderFactory.createTitledBorder("Search History"));
        historyScrollPane.setPreferredSize(new Dimension(200, 0));

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, tableScrollPane, historyScrollPane);
        splitPane.setResizeWeight(0.75);

        add(northPanel, BorderLayout.NORTH);
        add(splitPane, BorderLayout.CENTER);

        ActionListener searchAction = e -> performSearch();
        searchButton.addActionListener(searchAction);
        searchField.addActionListener(searchAction);
    }

    private void performSearch() {
        String query = searchField.getText().trim();
        if (query.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a search term.", "No Search Term", JOptionPane.WARNING_MESSAGE);
            return;
        }

        historyModel.addElement(query);
        tableModel.setRowCount(0);

        String lowerQuery = query.toLowerCase();
        for (Book book : books) {
            if (book.getTitle().toLowerCase().contains(lowerQuery)
                    || book.getAuthor().toLowerCase().contains(lowerQuery)
                    || book.getIsbn().toLowerCase().contains(lowerQuery)) {
                tableModel.addRow(new Object[]{book.getTitle(), book.getAuthor(), book.getIsbn(), book.getAvailability()});
            }
        }

        if (tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "No books found for: " + query, "No Results", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private static class Book {
        private final String title;
        private final String author;
        private final String isbn;
        private final String availability;

        public Book(String title, String author, String isbn, String availability) {
            this.title = title;
            this.author = author;
            this.isbn = isbn;
            this.availability = availability;
        }

        public String getTitle() {
            return title;
        }

        public String getAuthor() {
            return author;
        }

        public String getIsbn() {
            return isbn;
        }

        public String getAvailability() {
            return availability;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            LibrarySearch app = new LibrarySearch();
            app.setVisible(true);
        });
    }
}
