import javax.swing.*;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;

public class HOTEL_MANAGEMENT_DASHBOARD extends JFrame {

    private static final Color ACTIVE_NAV_BG = new Color(220, 235, 255);

    private final JLabel totalRoomsValue;
    private final JLabel availableValue;
    private final JLabel occupiedValue;
    private final JLabel checkOutsValue;

    private final JButton dashboardBtn;
    private final JButton bookingsBtn;

    private final CardLayout contentCardLayout;
    private final JPanel contentPanel;

    private DefaultTableModel roomsTableModel;
    private DefaultTableModel bookingsTableModel;
    private JTable bookingsTable;

    private volatile boolean refreshing;
    private final Runnable dataListener = () -> SwingUtilities.invokeLater(this::refreshDashboard);

    public HOTEL_MANAGEMENT_DASHBOARD() {
        setTitle("Hotel Dashboard");
        setSize(1020, 610);
        setResizable(false);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(null);
        getContentPane().setBackground(Color.WHITE);

        JLabel header = new JLabel("  Hotel Management System");
        header.setBounds(10, 10, 984, 45);
        header.setOpaque(true);
        header.setBackground(new Color(24, 78, 161));
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Arial", Font.BOLD, 22));
        add(header);

        JPanel sidebar = new JPanel(new GridLayout(7, 1, 5, 10));
        sidebar.setBounds(10, 65, 200, 495);
        sidebar.setBackground(Color.WHITE);
        add(sidebar);

        dashboardBtn = createNavButton("Dashboard");
        JButton rooms = createNavButton("Rooms");
        JButton guests = createNavButton("Guests");
        bookingsBtn = createNavButton("Bookings");
        JButton schedule = createNavButton("Stay Schedule");
        JButton invoices = createNavButton("Invoices");
        JButton logout = createNavButton("Logout");

        sidebar.add(dashboardBtn);
        sidebar.add(rooms);
        sidebar.add(guests);
        sidebar.add(bookingsBtn);
        sidebar.add(schedule);
        sidebar.add(invoices);
        sidebar.add(logout);

        JLabel banner = new JLabel(
                "<html><center>Hospitality Made Effortless<br>"
                        + "<small>Seamless room allocation, guest check-ins, "
                        + "and folio billing</small></center></html>",
                JLabel.CENTER
        );
        banner.setBounds(225, 65, 769, 120);
        banner.setOpaque(true);
        banner.setBackground(new Color(235, 238, 244));
        banner.setFont(new Font("Arial", Font.BOLD, 25));
        add(banner);

        totalRoomsValue = addCard("Total Rooms", "0", new Color(190, 220, 255), 225);
        availableValue = addCard("Available", "0", new Color(185, 245, 205), 423);
        occupiedValue = addCard("Occupied", "0", new Color(255, 220, 180), 621);
        checkOutsValue = addCard("Check-Outs", "0", new Color(230, 210, 250), 819);

        contentCardLayout = new CardLayout();
        contentPanel = new JPanel(contentCardLayout);
        contentPanel.setBounds(225, 325, 769, 235);
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setBorder(new LineBorder(new Color(220, 225, 235), 1));
        contentPanel.add(createOverviewPanel(), "OVERVIEW");
        contentPanel.add(createBookingsPanel(), "BOOKINGS");
        add(contentPanel);

        dashboardBtn.addActionListener(e -> showOverviewTab());
        rooms.addActionListener(e -> HotelNavigator.openRooms());
        guests.addActionListener(e -> HotelNavigator.openGuests());
        bookingsBtn.addActionListener(e -> showBookingsTab());
        schedule.addActionListener(e -> HotelNavigator.openStaySchedule());
        invoices.addActionListener(e -> HotelNavigator.openBilling());
        logout.addActionListener(e -> handleLogout());

        HotelNavigator.registerDashboard(this);
        HotelData.addListener(dataListener);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                HotelData.removeListener(dataListener);
                HotelNavigator.closeChildFrames();
            }
        });

        refreshDashboard();
        showOverviewTab();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JButton createNavButton(String text) {
        JButton btn = new JButton(text);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        return btn;
    }

    private JLabel addCard(String title, String value, Color color, int x) {
        JPanel card = new JPanel(new GridLayout(2, 1));
        card.setBounds(x, 200, 175, 110);
        card.setBackground(color);
        card.setBorder(new LineBorder(color.darker(), 1));

        JLabel heading = new JLabel(title, JLabel.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 15));

        JLabel number = new JLabel(value, JLabel.CENTER);
        number.setFont(new Font("Arial", Font.BOLD, 35));

        card.add(heading);
        card.add(number);
        add(card);
        return number;
    }

    private JPanel createOverviewPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Color.WHITE);
        JLabel title = new JLabel("Room Inventory & Availability");
        title.setFont(new Font("Arial", Font.BOLD, 15));
        topBar.add(title, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setBackground(Color.WHITE);
        JButton addRoomBtn = new JButton("+ Add Room");
        JButton addGuestBtn = new JButton("+ Register Guest");
        JButton newBookingBtn = new JButton("New Booking");
        addRoomBtn.addActionListener(e -> HotelNavigator.openRooms());
        addGuestBtn.addActionListener(e -> HotelNavigator.openGuests());
        newBookingBtn.addActionListener(e -> HotelNavigator.openStaySchedule());
        actions.add(addRoomBtn);
        actions.add(addGuestBtn);
        actions.add(newBookingBtn);
        topBar.add(actions, BorderLayout.EAST);

        roomsTableModel = createReadOnlyModel(new String[]{
                "Room No", "Room Type", "Floor", "Capacity", "Tariff (\u20B9)", "Amenities", "Status"
        });
        JTable roomsTable = new JTable(roomsTableModel);
        roomsTable.setRowHeight(24);
        roomsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        panel.add(topBar, BorderLayout.NORTH);
        panel.add(new JScrollPane(roomsTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createBookingsPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Color.WHITE);
        JLabel title = new JLabel("Bookings & Active Stays");
        title.setFont(new Font("Arial", Font.BOLD, 15));
        topBar.add(title, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setBackground(Color.WHITE);
        JButton newReserveBtn = new JButton("New Reservation");
        JButton checkOutBtn = new JButton("Check-Out Selected");
        JButton openBillingBtn = new JButton("Open Billing");

        newReserveBtn.addActionListener(e -> HotelNavigator.openStaySchedule());
        checkOutBtn.addActionListener(e -> checkOutSelectedRow());
        openBillingBtn.addActionListener(e -> HotelNavigator.openBilling());

        actions.add(newReserveBtn);
        actions.add(checkOutBtn);
        actions.add(openBillingBtn);
        topBar.add(actions, BorderLayout.EAST);

        bookingsTableModel = createReadOnlyModel(new String[]{
                "Guest", "Room No", "Room Type", "Check-In", "Check-Out", "Nights", "Bill (\u20B9)", "Status"
        });
        bookingsTable = new JTable(bookingsTableModel);
        bookingsTable.setRowHeight(24);
        bookingsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        panel.add(topBar, BorderLayout.NORTH);
        panel.add(new JScrollPane(bookingsTable), BorderLayout.CENTER);
        return panel;
    }

    private DefaultTableModel createReadOnlyModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private void showOverviewTab() {
        contentCardLayout.show(contentPanel, "OVERVIEW");
        dashboardBtn.setBackground(ACTIVE_NAV_BG);
        bookingsBtn.setBackground(UIManager.getColor("Button.background"));
    }

    private void showBookingsTab() {
        contentCardLayout.show(contentPanel, "BOOKINGS");
        bookingsBtn.setBackground(ACTIVE_NAV_BG);
        dashboardBtn.setBackground(UIManager.getColor("Button.background"));
    }

    private void checkOutSelectedRow() {
        int row = bookingsTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this,
                    "Please select a Checked-In booking row first.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String guestName = String.valueOf(bookingsTableModel.getValueAt(row, 0));
        String roomNo = String.valueOf(bookingsTableModel.getValueAt(row, 1));
        String status = String.valueOf(bookingsTableModel.getValueAt(row, 7));

        if (!"Checked-In".equalsIgnoreCase(status)) {
            JOptionPane.showMessageDialog(this,
                    guestName + " is already checked out.",
                    "Check-Out", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        if (HotelData.checkOutBooking(guestName, roomNo)) {
            JOptionPane.showMessageDialog(this,
                    guestName + " checked out from " + roomNo + ". Room is now Available.",
                    "Check-Out Completed", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this,
                    "Could not complete check-out for " + guestName + " (Room " + roomNo + ").",
                    "Check-Out Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleLogout() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to logout?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm == JOptionPane.YES_OPTION) {
            HotelNavigator.logoutToLogin();
        }
    }

    private record DashboardSnapshot(
            int totalRooms,
            int availableRooms,
            int occupiedRooms,
            int checkOutsCount,
            List<HotelData.Room> rooms,
            List<HotelData.Booking> bookings
    ) {}

    public void refreshDashboard() {
        if (refreshing) {
            return;
        }
        refreshing = true;

        new SwingWorker<DashboardSnapshot, Void>() {
            @Override
            protected DashboardSnapshot doInBackground() {
                return new DashboardSnapshot(
                        HotelData.getTotalRooms(),
                        HotelData.getAvailableRooms(),
                        HotelData.getOccupiedRooms(),
                        HotelData.getCheckOutsCount(),
                        HotelData.getRooms(),
                        HotelData.getBookings()
                );
            }

            @Override
            protected void done() {
                try {
                    DashboardSnapshot snap = get();
                    totalRoomsValue.setText(String.valueOf(snap.totalRooms()));
                    availableValue.setText(String.valueOf(snap.availableRooms()));
                    occupiedValue.setText(String.valueOf(snap.occupiedRooms()));
                    checkOutsValue.setText(String.valueOf(snap.checkOutsCount()));

                    roomsTableModel.setRowCount(0);
                    for (HotelData.Room r : snap.rooms()) {
                        roomsTableModel.addRow(new Object[]{
                                r.getRoomNo(),
                                r.getRoomType(),
                                r.getFloor(),
                                r.getCapacity(),
                                HotelData.formatRupees(r.getTariff()),
                                r.getAmenities(),
                                r.getStatus()
                        });
                    }

                    bookingsTableModel.setRowCount(0);
                    for (HotelData.Booking b : snap.bookings()) {
                        bookingsTableModel.addRow(new Object[]{
                                b.getGuestName(),
                                b.getRoomNo(),
                                b.getRoomType(),
                                b.getCheckIn(),
                                b.getCheckOut(),
                                b.getNights(),
                                HotelData.formatRupees(b.getTotalBill()),
                                b.getStatus()
                        });
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                } finally {
                    refreshing = false;
                }
            }
        }.execute();
    }

    public static void main(String[] cp) {
        SwingUtilities.invokeLater(HOTEL_MANAGEMENT_DASHBOARD::new);
    }
}