package com.parthib.chms.ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.List;

public class MainFrame extends JFrame {
    private final ApiClient api = new ApiClient();
    private final DefaultTableModel hallModel = model("ID", "Hall", "Location", "Capacity", "Price/hour", "Active");
    private final DefaultTableModel bookingModel = model("ID", "Customer", "Phone", "Event", "Date", "Start", "End", "Hall", "Status");
    private final JTable hallTable = new JTable(hallModel);
    private final JTable bookingTable = new JTable(bookingModel);
    private final JTextField hallName = new JTextField(12), hallLocation = new JTextField(12),
            hallCapacity = new JTextField(6), hallPrice = new JTextField(7), hallDescription = new JTextField(14);
    private final JTextField customer = new JTextField(10), phone = new JTextField(9),
            event = new JTextField(10), date = new JTextField(LocalDate.now().plusDays(1).toString(), 10),
            start = new JTextField("10:00", 5), end = new JTextField("12:00", 5), hallId = new JTextField(5);

    public MainFrame() {
        setTitle("Community Hall Booking System - PARTHIB MANDAL");
        setSize(1050, 650);
        setMinimumSize(new Dimension(850, 550));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JLabel heading = new JLabel("COMMUNITY HALL BOOKING SYSTEM", SwingConstants.CENTER);
        heading.setFont(new Font("SansSerif", Font.BOLD, 22));
        heading.setBorder(BorderFactory.createEmptyBorder(14, 8, 14, 8));
        add(heading, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Manage Halls", hallPanel());
        tabs.addTab("Bookings", bookingPanel());
        add(tabs, BorderLayout.CENTER);

        JLabel footer = new JLabel("Student: PARTHIB MANDAL | Roll No: 12130824040 | Backend: localhost:8080");
        footer.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        add(footer, BorderLayout.SOUTH);
        refreshAll();
    }

    private JPanel hallPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.add(new JLabel("Name")); form.add(hallName);
        form.add(new JLabel("Location")); form.add(hallLocation);
        form.add(new JLabel("Capacity")); form.add(hallCapacity);
        form.add(new JLabel("Price/hour")); form.add(hallPrice);
        form.add(new JLabel("Description")); form.add(hallDescription);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton add = new JButton("Add Hall"), update = new JButton("Update Selected"),
                delete = new JButton("Deactivate Selected"), refresh = new JButton("Refresh");
        buttons.add(add); buttons.add(update); buttons.add(delete); buttons.add(refresh);

        JPanel north = new JPanel(new BorderLayout());
        north.add(form, BorderLayout.CENTER); north.add(buttons, BorderLayout.SOUTH);
        panel.add(north, BorderLayout.NORTH);
        panel.add(new JScrollPane(hallTable), BorderLayout.CENTER);

        add.addActionListener(e -> safe(() -> {
            Map<String, Object> data = hallData();
            api.post("/halls", data);
            clearHallForm(); loadHalls(); info("Hall added successfully.");
        }));
        update.addActionListener(e -> safe(() -> {
            int row = hallTable.getSelectedRow();
            if (row < 0) throw new IllegalArgumentException("Select a hall from the table first.");
            long id = Long.parseLong(hallModel.getValueAt(row, 0).toString());
            api.put("/halls/" + id, hallData());
            clearHallForm(); loadHalls(); info("Hall updated successfully.");
        }));
        delete.addActionListener(e -> safe(() -> {
            int row = hallTable.getSelectedRow();
            if (row < 0) throw new IllegalArgumentException("Select a hall from the table first.");
            long id = Long.parseLong(hallModel.getValueAt(row, 0).toString());
            api.delete("/halls/" + id); loadHalls(); info("Hall deactivated.");
        }));
        refresh.addActionListener(e -> safe(this::loadHalls));
        hallTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && hallTable.getSelectedRow() >= 0) {
                int r = hallTable.getSelectedRow();
                hallName.setText(String.valueOf(hallModel.getValueAt(r, 1)));
                hallLocation.setText(String.valueOf(hallModel.getValueAt(r, 2)));
                hallCapacity.setText(String.valueOf(hallModel.getValueAt(r, 3)));
                hallPrice.setText(String.valueOf(hallModel.getValueAt(r, 4)));
            }
        });
        return panel;
    }

    private JPanel bookingPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.add(new JLabel("Customer")); form.add(customer);
        form.add(new JLabel("Phone")); form.add(phone);
        form.add(new JLabel("Event")); form.add(event);
        form.add(new JLabel("Date yyyy-mm-dd")); form.add(date);
        form.add(new JLabel("Start HH:mm")); form.add(start);
        form.add(new JLabel("End HH:mm")); form.add(end);
        form.add(new JLabel("Hall ID")); form.add(hallId);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton book = new JButton("Create Booking"), cancel = new JButton("Cancel Selected"), refresh = new JButton("Refresh");
        buttons.add(book); buttons.add(cancel); buttons.add(refresh);

        JPanel north = new JPanel(new BorderLayout());
        north.add(form, BorderLayout.CENTER); north.add(buttons, BorderLayout.SOUTH);
        panel.add(north, BorderLayout.NORTH);
        panel.add(new JScrollPane(bookingTable), BorderLayout.CENTER);

        JLabel hint = new JLabel("Tip: Find the Hall ID in the Manage Halls tab. Time format is 24-hour (e.g. 14:30).");
        hint.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        panel.add(hint, BorderLayout.SOUTH);

        book.addActionListener(e -> safe(() -> {
            String customerName = required(customer.getText(), "Customer name");
            String phoneNumber = required(phone.getText(), "Phone");
            String eventName = required(event.getText(), "Event name");
            LocalDate bookingDate = LocalDate.parse(date.getText().trim());
            LocalTime startTime = LocalTime.parse(start.getText().trim());
            LocalTime endTime = LocalTime.parse(end.getText().trim());
            long selectedHallId = Long.parseLong(hallId.getText().trim());
            if (!phoneNumber.matches("[0-9+() -]{7,20}")) throw new IllegalArgumentException("Enter a valid phone number.");
            if (!endTime.isAfter(startTime)) throw new IllegalArgumentException("End time must be after start time.");

            Map<String, Object> hall = new HashMap<>(); hall.put("id", selectedHallId);
            Map<String, Object> data = new HashMap<>();
            data.put("customerName", customerName); data.put("phone", phoneNumber);
            data.put("eventName", eventName); data.put("bookingDate", bookingDate.toString());
            data.put("startTime", startTime.toString()); data.put("endTime", endTime.toString());
            data.put("hall", hall);
            api.post("/bookings", data);
            info("Booking created successfully.");
            loadBookings();
        }));
        cancel.addActionListener(e -> safe(() -> {
            int row = bookingTable.getSelectedRow();
            if (row < 0) throw new IllegalArgumentException("Select a booking first.");
            long id = Long.parseLong(bookingModel.getValueAt(row, 0).toString());
            api.patch("/bookings/" + id + "/cancel");
            info("Booking cancelled.");
            loadBookings();
        }));
        refresh.addActionListener(e -> safe(this::loadBookings));
        return panel;
    }

    private Map<String, Object> hallData() {
        String name = required(hallName.getText(), "Hall name");
        String location = required(hallLocation.getText(), "Location");
        int capacity = Integer.parseInt(hallCapacity.getText().trim());
        BigDecimal price = new BigDecimal(hallPrice.getText().trim());
        if (capacity <= 0 || price.signum() < 0) throw new IllegalArgumentException("Capacity must be positive and price cannot be negative.");
        Map<String, Object> data = new HashMap<>();
        data.put("name", name); data.put("location", location); data.put("capacity", capacity);
        data.put("pricePerHour", price); data.put("description", hallDescription.getText().trim());
        data.put("active", true);
        return data;
    }

    private void refreshAll() {
        safe(() -> { loadHalls(); loadBookings(); });
    }

    private void loadHalls() throws Exception {
        hallModel.setRowCount(0);
        for (Map<String, Object> h : api.getList("/halls")) {
            hallModel.addRow(new Object[]{h.get("id"), h.get("name"), h.get("location"),
                    h.get("capacity"), h.get("pricePerHour"), h.get("active")});
        }
    }

    @SuppressWarnings("unchecked")
    private void loadBookings() throws Exception {
        bookingModel.setRowCount(0);
        for (Map<String, Object> b : api.getList("/bookings")) {
            Map<String, Object> h = (Map<String, Object>) b.get("hall");
            bookingModel.addRow(new Object[]{b.get("id"), b.get("customerName"), b.get("phone"),
                    b.get("eventName"), b.get("bookingDate"), b.get("startTime"), b.get("endTime"),
                    h == null ? "" : h.get("name"), b.get("status")});
        }
    }

    private static DefaultTableModel model(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
    }

    private static String required(String value, String label) {
        if (value == null || value.trim().isEmpty()) throw new IllegalArgumentException(label + " is required.");
        return value.trim();
    }

    private void clearHallForm() {
        hallName.setText(""); hallLocation.setText(""); hallCapacity.setText("");
        hallPrice.setText(""); hallDescription.setText("");
    }

    private void safe(ThrowingAction action) {
        try { action.run(); }
        catch (Exception ex) { JOptionPane.showMessageDialog(this,
                ex.getMessage() == null ? "Unexpected error" : ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE); }
    }

    private void info(String message) {
        JOptionPane.showMessageDialog(this, message, "Community Hall Booking System", JOptionPane.INFORMATION_MESSAGE);
    }

    @FunctionalInterface private interface ThrowingAction { void run() throws Exception; }
}
