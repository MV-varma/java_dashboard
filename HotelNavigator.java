import javax.swing.*;
import java.awt.*;

/**
 * Coordinates navigation between all Swing frames without creating duplicate windows.
 */
public final class HotelNavigator {

    private static HOTEL_MANAGEMENT_DASHBOARD dashboardFrame;
    private static RoomEntry roomEntryFrame;
    private static GuestReg guestRegFrame;
    private static StaySchedule stayScheduleFrame;
    private static CheckedInGuestsBilling billingFrame;

    private HotelNavigator() {
    }

    public static void registerDashboard(HOTEL_MANAGEMENT_DASHBOARD dashboard) {
        dashboardFrame = dashboard;
    }

    public static void openDashboard() {
        if (isAlive(dashboardFrame)) {
            bringToFront(dashboardFrame);
        } else {
            dashboardFrame = new HOTEL_MANAGEMENT_DASHBOARD();
        }
    }

    public static void openRooms() {
        if (isAlive(roomEntryFrame)) {
            bringToFront(roomEntryFrame);
        } else {
            roomEntryFrame = new RoomEntry();
        }
    }

    public static void openGuests() {
        if (isAlive(guestRegFrame)) {
            bringToFront(guestRegFrame);
        } else {
            guestRegFrame = new GuestReg();
        }
    }

    public static void openStaySchedule() {
        openStaySchedule(null);
    }

    public static void openStaySchedule(String preselectedGuest) {
        if (isAlive(stayScheduleFrame)) {
            stayScheduleFrame.refreshOptions(preselectedGuest);
            bringToFront(stayScheduleFrame);
        } else {
            stayScheduleFrame = new StaySchedule(preselectedGuest);
        }
    }

    public static void openBilling() {
        if (isAlive(billingFrame)) {
            billingFrame.refreshBillingList();
            bringToFront(billingFrame);
        } else {
            billingFrame = new CheckedInGuestsBilling();
        }
    }

    public static void closeChildFrames() {
        Runnable closeChildren = () -> {
            disposeIfAlive(roomEntryFrame);
            disposeIfAlive(guestRegFrame);
            disposeIfAlive(stayScheduleFrame);
            disposeIfAlive(billingFrame);

            roomEntryFrame = null;
            guestRegFrame = null;
            stayScheduleFrame = null;
            billingFrame = null;
        };

        if (SwingUtilities.isEventDispatchThread()) {
            closeChildren.run();
        } else {
            SwingUtilities.invokeLater(closeChildren);
        }
    }

    public static void logoutToLogin() {
        Runnable closeAndLaunch = () -> {
            disposeIfAlive(roomEntryFrame);
            disposeIfAlive(guestRegFrame);
            disposeIfAlive(stayScheduleFrame);
            disposeIfAlive(billingFrame);
            disposeIfAlive(dashboardFrame);

            roomEntryFrame = null;
            guestRegFrame = null;
            stayScheduleFrame = null;
            billingFrame = null;
            dashboardFrame = null;

            new Login();
        };

        if (SwingUtilities.isEventDispatchThread()) {
            closeAndLaunch.run();
        } else {
            SwingUtilities.invokeLater(closeAndLaunch);
        }
    }

    private static boolean isAlive(JFrame frame) {
        return frame != null && frame.isDisplayable();
    }

    private static void bringToFront(JFrame frame) {
        if ((frame.getExtendedState() & Frame.ICONIFIED) != 0) {
            frame.setExtendedState(Frame.NORMAL);
        }
        frame.setVisible(true);
        frame.toFront();
        frame.requestFocus();
    }

    private static void disposeIfAlive(JFrame frame) {
        if (isAlive(frame)) {
            frame.dispose();
        }
    }
}