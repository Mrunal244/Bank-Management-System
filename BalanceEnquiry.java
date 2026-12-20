
package bankmanagementsystem;

import java.awt.*;
import java.sql.*;
import javax.swing.*;

public class BalanceEnquiry extends JFrame {

    String accountNo;

    public BalanceEnquiry(String accountNo) {

        this.accountNo = accountNo;

        setTitle("Balance Enquiry");
        setSize(400, 250);
        setLocationRelativeTo(null);
        setLayout(null);

        JLabel heading = new JLabel("BALANCE ENQUIRY");
        heading.setFont(new Font("Arial", Font.BOLD, 22));
        heading.setBounds(75, 30, 250, 30);
        add(heading);

        JLabel balanceLabel = new JLabel("Available Balance:");
        balanceLabel.setBounds(50, 100, 150, 30);
        add(balanceLabel);

        JLabel balanceValue = new JLabel();
        balanceValue.setFont(new Font("Arial", Font.BOLD, 20));
        balanceValue.setBounds(200, 100, 150, 30);
        add(balanceValue);

        try {
            conn c = new conn();

            String query =
                "SELECT balance FROM accounts WHERE account_no = ?";

            PreparedStatement ps =
                c.connection.prepareStatement(query);

            ps.setString(1, accountNo);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                balanceValue.setText("₹ " + rs.getBigDecimal("balance"));
            } else {
                balanceValue.setText("Account not found");
            }

            rs.close();
            ps.close();
            c.connection.close();

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(
                this, "Unable to fetch balance."
            );
        }

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new BalanceEnquiry("834902993207");
        });
    }
}
