import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;

public class CheckedInGuestsBilling extends JFrame {

    private final JPanel guestListContainer;
    private final Runnable dataListener = () -> SwingUtilities.invokeLater(this::refreshBillingList);

    public CheckedInGuestsBilling() {
        setTitle("Checked-In Guests & Billing");
        setSize(860, 330);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        Color headerBlue = new Color(20, 70, 180);
        Color buttonBlue = new Color(25, 85, 200);
        Color borderGray = new Color(210, 215, 225);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(new EmptyBorder(10, 12, 16, 12));

        // 1. Top Blue Header Bar
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        headerPanel.setBackground(headerBlue);
        JLabel headerLabel = new JLabel("\u2605 Checked-In Guests & Billing");
        headerLabel.setForeground(Color.WHITE);
        headerLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        headerPanel.add(headerLabel);

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // 2. Center Body Area (Left Star | Middle Card | Right Buttons)
        JPanel bodyPanel = new JPanel(new BorderLayout(24, 0));
        bodyPanel.setBackground(Color.WHITE);
        bodyPanel.setBorder(new EmptyBorder(18, 22, 12, 18));

        // --- Left Section: Star Icon + Label ---
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBackground(Color.WHITE);

        StarPanel star = new StarPanel();
        star.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel summaryLabel = new JLabel("<html><center>Active Stays<br>&amp; Summary</center></html>");
        summaryLabel.setForeground(headerBlue);
        summaryLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        summaryLabel.setHorizontalAlignment(SwingConstants.CENTER);
        summaryLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        leftPanel.add(Box.createVerticalGlue());
        leftPanel.add(star);
        leftPanel.add(Box.createVerticalStrut(6));
        leftPanel.add(summaryLabel);
        leftPanel.add(Box.createVerticalGlue());

        bodyPanel.add(leftPanel, BorderLayout.WEST);

        // --- Center Section: Guest List Card ---
        JPanel cardPanel = new JPanel(new BorderLayout(0, 12));
        cardPanel.setBackground(Color.WHITE);
        cardPanel.setBorder(new CompoundBorder(
                new LineBorder(borderGray, 1, true),
                new EmptyBorder(16, 22, 16, 22)
        ));

        JLabel cardTitle = new JLabel("Current Guests & Folios");
        cardTitle.setFont(new Font("SansSerif", Font.BOLD, 15));
        cardTitle.setForeground(new Color(30, 30, 30));
        cardPanel.add(cardTitle, BorderLayout.NORTH);

        guestListContainer = new JPanel();
        guestListContainer.setLayout(new BoxLayout(guestListContainer, BoxLayout.Y_AXIS));
        guestListContainer.setBackground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(guestListContainer);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(Color.WHITE);
        cardPanel.add(scrollPane, BorderLayout.CENTER);

        bodyPanel.add(cardPanel, BorderLayout.CENTER);

        // --- Right Section: Action Buttons ---
        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setBackground(Color.WHITE);

        JButton reportButton = createActionButton(
                "View Report", createBarChartIcon(), buttonBlue, Color.WHITE, 13, 42
        );
        reportButton.addActionListener(e -> showBillingReport());

        JButton checkOutButton = createActionButton(
                "Check-Out Guest", null, new Color(0, 140, 110), Color.WHITE, 13, 38
        );
        checkOutButton.addActionListener(e -> handleCheckOut());

        JButton newBookingButton = createActionButton(
                "New Booking", null, new Color(235, 240, 250), headerBlue, 12, 34
        );
        newBookingButton.addActionListener(e -> HotelNavigator.openStaySchedule());

        rightPanel.add(Box.createVerticalGlue());
        rightPanel.add(reportButton);
        rightPanel.add(Box.createVerticalStrut(10));
        rightPanel.add(checkOutButton);
        rightPanel.add(Box.createVerticalStrut(10));
        rightPanel.add(newBookingButton);
        rightPanel.add(Box.createVerticalGlue());

        bodyPanel.add(rightPanel, BorderLayout.EAST);

        mainPanel.add(bodyPanel, BorderLayout.CENTER);
        add(mainPanel);

        HotelData.addListener(dataListener);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                HotelData.removeListener(dataListener);
            }
        });

        refreshBillingList();
        setVisible(true);
    }

    private static JButton createActionButton(String text, Icon icon, Color bg, Color fg, int fontSize, int height) {
        JButton btn = icon != null ? new JButton(text, icon) : new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(new Font("SansSerif", Font.BOLD, fontSize));
        if (icon != null) {
            btn.setIconTextGap(8);
        }
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setPreferredSize(new Dimension(150, height));
        btn.setMaximumSize(new Dimension(150, height));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public void refreshBillingList() {
        guestListContainer.removeAll();
        List<HotelData.Booking> active = HotelData.getActiveBookings();

        Font itemFont = new Font("SansSerif", Font.PLAIN, 14);
        Color itemColor = new Color(65, 70, 78);

        if (active.isEmpty()) {
            JLabel emptyLabel = new JLabel("No guests are currently checked in.");
            emptyLabel.setFont(itemFont);
            emptyLabel.setForeground(itemColor);
            guestListContainer.add(emptyLabel);
        } else {
            for (int i = 0; i < active.size(); i++) {
                HotelData.Booking b = active.get(i);
                String text = (i + 1) + ". " + b.getGuestName()
                        + " \u2014 " + b.getRoomType()
                        + " (" + b.getRoomNo() + ", " + b.getNights()
                        + (b.getNights() == 1 ? " Night" : " Nights")
                        + " | Bill: \u20B9 " + HotelData.formatRupees(b.getTotalBill()) + ")";
                JLabel item = new JLabel(text);
                item.setFont(itemFont);
                item.setForeground(itemColor);
                guestListContainer.add(item);
                if (i < active.size() - 1) {
                    guestListContainer.add(Box.createVerticalStrut(10));
                }
            }
        }

        guestListContainer.revalidate();
        guestListContainer.repaint();
    }

    private void showBillingReport() {
        List<HotelData.Booking> active = HotelData.getActiveBookings();
        int completedCheckOuts = HotelData.getCheckOutsCount();

        if (active.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Active Guests: 0\nTotal Check-Outs Completed: " + completedCheckOuts,
                    "Guest Billing Report",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        double totalAmount = 0;
        HotelData.Booking highest = active.get(0);
        StringBuilder details = new StringBuilder();
        for (HotelData.Booking b : active) {
            totalAmount += b.getTotalBill();
            if (b.getTotalBill() > highest.getTotalBill()) {
                highest = b;
            }
            details.append("\u2022 ").append(b.getGuestName())
                    .append(" (").append(b.getRoomNo()).append("): \u20B9 ")
                    .append(HotelData.formatRupees(b.getTotalBill())).append("\n");
        }

        JOptionPane.showMessageDialog(
                this,
                "Active Guests: " + active.size() + "\n"
                        + "Completed Check-Outs: " + completedCheckOuts + "\n\n"
                        + details
                        + "\nTotal Active Billing: \u20B9 " + HotelData.formatRupees(totalAmount) + "\n"
                        + "Pending Folio Highlight: " + highest.getGuestName()
                        + " (\u20B9 " + HotelData.formatRupees(highest.getTotalBill()) + ")",
                "Guest Billing Report",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void handleCheckOut() {
        List<HotelData.Booking> active = HotelData.getActiveBookings();
        if (active.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No active checked-in guests to check out.",
                    "Check-Out", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String[] choices = new String[active.size()];
        for (int i = 0; i < active.size(); i++) {
            HotelData.Booking b = active.get(i);
            choices[i] = b.getGuestName() + " \u2014 " + b.getRoomNo()
                    + " (\u20B9 " + HotelData.formatRupees(b.getTotalBill()) + ")";
        }

        String selected = (String) JOptionPane.showInputDialog(
                this,
                "Select guest to settle folio and check out:",
                "Guest Check-Out",
                JOptionPane.QUESTION_MESSAGE,
                null,
                choices,
                choices[0]
        );

        if (selected == null) {
            return;
        }

        for (int i = 0; i < choices.length; i++) {
            if (choices[i].equals(selected)) {
                HotelData.Booking target = active.get(i);
                boolean ok = HotelData.checkOutBooking(target.getGuestName(), target.getRoomNo());
                if (ok) {
                    JOptionPane.showMessageDialog(
                            this,
                            target.getGuestName() + " checked out of " + target.getRoomNo()
                                    + ".\nFolio Settled: \u20B9 " + HotelData.formatRupees(target.getTotalBill()),
                            "Check-Out Completed",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                } else {
                    JOptionPane.showMessageDialog(
                            this,
                            "Could not complete check-out for " + target.getGuestName()
                                    + " (" + target.getRoomNo() + ").",
                            "Check-Out Failed",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
                break;
            }
        }
    }

    private static class StarPanel extends JPanel {
        StarPanel() {
            setBackground(Color.WHITE);
            setPreferredSize(new Dimension(86, 76));
            setMaximumSize(new Dimension(86, 76));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int cx = 43, cy = 40;
                int outerRadius = 34;
                int innerRadius = 14;
                int[] xPoints = new int[10];
                int[] yPoints = new int[10];

                for (int i = 0; i < 10; i++) {
                    double angle = Math.toRadians(-90 + i * 36);
                    int r = (i % 2 == 0) ? outerRadius : innerRadius;
                    xPoints[i] = (int) Math.round(cx + r * Math.cos(angle));
                    yPoints[i] = (int) Math.round(cy + r * Math.sin(angle));
                }

                g2.setColor(new Color(245, 166, 35));
                g2.fillPolygon(xPoints, yPoints, 10);
                g2.setColor(new Color(200, 120, 0));
                g2.drawPolygon(xPoints, yPoints, 10);
            } finally {
                g2.dispose();
            }
        }
    }

    private static Icon createBarChartIcon() {
        return new Icon() {
            public int getIconWidth() { return 15; }
            public int getIconHeight() { return 14; }

            public void paintIcon(Component c, Graphics g, int x, int y) {
                g.setColor(Color.WHITE);
                g.fillRect(x, y, 15, 14);
                g.setColor(new Color(220, 60, 50));
                g.fillRect(x + 2, y + 6, 3, 6);
                g.setColor(new Color(40, 165, 80));
                g.fillRect(x + 6, y + 3, 3, 9);
                g.setColor(new Color(30, 100, 210));
                g.fillRect(x + 10, y + 5, 3, 7);
            }
        };
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(CheckedInGuestsBilling::new);
    }
}