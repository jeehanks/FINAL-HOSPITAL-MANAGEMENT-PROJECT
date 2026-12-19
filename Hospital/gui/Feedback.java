package gui;

import exceptions.ExternalServiceException;
import exceptions.PersistenceException;
import exceptions.UnauthorizedException;
import exceptions.ValidationException;

import javax.swing.JLabel;
import javax.swing.JOptionPane;
import java.awt.Component;

/**
 * Clear messages for the user. Screens never show raw stack traces.
 * Also contains StatusBar, the small success/error line at the bottom of each screen.
 */
public final class Feedback {

    private Feedback() {
    }

    /** Turns any exception into a friendly text. */
    public static String messageFor(Exception e) {
        if (e instanceof ValidationException v) {
            return "Please fix the following:\n- " + String.join("\n- ", v.getErrors());
        }
        if (e instanceof UnauthorizedException) {
            return "Not allowed: " + e.getMessage();
        }
        if (e instanceof PersistenceException) {
            return e.getMessage();
        }
        if (e instanceof ExternalServiceException) {
            return "External service problem: " + e.getMessage();
        }
        return e.getMessage() == null ? "Unexpected error." : e.getMessage();
    }

    public static void error(Component parent, Exception e) {
        JOptionPane.showMessageDialog(parent, messageFor(e), "Cannot complete the operation",
                JOptionPane.ERROR_MESSAGE);
    }

    public static void warn(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Please check", JOptionPane.WARNING_MESSAGE);
    }

    public static boolean confirm(Component parent, String message, String title) {
        return JOptionPane.showConfirmDialog(parent, message, title, JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    /** Colored one-line message at the bottom of a screen. */
    public static class StatusBar extends JLabel {
        private static final long serialVersionUID = 1L;

        public StatusBar() {
            super(" ");
            setFont(GuiTheme.BASE);
            setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 6, 4, 6));
        }

        public void success(String text) {
            setForeground(GuiTheme.SUCCESS);
            setText("\u2714 " + text);
        }

        public void error(String text) {
            setForeground(GuiTheme.ERROR);
            setText("\u2716 " + text.replace('\n', ' '));
        }

        public void info(String text) {
            setForeground(GuiTheme.MUTED);
            setText(text);
        }
    }
}
