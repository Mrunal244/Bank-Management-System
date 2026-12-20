
package bankmanagementsystem;

import java.awt.*;
import java.awt.event.*;
import java.math.BigDecimal;
import java.sql.*;
import javax.swing.*;

public class Deposit extends JFrame implements ActionListener {

    String accountNo;

    JTextField amountField;
    JButton depositButton, cancelButton;

    public Deposit(String accountNo) {

        this.accountNo = accountNo;

        setTitle("Bank Management System - Deposit");
        setSize(450, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        setLayout(new GridLayout(4, 2, 10, 20));

        JLabel heading = new JLabel("DEPOSIT MONEY");
        heading.setFont(new Font("Arial", Font.BOLD, 20));

        add(heading);
        add(new JLabel(""));

        add(new JLabel("Account Number:"));
        add(new JLabel(accountNo));

        add(new JLabel("Enter Amount (Rs.):"));
        amountField = new JTextField();
        add(amountField);

        depositButton = new JButton("Deposit");
        cancelButton = new JButton("Cancel");

        depositButton.addActionListener(this);
        cancelButton.addActionListener(this);

        add(depositButton);
        add(cancelButton);

        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent ae) {

        if (ae.getSource() == cancelButton) {
            dispose();
            return;
        }

        if (ae.getSource() == depositButton) {

            String amountText = amountField.getText().trim();

            if (amountText.isEmpty()) {
                JOptionPane.showMessageDialog(
                    this, "Please enter the deposit amount."
                );
                return;
            }

            BigDecimal amount;

            try {
                amount = new BigDecimal(amountText);

                if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                    JOptionPane.showMessageDialog(
                        this, "Amount must be greater than zero."
                    );
                    return;
                }

                if (amount.scale() > 2 || amount.precision() > 15) {
                    JOptionPane.showMessageDialog(
                        this, "Enter a valid amount with up to 2 decimal places."
                    );
                    return;
                }

            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(
                    this, "Please enter a valid numeric amount."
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

            Connection connection = c.connection;

            try {

                connection.setAutoCommit(false);

                // Lock the account row while updating its balance.
                String selectQuery =
                    "SELECT balance FROM accounts " +
                    "WHERE account_no = ? FOR UPDATE";

                BigDecimal currentBalance;

                try (PreparedStatement pstmt =
                         connection.prepareStatement(selectQuery)) {

                    pstmt.setString(1, accountNo);

                    try (ResultSet rs = pstmt.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException("Account not found.");
                        }

                        currentBalance = rs.getBigDecimal("balance");

                        if (currentBalance == null) {
                            currentBalance = BigDecimal.ZERO;
                        }
                    }
                }

                BigDecimal newBalance = currentBalance.add(amount);

                // Update account balance.
                String updateQuery =
                    "UPDATE accounts SET balance = ? " +
                    "WHERE account_no = ?";

                try (PreparedStatement pstmt =
                         connection.prepareStatement(updateQuery)) {

                    pstmt.setBigDecimal(1, newBalance);
                    pstmt.setString(2, accountNo);

                    pstmt.executeUpdate();
                }

                // Insert deposit transaction.
                String insertQuery =
                    "INSERT INTO transactions " +
                    "(account_no, transaction_type, amount) " +
                    "VALUES (?, ?, ?)";

                try (PreparedStatement pstmt =
                         connection.prepareStatement(insertQuery)) {

                    pstmt.setString(1, accountNo);
                    pstmt.setString(2, "DEPOSIT");
                    pstmt.setBigDecimal(3, amount);

                    pstmt.executeUpdate();
                }

                // Save both operations together.
                connection.commit();

                JOptionPane.showMessageDialog(
                    this,
                    "Deposit Successful!\n" +
                    "Deposited Amount: Rs. " + amount +
                    "\nNew Balance: Rs. " + newBalance
                );

                amountField.setText("");

            } catch (SQLException e) {

                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    rollbackError.printStackTrace();
                }

                JOptionPane.showMessageDialog(
                    this, "Deposit Failed: " + e.getMessage()
                );

                e.printStackTrace();

            } finally {

                try {
                    connection.setAutoCommit(true);
                    connection.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new Deposit("834902993207");
        });
    }
}

