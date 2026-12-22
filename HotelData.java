import javax.swing.SwingUtilities;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * JDBC-backed data store linking all hotel GUI screens to MySQL.
 */
public final class HotelData {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final List<Runnable> LISTENERS = new ArrayList<>();

    public static final class Room {
        private final String roomNo;
        private String roomType;
        private String floor;
        private String capacity;
        private double tariff;
        private String amenities;
        private String status;

        public Room(String roomNo, String roomType, String floor, String capacity,
                    double tariff, String amenities, String status) {
            this.roomNo = roomNo;
            this.roomType = roomType;
            this.floor = floor;
            this.capacity = capacity;
            this.tariff = tariff;
            this.amenities = amenities;
            this.status = status;
        }

        public String getRoomNo() { return roomNo; }
        public String getRoomType() { return roomType; }
        public void setRoomType(String roomType) { this.roomType = roomType; }
        public String getFloor() { return floor; }
        public void setFloor(String floor) { this.floor = floor; }
        public String getCapacity() { return capacity; }
        public void setCapacity(String capacity) { this.capacity = capacity; }
        public double getTariff() { return tariff; }
        public void setTariff(double tariff) { this.tariff = tariff; }
        public String getAmenities() { return amenities; }
        public void setAmenities(String amenities) { this.amenities = amenities; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
    }

    public static final class Guest {
        private final String name;
        private final String email;
        private final String phone;
        private final String idProofType;
        private final String guestCount;
        private final String idFileName;

        public Guest(String name, String email, String phone, String idProofType,
                     String guestCount, String idFileName) {
            this.name = name;
            this.email = email;
            this.phone = phone;
            this.idProofType = idProofType;
            this.guestCount = guestCount;
            this.idFileName = idFileName;
        }

        public String getName() { return name; }
        public String getEmail() { return email; }
        public String getPhone() { return phone; }
        public String getIdProofType() { return idProofType; }
        public String getGuestCount() { return guestCount; }
        public String getIdFileName() { return idFileName; }
    }

    public static final class Booking {
        private final String guestName;
        private final String roomNo;
        private final String roomType;
        private final String checkIn;
        private final String checkOut;
        private final long nights;
        private final double totalBill;
        private String status;

        public Booking(String guestName, String roomNo, String roomType, String checkIn,
                       String checkOut, long nights, double totalBill, String status) {
            this.guestName = guestName;
            this.roomNo = roomNo;
            this.roomType = roomType;
            this.checkIn = checkIn;
            this.checkOut = checkOut;
            this.nights = nights;
            this.totalBill = totalBill;
            this.status = status;
        }

        public String getGuestName() { return guestName; }
        public String getRoomNo() { return roomNo; }
        public String getRoomType() { return roomType; }
        public String getCheckIn() { return checkIn; }
        public String getCheckOut() { return checkOut; }
        public long getNights() { return nights; }
        public double getTotalBill() { return totalBill; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
    }

    private HotelData() {
    }

    public static synchronized void addListener(Runnable listener) {
        if (listener != null && !LISTENERS.contains(listener)) {
            LISTENERS.add(listener);
        }
    }

    public static synchronized void removeListener(Runnable listener) {
        LISTENERS.remove(listener);
    }

    private static void notifyListeners() {
        List<Runnable> snapshot;
        synchronized (HotelData.class) {
            snapshot = new ArrayList<>(LISTENERS);
        }
        Runnable fire = () -> {
            for (Runnable r : snapshot) {
                r.run();
            }
        };
        if (SwingUtilities.isEventDispatchThread()) {
            fire.run();
        } else {
            SwingUtilities.invokeLater(fire);
        }
    }

    public static List<Room> getRooms() {
        String sql = "SELECT room_no, room_type, floor, capacity, tariff, amenities, status "
                + "FROM rooms ORDER BY room_no";
        List<Room> rooms = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rooms.add(mapRoom(rs));
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return Collections.unmodifiableList(rooms);
    }

    public static List<Guest> getGuests() {
        String sql = "SELECT name, email, phone, id_proof_type, guest_count, id_file_name "
                + "FROM guests ORDER BY name";
        List<Guest> guests = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                guests.add(new Guest(
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("phone"),
                        rs.getString("id_proof_type"),
                        rs.getString("guest_count"),
                        rs.getString("id_file_name")
                ));
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return Collections.unmodifiableList(guests);
    }

    public static List<Booking> getBookings() {
        String sql = "SELECT guest_name, room_no, room_type, check_in, check_out, nights, total_bill, status "
                + "FROM bookings ORDER BY id DESC";
        List<Booking> bookings = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                bookings.add(mapBooking(rs));
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return Collections.unmodifiableList(bookings);
    }

    public static List<Booking> getActiveBookings() {
        String sql = "SELECT guest_name, room_no, room_type, check_in, check_out, nights, total_bill, status "
                + "FROM bookings WHERE status = 'Checked-In' ORDER BY id DESC";
        List<Booking> active = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                active.add(mapBooking(rs));
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return active;
    }

    public static int getTotalRooms() {
        return queryInt("SELECT COUNT(*) FROM rooms");
    }

    public static int getAvailableRooms() {
        return queryInt("SELECT COUNT(*) FROM rooms WHERE LOWER(status) = 'available'");
    }

    public static int getOccupiedRooms() {
        return queryInt("SELECT COUNT(*) FROM rooms WHERE LOWER(status) = 'occupied'");
    }

    public static int getCheckOutsCount() {
        return queryInt("SELECT COUNT(*) FROM bookings WHERE LOWER(status) = 'checked-out'");
    }

    private static int queryInt(String sql) {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException ex) {
            ex.printStackTrace();
            return 0;
        }
    }

    public static Room findRoom(String roomNo) {
        if (roomNo == null || roomNo.isBlank()) return null;
        String sql = "SELECT room_no, room_type, floor, capacity, tariff, amenities, status "
                + "FROM rooms WHERE LOWER(room_no) = LOWER(?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, roomNo.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRoom(rs) : null;
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            return null;
        }
    }

    public static String findFirstAvailableRoomNo(String roomType) {
        List<String> available = getAvailableRoomNumbers(roomType);
        return available.isEmpty() ? "" : available.get(0);
    }

    public static List<String> getAvailableRoomNumbers(String roomType) {
        boolean filterType = roomType != null && !roomType.isBlank();
        String sql = filterType
                ? "SELECT room_no FROM rooms WHERE LOWER(status) = 'available' AND LOWER(room_type) = LOWER(?) ORDER BY room_no"
                : "SELECT room_no FROM rooms WHERE LOWER(status) = 'available' ORDER BY room_no";
        List<String> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (filterType) {
                ps.setString(1, roomType.trim());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(rs.getString("room_no"));
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return list;
    }

    public static boolean addRoom(Room room) {
        if (room == null || room.getRoomNo() == null || room.getRoomNo().isBlank()) {
            return false;
        }
        String sql = "INSERT INTO rooms (room_no, room_type, floor, capacity, tariff, amenities, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, room.getRoomNo().trim().toUpperCase());
            ps.setString(2, room.getRoomType());
            ps.setString(3, room.getFloor());
            ps.setString(4, room.getCapacity());
            ps.setBigDecimal(5, BigDecimal.valueOf(room.getTariff()));
            ps.setString(6, room.getAmenities());
            ps.setString(7, room.getStatus());
            ps.executeUpdate();
            notifyListeners();
            return true;
        } catch (SQLIntegrityConstraintViolationException dup) {
            return false;
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }

    public static boolean updateRoom(String roomNo, String roomType, String floor,
                                     String capacity, double tariff, String amenities) {
        if (roomNo == null || roomNo.isBlank()) return false;
        String sql = "UPDATE rooms SET room_type = ?, floor = ?, capacity = ?, tariff = ?, amenities = ? "
                + "WHERE LOWER(room_no) = LOWER(?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, roomType);
            ps.setString(2, floor);
            ps.setString(3, capacity);
            ps.setBigDecimal(4, BigDecimal.valueOf(tariff));
            ps.setString(5, amenities);
            ps.setString(6, roomNo.trim());
            int rows = ps.executeUpdate();
            if (rows > 0) {
                notifyListeners();
                return true;
            }
            return false;
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }

    public static boolean registerGuest(Guest guest) {
        if (guest == null || guest.getName() == null || guest.getName().isBlank()) {
            return false;
        }
        String sql = "INSERT INTO guests (name, email, phone, id_proof_type, guest_count, id_file_name) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, guest.getName().trim());
            ps.setString(2, guest.getEmail().trim());
            ps.setString(3, guest.getPhone().trim());
            ps.setString(4, guest.getIdProofType());
            ps.setString(5, guest.getGuestCount());
            ps.setString(6, guest.getIdFileName());
            ps.executeUpdate();
            notifyListeners();
            return true;
        } catch (SQLIntegrityConstraintViolationException dup) {
            return false;
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }

    public static List<String> getGuestNames() {
        List<String> names = new ArrayList<>();
        for (Guest g : getGuests()) {
            names.add(g.getName());
        }
        return names;
    }

    public static List<String> getRoomTypes() {
        Set<String> types = new LinkedHashSet<>();
        String sql = "SELECT DISTINCT room_type FROM rooms ORDER BY room_type";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String t = rs.getString("room_type");
                if (t != null && !t.isBlank()) {
                    types.add(t);
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return new ArrayList<>(types);
    }

    public static double defaultTariffForType(String roomType) {
        if (roomType == null || roomType.isBlank()) return 0;
        String sql = "SELECT AVG(tariff) FROM rooms WHERE LOWER(room_type) = LOWER(?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, roomType.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble(1);
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return 0;
    }

    public static long calculateNights(String checkInStr, String checkOutStr) {
        try {
            LocalDate inDate = LocalDate.parse(checkInStr.trim(), DATE_FMT);
            LocalDate outDate = LocalDate.parse(checkOutStr.trim(), DATE_FMT);
            long days = ChronoUnit.DAYS.between(inDate, outDate);
            return days > 0 ? days : -1;
        } catch (DateTimeParseException ex) {
            return -1;
        }
    }

    public static String reserveRoom(String guestName, String roomType,
                                     String checkIn, String checkOut, String roomNo) {
        if (guestName == null || guestName.isBlank() || roomNo == null || roomNo.isBlank()) {
            return "Guest name and room number are required.";
        }
        long nights = calculateNights(checkIn, checkOut);
        if (nights <= 0) {
            return "Please enter valid dates in dd-MM-yyyy format (Check-Out must be after Check-In).";
        }

        String cleanGuest = guestName.trim();
        String cleanRoomNo = roomNo.trim().toUpperCase();

        String selectRoomSql = "SELECT room_no, room_type, tariff, status FROM rooms WHERE room_no = ? FOR UPDATE";
        String activeBookingSql = "SELECT guest_name FROM bookings WHERE room_no = ? AND status = 'Checked-In' LIMIT 1";
        String insertRoomSql = "INSERT INTO rooms (room_no, room_type, floor, capacity, tariff, amenities, status) "
                + "VALUES (?, ?, '1st Floor', '2 Guests', ?, 'Wi-Fi, AC', 'Occupied')";
        String occupyRoomSql = "UPDATE rooms SET status = 'Occupied' WHERE room_no = ?";
        String insertBookingSql = "INSERT INTO bookings (guest_name, room_no, room_type, check_in, check_out, nights, total_bill, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, 'Checked-In')";

        try (Connection conn = DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false);
            try {
                BigDecimal tariff;
                String effectiveType = roomType;
                boolean roomExists = false;
                String roomStatus = null;

                try (PreparedStatement ps = conn.prepareStatement(selectRoomSql)) {
                    ps.setString(1, cleanRoomNo);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            roomExists = true;
                            effectiveType = rs.getString("room_type");
                            tariff = rs.getBigDecimal("tariff");
                            roomStatus = rs.getString("status");
                        } else {
                            tariff = BigDecimal.valueOf(defaultTariffForType(roomType));
                        }
                    }
                }

                if (roomExists && "Occupied".equalsIgnoreCase(roomStatus)) {
                    try (PreparedStatement ps = conn.prepareStatement(activeBookingSql)) {
                        ps.setString(1, cleanRoomNo);
                        try (ResultSet rs = ps.executeQuery()) {
                            if (rs.next()) {
                                conn.rollback();
                                return "Room " + cleanRoomNo + " is currently occupied by " + rs.getString("guest_name")
                                        + ". Choose an available room or check out the current guest first.";
                            }
                        }
                    }
                }

                if (!roomExists) {
                    try (PreparedStatement ps = conn.prepareStatement(insertRoomSql)) {
                        ps.setString(1, cleanRoomNo);
                        ps.setString(2, effectiveType);
                        ps.setBigDecimal(3, tariff);
                        ps.executeUpdate();
                    }
                } else {
                    try (PreparedStatement ps = conn.prepareStatement(occupyRoomSql)) {
                        ps.setString(1, cleanRoomNo);
                        ps.executeUpdate();
                    }
                }

                BigDecimal totalBill = tariff.multiply(BigDecimal.valueOf(nights));
                try (PreparedStatement ps = conn.prepareStatement(insertBookingSql)) {
                    ps.setString(1, cleanGuest);
                    ps.setString(2, cleanRoomNo);
                    ps.setString(3, effectiveType);
                    ps.setString(4, checkIn.trim());
                    ps.setString(5, checkOut.trim());
                    ps.setLong(6, nights);
                    ps.setBigDecimal(7, totalBill);
                    ps.executeUpdate();
                }

                conn.commit();
                notifyListeners();
                return null;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            return "Database error while reserving room: " + ex.getMessage();
        }
    }

    public static boolean checkOutBooking(String guestName, String roomNo) {
        if (guestName == null || roomNo == null) return false;
        String updateBooking = "UPDATE bookings SET status = 'Checked-Out' "
                + "WHERE status = 'Checked-In' AND LOWER(guest_name) = LOWER(?) AND LOWER(room_no) = LOWER(?)";
        String updateRoom = "UPDATE rooms SET status = 'Available' WHERE LOWER(room_no) = LOWER(?)";

        try (Connection conn = DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int updated;
                try (PreparedStatement psBooking = conn.prepareStatement(updateBooking)) {
                    psBooking.setString(1, guestName.trim());
                    psBooking.setString(2, roomNo.trim());
                    updated = psBooking.executeUpdate();
                }
                if (updated == 0) {
                    conn.rollback();
                    return false;
                }
                try (PreparedStatement psRoom = conn.prepareStatement(updateRoom)) {
                    psRoom.setString(1, roomNo.trim());
                    psRoom.executeUpdate();
                }
                conn.commit();
                notifyListeners();
                return true;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }

    public static String formatRupees(double amount) {
        long rounded = Math.round(amount);
        return String.format("%,d", rounded);
    }

    private static Room mapRoom(ResultSet rs) throws SQLException {
        return new Room(
                rs.getString("room_no"),
                rs.getString("room_type"),
                rs.getString("floor"),
                rs.getString("capacity"),
                rs.getDouble("tariff"),
                rs.getString("amenities"),
                rs.getString("status")
        );
    }

    private static Booking mapBooking(ResultSet rs) throws SQLException {
        return new Booking(
                rs.getString("guest_name"),
                rs.getString("room_no"),
                rs.getString("room_type"),
                rs.getString("check_in"),
                rs.getString("check_out"),
                rs.getLong("nights"),
                rs.getDouble("total_bill"),
                rs.getString("status")
        );
    }
}