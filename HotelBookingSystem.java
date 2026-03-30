import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;

public class HotelBookingSystem extends JFrame {
    private JTextField nameField;
    private JTextField contactField;
    private JSpinner checkInSpinner;
    private JSpinner checkOutSpinner;
    private JComboBox<String> roomTypeCombo;
    private JTable roomsTable;
    private DefaultTableModel roomsTableModel;
    private JButton bookNowButton;
    private JButton receiptButton;

    private Booking currentBooking;

    public HotelBookingSystem() {
        setTitle("Hotel Booking System");
        setSize(700, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Booking", createBookingPanel());
        tabs.addTab("Rooms", createRoomsPanel());

        add(tabs);
    }

    private JPanel createBookingPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel nameLabel = new JLabel("Customer Name:");
        JLabel contactLabel = new JLabel("Contact Number:");
        JLabel checkInLabel = new JLabel("Check-in Date:");
        JLabel checkOutLabel = new JLabel("Check-out Date:");
        JLabel roomTypeLabel = new JLabel("Room Type:");

        nameField = new JTextField(20);
        contactField = new JTextField(20);
        roomTypeCombo = new JComboBox<>(new String[] {"Single", "Double", "Suite"});

        checkInSpinner = createDateSpinner(new Date());
        checkOutSpinner = createDateSpinner(new Date(System.currentTimeMillis() + 24 * 60 * 60 * 1000L));

        bookNowButton = new JButton("Book Now");
        receiptButton = new JButton("Generate Receipt");
        receiptButton.setEnabled(false);

        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(nameLabel, gbc);
        gbc.gridx = 1;
        panel.add(nameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(contactLabel, gbc);
        gbc.gridx = 1;
        panel.add(contactField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(roomTypeLabel, gbc);
        gbc.gridx = 1;
        panel.add(roomTypeCombo, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(checkInLabel, gbc);
        gbc.gridx = 1;
        panel.add(checkInSpinner, gbc);

        gbc.gridx = 0;
        gbc.gridy = 4;
        panel.add(checkOutLabel, gbc);
        gbc.gridx = 1;
        panel.add(checkOutSpinner, gbc);

        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(bookNowButton);
        buttonPanel.add(receiptButton);
        panel.add(buttonPanel, gbc);

        bookNowButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                bookRoom();
            }
        });

        receiptButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showReceiptDialog();
            }
        });

        return panel;
    }

    private JSpinner createDateSpinner(Date date) {
        SpinnerDateModel dateModel = new SpinnerDateModel(date, null, null, java.util.Calendar.DAY_OF_MONTH);
        JSpinner spinner = new JSpinner(dateModel);
        JSpinner.DateEditor editor = new JSpinner.DateEditor(spinner, "yyyy-MM-dd");
        spinner.setEditor(editor);
        return spinner;
    }

    private JPanel createRoomsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        String[] columns = {"Room Number", "Room Type", "Status"};
        Object[][] initialData = {
            {"101", "Single", "Available"},
            {"102", "Single", "Available"},
            {"201", "Double", "Available"},
            {"202", "Double", "Available"},
            {"301", "Suite", "Available"},
            {"302", "Suite", "Available"}
        };
        roomsTableModel = new DefaultTableModel(initialData, columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        roomsTable = new JTable(roomsTableModel);
        JScrollPane scrollPane = new JScrollPane(roomsTable);
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private void bookRoom() {
        String customerName = nameField.getText().trim();
        String contact = contactField.getText().trim();
        Date checkInDate = (Date) checkInSpinner.getValue();
        Date checkOutDate = (Date) checkOutSpinner.getValue();
        String roomType = (String) roomTypeCombo.getSelectedItem();

        if (customerName.isEmpty() || contact.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter customer name and contact.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!checkOutDate.after(checkInDate)) {
            JOptionPane.showMessageDialog(this, "Check-out date must be after check-in date.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int roomRow = findAvailableRoom(roomType);
        if (roomRow < 0) {
            JOptionPane.showMessageDialog(this, "No available " + roomType + " rooms at the moment.", "Booking Failed", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String roomNumber = (String) roomsTableModel.getValueAt(roomRow, 0);
        roomsTableModel.setValueAt("Booked", roomRow, 2);
        currentBooking = new Booking(customerName, contact, roomType, roomNumber, checkInDate, checkOutDate);
        receiptButton.setEnabled(true);

        JOptionPane.showMessageDialog(this, "Room " + roomNumber + " has been booked successfully!", "Booking Confirmed", JOptionPane.INFORMATION_MESSAGE);
    }

    private int findAvailableRoom(String roomType) {
        for (int i = 0; i < roomsTableModel.getRowCount(); i++) {
            String type = (String) roomsTableModel.getValueAt(i, 1);
            String status = (String) roomsTableModel.getValueAt(i, 2);
            if (type.equals(roomType) && status.equals("Available")) {
                return i;
            }
        }
        return -1;
    }

    private void showReceiptDialog() {
        if (currentBooking == null) {
            JOptionPane.showMessageDialog(this, "No booking has been made yet.", "Receipt Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JDialog dialog = new JDialog(this, "Booking Receipt", true);
        dialog.setSize(400, 320);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));

        JTextArea receiptArea = new JTextArea();
        receiptArea.setEditable(false);
        receiptArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        receiptArea.setText(buildReceiptText(currentBooking));

        dialog.add(new JScrollPane(receiptArea), BorderLayout.CENTER);
        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dialog.dispose());
        JPanel bottom = new JPanel();
        bottom.add(closeButton);
        dialog.add(bottom, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    private String buildReceiptText(Booking booking) {
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
        StringBuilder sb = new StringBuilder();
        sb.append("HOTEL BOOKING RECEIPT\n");
        sb.append("==============================\n");
        sb.append("Customer Name: ").append(booking.customerName).append("\n");
        sb.append("Contact: ").append(booking.contact).append("\n");
        sb.append("Room Number: ").append(booking.roomNumber).append("\n");
        sb.append("Room Type: ").append(booking.roomType).append("\n");
        sb.append("Check-in: ").append(formatter.format(booking.checkInDate)).append("\n");
        sb.append("Check-out: ").append(formatter.format(booking.checkOutDate)).append("\n");
        long millis = booking.checkOutDate.getTime() - booking.checkInDate.getTime();
        long nights = Math.max(1, millis / (24 * 60 * 60 * 1000L));
        sb.append("Nights: ").append(nights).append("\n");
        sb.append("Status: Confirmed\n");
        sb.append("==============================\n");
        sb.append("Thank you for booking with Hotel Booking System!\n");
        return sb.toString();
    }

    private static class Booking {
        String customerName;
        String contact;
        String roomType;
        String roomNumber;
        Date checkInDate;
        Date checkOutDate;

        Booking(String customerName, String contact, String roomType, String roomNumber, Date checkInDate, Date checkOutDate) {
            this.customerName = customerName;
            this.contact = contact;
            this.roomType = roomType;
            this.roomNumber = roomNumber;
            this.checkInDate = checkInDate;
            this.checkOutDate = checkOutDate;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            HotelBookingSystem app = new HotelBookingSystem();
            app.setVisible(true);
        });
    }
}
