import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class StaySchedule extends JFrame {

    private static final DateTimeFormatter UI_DATE_FMT = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private final JComboBox<String> guest;
    private final JComboBox<String> room;
    private final JTextField in;
    private final JTextField out;
    private final JTextField rno;
    private boolean updatingOptions = false;
    private final Runnable dataListener = () -> SwingUtilities.invokeLater(() -> refreshOptions(null));

    public StaySchedule() {
        this(null);
    }

    public StaySchedule(String preselectedGuest) {
        setTitle("Stay Schedule");
        setSize(500, 365);
        setLayout(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel p = new JPanel();
        p.setBounds(20, 20, 450, 295);
        p.setBackground(new Color(230, 240, 255));
        p.setLayout(null);
        add(p);

        JLabel title = new JLabel("  Stay Schedule");
        title.setBounds(10, 10, 430, 28);
        title.setBackground(new Color(35, 75, 160));
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 15));
        title.setOpaque(true);
        p.add(title);

        JLabel l1 = new JLabel("Guest:");
        l1.setBounds(30, 50, 100, 25);
        p.add(l1);

        guest = new JComboBox<>();
        guest.setBounds(140, 50, 250, 25);
        p.add(guest);

        JLabel l2 = new JLabel("Room Type:");
        l2.setBounds(30, 85, 100, 25);
        p.add(l2);

        room = new JComboBox<>();
        room.setBounds(140, 85, 250, 25);
        p.add(room);

        LocalDate today = LocalDate.now();

        JLabel l3 = new JLabel("Check-In:");
        l3.setBounds(30, 120, 100, 25);
        p.add(l3);

        in = new JTextField(today.format(UI_DATE_FMT));
        in.setBounds(140, 120, 250, 25);
        p.add(in);

        JLabel l4 = new JLabel("Check-Out:");
        l4.setBounds(30, 155, 100, 25);
        p.add(l4);

        out = new JTextField(today.plusDays(1).format(UI_DATE_FMT));
        out.setBounds(140, 155, 250, 25);
        p.add(out);

        JLabel l5 = new JLabel("Room No.:");
        l5.setBounds(30, 190, 100, 25);
        p.add(l5);

        rno = new JTextField();
        rno.setBounds(140, 190, 250, 25);
        p.add(rno);

        JButton reserve = styleButton("Reserve", new Color(35, 75, 200), Color.WHITE);
        reserve.setBounds(140, 225, 110, 27);
        p.add(reserve);

        JButton reset = styleButton("Reset", new Color(200, 55, 55), Color.WHITE);
        reset.setBounds(270, 225, 110, 27);
        p.add(reset);

        JButton billingBtn = styleButton("View Billing ->", new Color(20, 120, 110), Color.WHITE);
        billingBtn.setBounds(140, 260, 240, 26);
        p.add(billingBtn);

        room.addActionListener(e -> {
            if (!updatingOptions) {
                suggestAvailableRoom();
            }
        });

        reserve.addActionListener(e -> handleReserve());

        reset.addActionListener(e -> {
            if (guest.getItemCount() > 0) guest.setSelectedIndex(0);
            if (room.getItemCount() > 0) room.setSelectedIndex(0);
            LocalDate now = LocalDate.now();
            in.setText(now.format(UI_DATE_FMT));
            out.setText(now.plusDays(1).format(UI_DATE_FMT));
            rno.setText("");
            suggestAvailableRoom();
        });

        billingBtn.addActionListener(e -> HotelNavigator.openBilling());

        HotelData.addListener(dataListener);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                HotelData.removeListener(dataListener);
            }
        });

        refreshOptions(preselectedGuest);
        suggestAvailableRoom();
        setVisible(true);
    }

    private static JButton styleButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        return btn;
    }

    public void refreshOptions(String preselectedGuest) {
        updatingOptions = true;
        try {
            String previousGuest = (preselectedGuest != null && !preselectedGuest.isEmpty())
                    ? preselectedGuest
                    : (String) guest.getSelectedItem();
            String previousRoomType = (String) room.getSelectedItem();

            guest.removeAllItems();
            for (String g : HotelData.getGuestNames()) {
                guest.addItem(g);
            }
            if (previousGuest != null) {
                guest.setSelectedItem(previousGuest);
            }

            room.removeAllItems();
            for (String rt : HotelData.getRoomTypes()) {
                room.addItem(rt);
            }
            if (previousRoomType != null) {
                room.setSelectedItem(previousRoomType);
            }
        } finally {
            updatingOptions = false;
        }
    }

    private void suggestAvailableRoom() {
        String selectedType = (String) room.getSelectedItem();
        String available = HotelData.findFirstAvailableRoomNo(selectedType);
        rno.setText(available);
    }

    private void handleReserve() {
        String selectedGuest = (String) guest.getSelectedItem();
        String selectedType = (String) room.getSelectedItem();
        String checkIn = in.getText().trim();
        String checkOut = out.getText().trim();
        String roomNo = rno.getText().trim();

        if (selectedGuest == null || selectedGuest.isEmpty()
                || checkIn.isEmpty() || checkOut.isEmpty() || roomNo.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please fill in Guest, Check-In, Check-Out, and Room No.",
                    "Validation Error",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String error = HotelData.reserveRoom(selectedGuest, selectedType, checkIn, checkOut, roomNo);
        if (error != null) {
            JOptionPane.showMessageDialog(
                    this,
                    error,
                    "Reservation Conflict",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        long nights = HotelData.calculateNights(checkIn, checkOut);
        HotelData.Room reservedRoom = HotelData.findRoom(roomNo);
        double rate = reservedRoom != null
                ? reservedRoom.getTariff()
                : HotelData.defaultTariffForType(selectedType);
        double total = nights * rate;

        JOptionPane.showMessageDialog(
                this,
                "Reservation Successful!\n\n"
                        + "Guest: " + selectedGuest + "\n"
                        + "Room: " + roomNo.toUpperCase() + " (" + selectedType + ")\n"
                        + "Stay: " + checkIn + " to " + checkOut + " (" + nights + " Nights)\n"
                        + "Total Folio: \u20B9 " + HotelData.formatRupees(total),
                "Booking Confirmed",
                JOptionPane.INFORMATION_MESSAGE
        );

        suggestAvailableRoom();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(StaySchedule::new);
    }
}