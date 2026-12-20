
package bankmanagementsystem;

import java.awt.*;
import java.awt.event.*;
import java.math.BigDecimal;
import java.sql.*;
import javax.swing.*;

public class Withdraw extends JFrame implements ActionListener {

    String accountNo;

    JTextField amountField;
    JButton withdrawButton, cancelButton;

    public Withdraw(String accountNo) {

        this.accountNo = accountNo;

        setTitle("Bank Management System - Withdrawal");
        setSize(450, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        setLayout(new GridLayout(4, 2, 10, 20));

        JLabel heading = new JLabel("WITHDRAW MONEY");
        heading.setFont(new Font("Arial", Font.BOLD, 20));

        add(heading);
        add(new JLabel(""));

        add(new JLabel("Account Number:"));
        add(new JLabel(accountNo));

        add(new JLabel("Enter Amount (Rs.):"));
        amountField = new JTextField();
        add(amountField);

        withdrawButton = new JButton("Withdraw");
        cancelButton = new JButton("Cancel");

        withdrawButton.addActionListener(this);
        cancelButton.addActionListener(this);

        add(withdrawButton);
        add(cancelButton);

        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent ae) {

        if (ae.getSource() == cancelButton) {
            dispose();
            return;
        }

        if (ae.getSource() == withdrawButton) {

            String amountText = amountField.getText().trim();

            if (amountText.isEmpty()) {
                JOptionPane.showMessageDialog(
                    this, "Please enter the withdrawal amount."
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

                // Lock account row before checking balance.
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

                // Check sufficient balance.
                if (currentBalance.compareTo(amount) < 0) {

                    connection.rollback();

                    JOptionPane.showMessageDialog(
                        this,
                        "Insufficient Balance!\n" +
                        "Available Balance: Rs. " + currentBalance
                    );

                    return;
                }

                BigDecimal newBalance =
                    currentBalance.subtract(amount);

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

                // Save withdrawal transaction.
                String insertQuery =
                    "INSERT INTO transactions " +
                    "(account_no, transaction_type, amount) " +
                    "VALUES (?, ?, ?)";

                try (PreparedStatement pstmt =
                         connection.prepareStatement(insertQuery)) {

                    pstmt.setString(1, accountNo);
                    pstmt.setString(2, "WITHDRAWAL");
                    pstmt.setBigDecimal(3, amount);

                    pstmt.executeUpdate();
                }

                // Commit both database operations.
                connection.commit();

                JOptionPane.showMessageDialog(
                    this,
                    "Withdrawal Successful!\n" +
                    "Withdrawn Amount: Rs. " + amount +
                    "\nRemaining Balance: Rs. " + newBalance
                );

                amountField.setText("");

            } catch (SQLException e) {

                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    rollbackError.printStackTrace();
                }

                JOptionPane.showMessageDialog(
                    this, "Withdrawal Failed: " + e.getMessage()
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
            new Withdraw("834902993207");
        });
    }
}
