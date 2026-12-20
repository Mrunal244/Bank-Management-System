
package bankmanagementsystem;

import java.awt.*;
import java.awt.event.*;
import java.security.SecureRandom;
import java.sql.*;
import java.util.Arrays;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import javax.swing.*;

public class AccountType extends JFrame implements ActionListener {

    String formno;

    JComboBox<String> accountType;
    JPasswordField pinField, confirmPinField;
    JButton createButton, cancelButton;

    SecureRandom random = new SecureRandom();

    AccountType(String formno) {

        this.formno = formno;

        setTitle("Create Bank Account");
        setSize(500, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        setLayout(new GridLayout(6, 2, 10, 15));

        JLabel heading = new JLabel("CREATE YOUR BANK ACCOUNT");
        heading.setFont(new Font("Arial", Font.BOLD, 18));

        add(heading);
        add(new JLabel(""));

        add(new JLabel("Select Account Type:"));

        String[] types = {
            "Savings Account",
            "Current Account"
        };

        accountType = new JComboBox<>(types);
        add(accountType);

        add(new JLabel("Create 4-Digit PIN:"));
        pinField = new JPasswordField();
        add(pinField);

        add(new JLabel("Confirm 4-Digit PIN:"));
        confirmPinField = new JPasswordField();
        add(confirmPinField);

        createButton = new JButton("Create Account");
        cancelButton = new JButton("Cancel");

        createButton.addActionListener(this);
        cancelButton.addActionListener(this);

        add(createButton);
        add(cancelButton);

        setVisible(true);
    }

    // Hash the PIN before saving it
    public static String hashPin(char[] pin) throws Exception {

        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);

        PBEKeySpec spec =
                new PBEKeySpec(pin, salt, 120000, 256);

        try {
            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance(
                            "PBKDF2WithHmacSHA256"
                    );

            byte[] hash = factory.generateSecret(spec).getEncoded();

            return Base64.getEncoder().encodeToString(salt)
                    + ":"
                    + Base64.getEncoder().encodeToString(hash);

        } finally {
            spec.clearPassword();
        }
    }

    @Override
    public void actionPerformed(ActionEvent ae) {

        // Cancel button
        if (ae.getSource() == cancelButton) {

            dispose();
            new Login();
            return;
        }

        if (ae.getSource() == createButton) {

            String selectedType =
                    accountType.getSelectedItem().toString();

            char[] pin = pinField.getPassword();
            char[] confirmPin = confirmPinField.getPassword();

            try {

                String pinText = new String(pin);
                String confirmText = new String(confirmPin);

                if (!pinText.matches("[0-9]{4}")) {

                    JOptionPane.showMessageDialog(
                            this,
                            "PIN must contain exactly 4 digits."
                    );

                    return;
                }

                if (!pinText.equals(confirmText)) {

                    JOptionPane.showMessageDialog(
                            this,
                            "PINs do not match."
                    );

                    return;
                }

                String accountNo =
                        String.valueOf(
                                100000000000L
                                + random.nextLong(900000000000L)
                        );

                String cardNo =
                        String.valueOf(
                                4000000000000000L
                                + random.nextLong(1000000000000000L)
                        );

                String hashedPin = hashPin(pin);

                conn c = new conn();

                if (c.connection == null) {

                    JOptionPane.showMessageDialog(
                            this,
                            "Database connection failed."
                    );

                    return;
                }

                String query =
                        "INSERT INTO accounts " +
                        "(account_no, form_no, account_type, card_number, pin) " +
                        "VALUES (?, ?, ?, ?, ?)";

                try (PreparedStatement pstmt =
                             c.connection.prepareStatement(query)) {

                    pstmt.setString(1, accountNo);
                    pstmt.setString(2, formno);
                    pstmt.setString(3, selectedType);
                    pstmt.setString(4, cardNo);
                    pstmt.setString(5, hashedPin);

                    pstmt.executeUpdate();
                }

                c.connection.close();

                JOptionPane.showMessageDialog(
                        this,
                        "Account created successfully!\n\n" +
                        "Account Number: " + accountNo +
                        "\nCard Number: " + cardNo +
                        "\nAccount Type: " + selectedType +
                        "\nInitial Balance: Rs. 0.00\n\n" +
                        "Please save your account number."
                );

                // Close AccountType and open Login
                dispose();
                new Login();

            } catch (SQLException e) {

                JOptionPane.showMessageDialog(
                        this,
                        "Database Error: " + e.getMessage()
                );

                e.printStackTrace();

            } catch (Exception e) {

                JOptionPane.showMessageDialog(
                        this,
                        "Error creating account: " + e.getMessage()
                );

                e.printStackTrace();

            } finally {

                Arrays.fill(pin, '\0');
                Arrays.fill(confirmPin, '\0');

                pinField.setText("");
                confirmPinField.setText("");
            }
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new AccountType("6762");
        });
    }
}
