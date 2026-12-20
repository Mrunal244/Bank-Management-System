
package bankmanagementsystem;

import java.awt.*;
import java.awt.event.*;
import java.security.MessageDigest;
import java.sql.*;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import javax.swing.*;

public class Login extends JFrame implements ActionListener {

    JTextField accountField;
    JPasswordField pinField;

    JButton loginButton;
    JButton clearButton;
    JButton signupButton;

    // Constructor
    public Login() {

        setTitle("Bank Management System - Login");
        setSize(450, 350);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setLayout(new GridLayout(6, 2, 10, 15));

        // Heading
        JLabel heading = new JLabel("CUSTOMER LOGIN");
        heading.setFont(new Font("Arial", Font.BOLD, 20));

        add(heading);
        add(new JLabel(""));

        // Account Number
        add(new JLabel("Account Number:"));

        accountField = new JTextField();
        add(accountField);

        // PIN
        add(new JLabel("Enter 4-Digit PIN:"));

        pinField = new JPasswordField();
        add(pinField);

        // Buttons
        loginButton = new JButton("LOGIN");
        clearButton = new JButton("CLEAR");
        signupButton = new JButton("CREATE NEW ACCOUNT");

        loginButton.addActionListener(this);
        clearButton.addActionListener(this);
        signupButton.addActionListener(this);

        add(loginButton);
        add(clearButton);

        add(signupButton);
        add(new JLabel(""));

        setVisible(true);
    }

    // Verify entered PIN with stored PBKDF2 hash
    public static boolean verifyPin(
            char[] enteredPin, String storedPin) throws Exception {

        String[] parts = storedPin.split(":");

        if (parts.length != 2) {
            return false;
        }

        byte[] salt = Base64.getDecoder().decode(parts[0]);
        byte[] expectedHash = Base64.getDecoder().decode(parts[1]);

        PBEKeySpec spec =
                new PBEKeySpec(enteredPin, salt, 120000, 256);

        try {

            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance(
                            "PBKDF2WithHmacSHA256"
                    );

            byte[] actualHash =
                    factory.generateSecret(spec).getEncoded();

            return MessageDigest.isEqual(
                    expectedHash, actualHash
            );

        } finally {
            spec.clearPassword();
        }
    }

    // Button actions
    @Override
    public void actionPerformed(ActionEvent ae) {

        // Create New Account
        if (ae.getSource() == signupButton) {

            new SignUp();
            dispose();
            return;
        }

        // Clear fields
        if (ae.getSource() == clearButton) {

            accountField.setText("");
            pinField.setText("");
            return;
        }

        // Login
        if (ae.getSource() == loginButton) {

            String accountNo = accountField.getText().trim();
            char[] enteredPin = pinField.getPassword();

            if (accountNo.isEmpty() || enteredPin.length == 0) {

                JOptionPane.showMessageDialog(
                        this,
                        "Please enter account number and PIN."
                );

                java.util.Arrays.fill(enteredPin, '\0');
                return;
            }

            try {

                conn c = new conn();

                if (c.connection == null) {

                    JOptionPane.showMessageDialog(
                            this,
                            "Database connection failed."
                    );

                    return;
                }

                String query =
                        "SELECT pin FROM accounts WHERE account_no = ?";

                try (PreparedStatement pstmt =
                             c.connection.prepareStatement(query)) {

                    pstmt.setString(1, accountNo);

                    try (ResultSet rs = pstmt.executeQuery()) {

                        if (rs.next()) {

                            String storedPin = rs.getString("pin");

                            if (verifyPin(enteredPin, storedPin)) {

                                JOptionPane.showMessageDialog(
                                        this,
                                        "Login Successful! Welcome."
                                );

                                new Dashboard(accountNo);
                                dispose();

                            } else {

                                JOptionPane.showMessageDialog(
                                        this,
                                        "Incorrect PIN."
                                );
                            }

                        } else {

                            JOptionPane.showMessageDialog(
                                    this,
                                    "Account number not found."
                            );
                        }
                    }
                }

                c.connection.close();

            } catch (Exception e) {

                JOptionPane.showMessageDialog(
                        this,
                        "Login Error: " + e.getMessage()
                );

                e.printStackTrace();

            } finally {

                java.util.Arrays.fill(enteredPin, '\0');
                pinField.setText("");
            }
        }
    }

    // Main method
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new Login();
        });
    }
}
