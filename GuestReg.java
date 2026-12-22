import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.net.URL;

public class GuestReg extends JFrame {
    private final JTextField name;
    private final JTextField email;
    private final JTextField phone;
    private final JTextField fileName;
    private final JComboBox<String> idProof;
    private final JComboBox<String> guests;
    private String lastRegisteredGuest;

    public GuestReg() {
        setTitle("Guest Registration");
        setSize(650, 420);
        setLocationRelativeTo(null);
        setLayout(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        getContentPane().setBackground(Color.WHITE);

        JLabel header = new JLabel("  Guest Registration");
        header.setBounds(10, 10, 615, 35);
        header.setOpaque(true);
        header.setBackground(new Color(10, 65, 180));
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Arial", Font.BOLD, 18));
        add(header);

        JLabel nameL = new JLabel("Name:");
        nameL.setBounds(27, 50, 65, 35);
        add(nameL);

        JLabel emailL = new JLabel("Email:");
        emailL.setBounds(27, 80, 65, 35);
        add(emailL);

        JLabel phoneL = new JLabel("Phone:");
        phoneL.setBounds(27, 110, 65, 35);
        add(phoneL);

        name = new JTextField();
        name.setBounds(100, 50, 270, 28);
        add(name);

        email = new JTextField();
        email.setBounds(100, 80, 270, 28);
        add(email);

        phone = new JTextField();
        phone.setBounds(100, 110, 270, 28);
        add(phone);

        JLabel idPL = new JLabel("ID Type:");
        idPL.setBounds(27, 140, 65, 35);
        add(idPL);
        String[] proofs = {"Aadhaar Card", "Passport", "PAN Card", "Driving License"};
        idProof = new JComboBox<>(proofs);
        idProof.setBounds(100, 145, 270, 28);
        add(idProof);

        JLabel guestL = new JLabel("Guests:");
        guestL.setBounds(27, 180, 65, 35);
        add(guestL);
        String[] guestOptions = {"1 Adult", "2 Adult", "3 Adult", "4 Adult", "More than 4"};
        guests = new JComboBox<>(guestOptions);
        guests.setBounds(100, 180, 270, 28);
        add(guests);

        JLabel scanId = new JLabel("ID Proof:");
        scanId.setBounds(27, 210, 65, 30);
        add(scanId);

        JButton chooseFile = new JButton("Choose File");
        chooseFile.setBounds(100, 210, 115, 28);
        add(chooseFile);

        fileName = new JTextField();
        fileName.setBounds(220, 214, 150, 22);
        fileName.setEditable(false);
        add(fileName);

        JButton registerBtn = styleButton("Register", new Color(43, 199, 253), Color.BLACK);
        registerBtn.setBounds(140, 260, 110, 28);
        add(registerBtn);

        JButton resetBtn = styleButton("Reset", Color.RED, Color.WHITE);
        resetBtn.setBounds(400, 260, 110, 28);
        add(resetBtn);

        JButton bookStayBtn = styleButton("Book Stay ->", new Color(10, 65, 180), Color.WHITE);
        bookStayBtn.setBounds(140, 305, 130, 28);
        add(bookStayBtn);

        JButton closeBtn = new JButton("Close");
        closeBtn.setBounds(400, 305, 110, 28);
        add(closeBtn);

        ImageIcon icon = loadGuestIcon();
        if (icon != null && icon.getIconWidth() > 0) {
            Image scaledImage = icon.getImage().getScaledInstance(150, 150, Image.SCALE_SMOOTH);
            JLabel label = new JLabel(new ImageIcon(scaledImage));
            label.setBounds(430, 60, 150, 150);
            add(label);
        }

        JLabel guestGreeting = new JLabel("Hi, Guest!!");
        guestGreeting.setBounds(470, 220, 100, 35);
        add(guestGreeting);

        chooseFile.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                File selectedFile = chooser.getSelectedFile();
                fileName.setText(selectedFile.getName());
            }
        });

        registerBtn.addActionListener(e -> handleRegister());

        resetBtn.addActionListener(e -> {
            name.setText("");
            email.setText("");
            phone.setText("");
            fileName.setText("");
            idProof.setSelectedIndex(0);
            guests.setSelectedIndex(0);
            lastRegisteredGuest = null;
            JOptionPane.showMessageDialog(this, "All fields have been reset!");
        });

        bookStayBtn.addActionListener(e -> {
            String targetGuest = (lastRegisteredGuest != null && !lastRegisteredGuest.isEmpty())
                    ? lastRegisteredGuest
                    : name.getText().trim();
            HotelNavigator.openStaySchedule(targetGuest.isEmpty() ? null : targetGuest);
        });

        closeBtn.addActionListener(e -> dispose());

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

    private void handleRegister() {
        String n = name.getText().trim();
        String em = email.getText().trim();
        String ph = phone.getText().trim();

        if (n.isEmpty() || em.isEmpty() || ph.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all the fields!",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!em.matches("^[\\w.-]+@[\\w.-]+\\.\\w{2,}$")) {
            JOptionPane.showMessageDialog(this, "Please enter a valid email address!",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!ph.matches("^\\+?[0-9]{7,15}$")) {
            JOptionPane.showMessageDialog(this, "Please enter a valid phone number (7–15 digits).",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String proofType = (String) idProof.getSelectedItem();
        String guestCount = (String) guests.getSelectedItem();
        String docName = fileName.getText().trim();

        HotelData.Guest newGuest = new HotelData.Guest(n, em, ph, proofType, guestCount, docName);
        boolean added = HotelData.registerGuest(newGuest);
        lastRegisteredGuest = n;

        if (!added) {
            JOptionPane.showMessageDialog(
                    this,
                    "Guest \"" + n + "\" is already registered!\nYou can proceed directly to Stay Schedule.",
                    "Already Registered",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        JOptionPane.showMessageDialog(
                this,
                "Registration Successful!\n\n"
                        + "Name: " + n
                        + "\nEmail: " + em
                        + "\nPhone: " + ph
                        + "\nID Proof: " + proofType
                        + "\nGuests: " + guestCount
                        + "\nFile: " + docName
                        + "\n\nGuest added to Stay Schedule dropdown.",
                "Registration Details",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private ImageIcon loadGuestIcon() {
        String configuredPath = System.getenv("HOTEL_GUEST_ICON");
        if (configuredPath != null && !configuredPath.isBlank()) {
            File envFile = new File(configuredPath.trim());
            if (envFile.exists()) {
                return new ImageIcon(envFile.getAbsolutePath());
            }
        }
        File direct = new File("image.png");
        if (direct.exists()) {
            return new ImageIcon(direct.getAbsolutePath());
        }
        URL resource = GuestReg.class.getResource("image.png");
        return resource != null ? new ImageIcon(resource) : null;
    }

    public static void main(String[] arg) {
        SwingUtilities.invokeLater(GuestReg::new);
    }
}