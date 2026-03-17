import views.LoginFrame;

/**
 * Main — application entry point for Hall Symphony Inc Booking System.
 * Launches the LoginFrame on the Swing Event Dispatch Thread.
 *
 * Run: javac -d bin src/**&#47;*.java src/*.java   (compile)
 *       java -cp bin Main                          (run)
 */
public class Main {
    public static void main(String[] args) {
        // Set system look-and-feel for a native appearance
        try {
            javax.swing.UIManager.setLookAndFeel(
                javax.swing.UIManager.getSystemLookAndFeelClassName()
            );
        } catch (Exception e) {
            // Fallback to default Swing L&F
        }

        // Launch GUI on Event Dispatch Thread (EDT) — best practice for Swing
        javax.swing.SwingUtilities.invokeLater(() -> {
            LoginFrame login = new LoginFrame();
            login.setVisible(true);
        });
    }
}
