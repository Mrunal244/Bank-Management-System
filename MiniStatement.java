
package bankmanagementsystem;

import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class MiniStatement extends JFrame {

    public MiniStatement(String accountNo) {

        setTitle("Mini Statement");
        setSize(750, 400);
        setLocationRelativeTo(null);

        String[] columns = {
            "Transaction ID",
            "Transaction Type",
            "Amount",
            "Transaction Date"
        };

        DefaultTableModel model =
            new DefaultTableModel(columns, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

        JTable table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);

        add(scrollPane, BorderLayout.CENTER);

        try {
            conn c = new conn();

            String query =
                "SELECT transaction_id, transaction_type, amount, transaction_date " +
                "FROM transactions WHERE account_no = ? " +
                "ORDER BY transaction_date DESC, transaction_id DESC LIMIT 10";

            PreparedStatement ps =
                c.connection.prepareStatement(query);

            ps.setString(1, accountNo);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Object[] row = {
                    rs.getInt("transaction_id"),
                    rs.getString("transaction_type"),
                    "₹ " + rs.getBigDecimal("amount"),
                    rs.getTimestamp("transaction_date")
                };

                model.addRow(row);
            }

            rs.close();
            ps.close();
            c.connection.close();

            if (model.getRowCount() == 0) {
                JOptionPane.showMessageDialog(
                    this, "No transactions found."
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(
                this, "Unable to load mini statement."
            );
        }

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new MiniStatement("834902993207");
        });
    }
}
