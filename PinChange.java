
package bankmanagementsystem;

import java.awt.*;
import java.awt.event.*;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.*;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import javax.swing.*;

public class PinChange extends JFrame implements ActionListener {

    String accountNo;

    JPasswordField oldPin, newPin, confirmPin;
    JButton changeButton, cancelButton;

    public PinChange(String accountNo) {

        this.accountNo = accountNo;

        setTitle("PIN Change");
        setSize(450, 350);
        setLocationRelativeTo(null);
        setLayout(null);

        JLabel heading = new JLabel("CHANGE ATM PIN");
        heading.setFont(new Font("Arial", Font.BOLD, 22));
        heading.setBounds(110, 25, 250, 30);
        add(heading);

        JLabel oldLabel = new JLabel("Current PIN:");
        oldLabel.setBounds(50, 90, 120, 30);
        add(oldLabel);

        oldPin = new JPasswordField();
        oldPin.setBounds(190, 90, 180, 30);
        add(oldPin);

        JLabel newLabel = new JLabel("New PIN:");
        newLabel.setBounds(50, 140, 120, 30);
        add(newLabel);

        newPin = new JPasswordField();
        newPin.setBounds(190, 140, 180, 30);
        add(newPin);

        JLabel confirmLabel = new JLabel("Confirm New PIN:");
        confirmLabel.setBounds(50, 190, 130, 30);
        add(confirmLabel);

        confirmPin = new JPasswordField();
        confirmPin.setBounds(190, 190, 180, 30);
        add(confirmPin);

        changeButton = new JButton("CHANGE PIN");
        changeButton.setBounds(70, 250, 140, 35);
        changeButton.addActionListener(this);
        add(changeButton);

        cancelButton = new JButton("CANCEL");
        cancelButton.setBounds(230, 250, 120, 35);
        cancelButton.addActionListener(this);
        add(cancelButton);

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setVisible(true);
    }

    // Generate salted PBKDF2 hash for the new PIN
    public static String hashPin(char[] pin) throws Exception {

        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);

        PBEKeySpec spec =
            new PBEKeySpec(pin, salt, 120000, 256);

        SecretKeyFactory factory =
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

        byte[] hash = factory.generateSecret(spec).getEncoded();

        spec.clearPassword();

        return Base64.getEncoder().encodeToString(salt)
            + ":"
            + Base64.getEncoder().encodeToString(hash);
    }

    // Verify the entered PIN against the stored hash
    public static boolean verifyPin(char[] pin, String storedHash)
            throws Exception {

        String[] parts = storedHash.split(":");

        if (parts.length != 2) {
            return false;
        }

        byte[] salt = Base64.getDecoder().decode(parts[0]);
        byte[] originalHash = Base64.getDecoder().decode(parts[1]);

        PBEKeySpec spec =
            new PBEKeySpec(pin, salt, 120000, 256);

        SecretKeyFactory factory =
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

        byte[] enteredHash = factory.generateSecret(spec).getEncoded();

        spec.clearPassword();

        return MessageDigest.isEqual(originalHash, enteredHash);
    }

    @Override
    public void actionPerformed(ActionEvent ae) {

        if (ae.getSource() == cancelButton) {
            dispose();
            return;
        }

        char[] current = oldPin.getPassword();
        char[] newValue = newPin.getPassword();
        char[] confirm = confirmPin.getPassword();

        try {

            // Validate PIN format
            if (current.length != 4 ||
                newValue.length != 4 ||
                confirm.length != 4) {

                JOptionPane.showMessageDialog(
                    this, "All PINs must contain exactly 4 digits."
                );
                return;
            }

            if (!isFourDigits(current) ||
                !isFourDigits(newValue) ||
                !isFourDigits(confirm)) {

                JOptionPane.showMessageDialog(
                    this, "PIN must contain only digits."
                );
                return;
            }

           if (java.util.Arrays.equals(newValue, current)) {
    JOptionPane.showMessageDialog(
        this, "New PIN must be different from current PIN."
    );
    return;
}

if (!java.util.Arrays.equals(newValue, confirm)) {
    JOptionPane.showMessageDialog(
        this, "New PIN and Confirm PIN do not match."
    );
    return;
}

            conn c = new conn();

            if (c.connection == null) {
                JOptionPane.showMessageDialog(
                    this, "Database connection failed."
                );
                return;
            }

            String query =
                "SELECT pin FROM accounts WHERE account_no = ?";

            PreparedStatement ps =
                c.connection.prepareStatement(query);

            ps.setString(1, accountNo);

            ResultSet rs = ps.executeQuery();

            if (!rs.next()) {
                JOptionPane.showMessageDialog(
                    this, "Account not found."
                );

                rs.close();
                ps.close();
                c.connection.close();
                return;
            }

            String storedHash = rs.getString("pin");

            rs.close();
            ps.close();

            if (!verifyPin(current, storedHash)) {

                JOptionPane.showMessageDialog(
                    this, "Incorrect current PIN."
                );

                c.connection.close();
                return;
            }

            String newHash = hashPin(newValue);

            String updateQuery =
                "UPDATE accounts SET pin = ? WHERE account_no = ?";

            PreparedStatement update =
                c.connection.prepareStatement(updateQuery);

            update.setString(1, newHash);
            update.setString(2, accountNo);

            int result = update.executeUpdate();

            update.close();
            c.connection.close();

            if (result > 0) {

                JOptionPane.showMessageDialog(
                    this, "PIN changed successfully!"
                );

                dispose();

            } else {

                JOptionPane.showMessageDialog(
                    this, "PIN change failed."
                );
            }

        } catch (Exception e) {

            e.printStackTrace();

            JOptionPane.showMessageDialog(
                this, "Error while changing PIN."
            );

        } finally {
            java.util.Arrays.fill(current, '\0');
            java.util.Arrays.fill(newValue, '\0');
            java.util.Arrays.fill(confirm, '\0');
        }
    }

    private boolean isFourDigits(char[] pin) {

        for (char ch : pin) {
            if (ch < '0' || ch > '9') {
                return false;
            }
        }

        return true;
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new PinChange("834902993207");
        });
    }
}
