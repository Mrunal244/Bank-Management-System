
package bankmanagementsystem;

import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.*;

public class Dashboard extends JFrame implements ActionListener {

    String accountNo;

    JButton depositButton;
    JButton withdrawButton;
    JButton balanceButton;
    JButton statementButton;
    JButton pinButton;
    JButton exitButton;

    Dashboard(String accountNo) {

        this.accountNo = accountNo;

        setTitle("Bank Management System - Dashboard");
        setSize(700, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setLayout(new BorderLayout(15, 15));

        // Heading
        JLabel heading = new JLabel(
            "WELCOME TO BANK MANAGEMENT SYSTEM",
            JLabel.CENTER
        );

        heading.setFont(new Font("Arial", Font.BOLD, 22));
        heading.setForeground(Color.BLUE);

        add(heading, BorderLayout.NORTH);

        // Account information
        JPanel accountPanel = new JPanel(new GridLayout(2, 1));

        JLabel accountLabel =
            new JLabel("Account Number: " + accountNo);

        JLabel nameLabel = new JLabel();

        accountLabel.setFont(new Font("Arial", Font.BOLD, 16));
        nameLabel.setFont(new Font("Arial", Font.BOLD, 16));

        accountPanel.add(accountLabel);
        accountPanel.add(nameLabel);

        add(accountPanel, BorderLayout.SOUTH);

        // Fetch customer name
        try {
            conn c = new conn();

            String query =
                "SELECT s.name FROM signup s " +
                "JOIN accounts a ON s.form_no = a.form_no " +
                "WHERE a.account_no = ?";

            try (PreparedStatement pstmt =
                    c.connection.prepareStatement(query)) {

                pstmt.setString(1, accountNo);

                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        nameLabel.setText(
                            "Customer Name: " + rs.getString("name")
                        );
                    }
                }
            }

            c.connection.close();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                this, "Unable to fetch customer details: " + e.getMessage()
            );
        }

        // Banking operation buttons
        JPanel buttonPanel = new JPanel(new GridLayout(3, 2, 20, 20));
        buttonPanel.setBorder(
            BorderFactory.createEmptyBorder(30, 50, 30, 50)
        );

        depositButton = new JButton("DEPOSIT");
        withdrawButton = new JButton("WITHDRAW");
        balanceButton = new JButton("BALANCE ENQUIRY");
        statementButton = new JButton("MINI STATEMENT");
        pinButton = new JButton("PIN CHANGE");
        exitButton = new JButton("EXIT");

        JButton[] buttons = {
            depositButton,
            withdrawButton,
            balanceButton,
            statementButton,
            pinButton,
            exitButton
        };

        for (JButton button : buttons) {
            button.setFont(new Font("Arial", Font.BOLD, 15));
            button.setBackground(new Color(30, 100, 180));
            button.setForeground(Color.WHITE);
            button.addActionListener(this);
            buttonPanel.add(button);
        }

        add(buttonPanel, BorderLayout.CENTER);

        setVisible(true);
    }

   
@Override
public void actionPerformed(ActionEvent ae) {

    if (ae.getSource() == depositButton) {

        new Deposit(accountNo);

    } else if (ae.getSource() == withdrawButton) {

        new Withdraw(accountNo);

    } else if (ae.getSource() == balanceButton) {

        new BalanceEnquiry(accountNo);

    } else if (ae.getSource() == statementButton) {

        new MiniStatement(accountNo);

    } else if (ae.getSource() == pinButton) {

        new PinChange(accountNo);

    } else if (ae.getSource() == exitButton) {

        System.exit(0);
    }
}

    

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new Dashboard("834902993207");
        });
    }
}

