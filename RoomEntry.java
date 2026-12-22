import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class RoomEntry extends JFrame {
    private final JTextField roomNo;
    private final JTextField tariff;
    private final JTextField amenities;
    private final JComboBox<String> roomType;
    private final JComboBox<String> floor;
    private final JComboBox<String> capacity;
    private final JLabel roomInventory;
    private final JLabel suite;
    private final Runnable dataListener = () -> SwingUtilities.invokeLater(this::refreshInventorySummary);

    public RoomEntry() {
        setTitle("Room Entry");
        setSize(650, 420);
        setLocationRelativeTo(null);
        setLayout(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        getContentPane().setBackground(Color.WHITE);

        JLabel header = new JLabel("   Room Entry Form");
        header.setBounds(10, 10, 615, 35);
        header.setOpaque(true);
        header.setBackground(new Color(30, 65, 180));
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Arial", Font.BOLD, 18));
        add(header);

        JLabel roomLabel = new JLabel("Room No:");
        roomLabel.setBounds(25, 65, 120, 28);
        add(roomLabel);

        roomNo = new JTextField();
        roomNo.setBounds(150, 65, 250, 28);
        add(roomNo);

        JLabel typeLabel = new JLabel("Room Type:");
        typeLabel.setBounds(25, 105, 120, 28);
        add(typeLabel);

        roomType = new JComboBox<>(HotelData.getRoomTypes().toArray(new String[0]));
        roomType.setBounds(150, 105, 250, 28);
        add(roomType);

        JLabel floorLabel = new JLabel("Floor:");
        floorLabel.setBounds(25, 145, 120, 28);
        add(floorLabel);

        String[] floors = {"1st Floor", "2nd Floor", "3rd Floor", "4th Floor"};
        floor = new JComboBox<>(floors);
        floor.setBounds(150, 145, 250, 28);
        add(floor);

        JLabel capacityLabel = new JLabel("Capacity:");
        capacityLabel.setBounds(25, 185, 120, 28);
        add(capacityLabel);

        String[] capacities = {"1 Guest", "2 Guests", "3 Guests", "4 Guests"};
        capacity = new JComboBox<>(capacities);
        capacity.setBounds(150, 185, 250, 28);
        add(capacity);

        JLabel tariffLabel = new JLabel("Tariff/Night:");
        tariffLabel.setBounds(25, 225, 120, 28);
        add(tariffLabel);

        tariff = new JTextField();
        tariff.setBounds(150, 225, 250, 28);
        add(tariff);

        JLabel amenitiesLabel = new JLabel("Amenities:");
        amenitiesLabel.setBounds(25, 265, 120, 28);
        add(amenitiesLabel);

        amenities = new JTextField();
        amenities.setBounds(150, 265, 250, 28);
        add(amenities);

        JPanel inventory = new JPanel(new GridLayout(2, 1));
        inventory.setBounds(425, 65, 190, 200);
        inventory.setBackground(new Color(230, 242, 255));

        suite = new JLabel("ROOM", JLabel.CENTER);
        suite.setFont(new Font("Arial", Font.BOLD, 28));
        suite.setForeground(Color.BLUE);

        roomInventory = new JLabel("ROOM INVENTORY", JLabel.CENTER);

        inventory.add(suite);
        inventory.add(roomInventory);
        add(inventory);

        JButton addButton = new JButton("+ Add");
        addButton.setBounds(20, 320, 190, 35);
        addButton.setBackground(new Color(35, 95, 220));
        addButton.setForeground(Color.WHITE);
        addButton.setFocusPainted(false);
        addButton.setOpaque(true);
        add(addButton);

        JButton updateButton = new JButton("Update");
        updateButton.setBounds(225, 320, 190, 35);
        updateButton.setBackground(new Color(0, 150, 140));
        updateButton.setForeground(Color.WHITE);
        updateButton.setFocusPainted(false);
        updateButton.setOpaque(true);
        add(updateButton);

        JButton resetButton = new JButton("Reset");
        resetButton.setBounds(430, 320, 190, 35);
        resetButton.setBackground(new Color(220, 40, 40));
        resetButton.setForeground(Color.WHITE);
        resetButton.setFocusPainted(false);
        resetButton.setOpaque(true);
        add(resetButton);

        roomNo.addActionListener(e -> loadExistingRoom());
        addButton.addActionListener(e -> handleAddRoom());
        updateButton.addActionListener(e -> handleUpdateRoom());

        resetButton.addActionListener(e -> {
            roomNo.setText("");
            tariff.setText("");
            amenities.setText("");
            roomType.setSelectedIndex(0);
            floor.setSelectedIndex(0);
            capacity.setSelectedIndex(0);
            updateTypeBadge();
        });

        roomType.addActionListener(e -> {
            updateTypeBadge();
            if (tariff.getText().trim().isEmpty()) {
                tariff.setText(String.valueOf(Math.round(
                        HotelData.defaultTariffForType((String) roomType.getSelectedItem())
                )));
            }
        });

        HotelData.addListener(dataListener);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                HotelData.removeListener(dataListener);
            }
        });

        updateTypeBadge();
        refreshInventorySummary();
        setVisible(true);
    }

    private void updateTypeBadge() {
        String selected = (String) roomType.getSelectedItem();
        suite.setText((selected != null && selected.contains("Suite")) ? "SUITE" : "ROOM");
    }

    private void refreshInventorySummary() {
        roomInventory.setText("<html><center>ROOM INVENTORY<br>Total: "
                + HotelData.getTotalRooms()
                + " | Free: " + HotelData.getAvailableRooms() + "</center></html>");
    }

    private void loadExistingRoom() {
        HotelData.Room existing = HotelData.findRoom(roomNo.getText());
        if (existing != null) {
            selectOrAddItem(roomType, existing.getRoomType());
            selectOrAddItem(floor, existing.getFloor());
            selectOrAddItem(capacity, existing.getCapacity());
            tariff.setText(String.valueOf(Math.round(existing.getTariff())));
            amenities.setText(existing.getAmenities());
            updateTypeBadge();
        }
    }

    private static void selectOrAddItem(JComboBox<String> combo, String value) {
        if (value == null || value.isBlank()) {
            return;
        }
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (value.equalsIgnoreCase(combo.getItemAt(i))) {
                combo.setSelectedIndex(i);
                return;
            }
        }
        combo.addItem(value);
        combo.setSelectedItem(value);
    }

    private Double parseValidTariff() {
        String raw = tariff.getText().trim();
        try {
            double value = Double.parseDouble(raw);
            if (value <= 0) {
                JOptionPane.showMessageDialog(this, "Tariff must be greater than zero.",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return null;
            }
            return value;
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid numeric tariff.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return null;
        }
    }

    private void handleAddRoom() {
        String rNo = roomNo.getText().trim().toUpperCase();
        if (rNo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a Room No.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Double rate = parseValidTariff();
        if (rate == null) {
            return;
        }

        HotelData.Room newRoom = new HotelData.Room(
                rNo,
                (String) roomType.getSelectedItem(),
                (String) floor.getSelectedItem(),
                (String) capacity.getSelectedItem(),
                rate,
                amenities.getText().trim(),
                "Available"
        );

        if (!HotelData.addRoom(newRoom)) {
            JOptionPane.showMessageDialog(this,
                    "Room " + rNo + " already exists! Click 'Update' to modify it or enter a new Room No.",
                    "Duplicate Room", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JOptionPane.showMessageDialog(this,
                "Room " + rNo + " added to inventory successfully!",
                "Room Added", JOptionPane.INFORMATION_MESSAGE);
    }

    private void handleUpdateRoom() {
        String rNo = roomNo.getText().trim().toUpperCase();
        if (rNo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a Room No. to update.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Double rate = parseValidTariff();
        if (rate == null) {
            return;
        }

        boolean updated = HotelData.updateRoom(
                rNo,
                (String) roomType.getSelectedItem(),
                (String) floor.getSelectedItem(),
                (String) capacity.getSelectedItem(),
                rate,
                amenities.getText().trim()
        );

        if (!updated) {
            JOptionPane.showMessageDialog(this,
                    "Room " + rNo + " was not found. Click '+ Add' to add it first.",
                    "Room Not Found", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JOptionPane.showMessageDialog(this,
                "Room " + rNo + " details updated successfully!",
                "Room Updated", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(RoomEntry::new);
    }
}