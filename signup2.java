
package bankmanagementsystem;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class signup2 extends JFrame implements ActionListener {

    JTextField panField, aadhaarField;
    JComboBox<String> religion, category, income,
            education, occupation;

    JRadioButton seniorYes, seniorNo;
    JRadioButton existingYes, existingNo;

    JButton next, cancel;

    String formno;

    signup2(String formno) {

        this.formno = formno;

        setTitle("Bank Management System - Additional Details");
        setSize(850, 700);
        setLocationRelativeTo(null);
        setLayout(null);
        getContentPane().setBackground(Color.WHITE);

        JLabel title = new JLabel("Additional Details");
        title.setFont(new Font("Arial", Font.BOLD, 25));
        title.setBounds(280, 30, 350, 40);
        add(title);

        addLabel("Religion:", 80, 110);
        religion = addCombo(
            new String[]{"Hindu", "Muslim", "Christian", "Sikh", "Other"},
            300, 110
        );

        addLabel("Category:", 80, 170);
        category = addCombo(
            new String[]{"General", "OBC", "SC", "ST", "Other"},
            300, 170
        );

        addLabel("Income:", 80, 230);
        income = addCombo(
            new String[]{"Null", "<1,50,000", "<2,50,000",
                         "<5,00,000", "Above 5,00,000"},
            300, 230
        );

        addLabel("Education:", 80, 290);
        education = addCombo(
            new String[]{"Graduate", "Post Graduate",
                         "Undergraduate", "Diploma", "Other"},
            300, 290
        );

        addLabel("Occupation:", 80, 350);
        occupation = addCombo(
            new String[]{"Salaried", "Self Employed",
                         "Business", "Student", "Retired", "Other"},
            300, 350
        );

        addLabel("PAN Number:", 80, 410);
        panField = addTextField(300, 410);

        addLabel("Aadhaar Number:", 80, 470);
        aadhaarField = addTextField(300, 470);

        addLabel("Senior Citizen:", 80, 530);
        seniorYes = new JRadioButton("Yes");
        seniorNo = new JRadioButton("No");

        seniorYes.setBounds(300, 530, 70, 30);
        seniorNo.setBounds(380, 530, 70, 30);

        ButtonGroup seniorGroup = new ButtonGroup();
        seniorGroup.add(seniorYes);
        seniorGroup.add(seniorNo);

        add(seniorYes);
        add(seniorNo);

        addLabel("Existing Account:", 80, 580);
        existingYes = new JRadioButton("Yes");
        existingNo = new JRadioButton("No");

        existingYes.setBounds(300, 580, 70, 30);
        existingNo.setBounds(380, 580, 70, 30);

        ButtonGroup existingGroup = new ButtonGroup();
        existingGroup.add(existingYes);
        existingGroup.add(existingNo);

        add(existingYes);
        add(existingNo);

        next = new JButton("Next");
        next.setBounds(300, 630, 100, 30);
        next.addActionListener(this);
        add(next);

        cancel = new JButton("Cancel");
        cancel.setBounds(430, 630, 100, 30);
        cancel.addActionListener(this);
        add(cancel);

        setVisible(true);
    }

    void addLabel(String text, int x, int y) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.PLAIN, 16));
        label.setBounds(x, y, 200, 30);
        add(label);
    }

    JComboBox<String> addCombo(
            String[] values, int x, int y) {

        JComboBox<String> combo = new JComboBox<>(values);
        combo.setBounds(x, y, 250, 30);
        add(combo);
        return combo;
    }

    JTextField addTextField(int x, int y) {
        JTextField field = new JTextField();
        field.setBounds(x, y, 250, 30);
        add(field);
        return field;
    }

    
@Override
public void actionPerformed(ActionEvent e) {

    if (e.getSource() == cancel) {
        dispose();
        return;
    }

    if (e.getSource() == next) {

        String pan = panField.getText().trim();
        String aadhaar = aadhaarField.getText().trim();

        if (pan.isEmpty() || aadhaar.isEmpty()
                || (!seniorYes.isSelected() && !seniorNo.isSelected())
                || (!existingYes.isSelected() && !existingNo.isSelected())) {

            JOptionPane.showMessageDialog(
                this, "Please complete all required fields!"
            );
            return;
        }

        String senior = seniorYes.isSelected() ? "Yes" : "No";
        String existing = existingYes.isSelected() ? "Yes" : "No";

        String query = "INSERT INTO signup2 "
            + "(form_no, religion, category, income, education, "
            + "occupation, pan_number, aadhaar_number, "
            + "senior_citizen, existing_account) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try {
            conn con = new conn();

            if (con.connection == null) {
                JOptionPane.showMessageDialog(
                    this, "Database connection failed!"
                );
                return;
            }

            try (java.sql.PreparedStatement pstmt =
                    con.connection.prepareStatement(query)) {

                pstmt.setString(1, formno);
                pstmt.setString(2, religion.getSelectedItem().toString());
                pstmt.setString(3, category.getSelectedItem().toString());
                pstmt.setString(4, income.getSelectedItem().toString());
                pstmt.setString(5, education.getSelectedItem().toString());
                pstmt.setString(6, occupation.getSelectedItem().toString());
                pstmt.setString(7, pan);
                pstmt.setString(8, aadhaar);
                pstmt.setString(9, senior);
                pstmt.setString(10, existing);

                int result = pstmt.executeUpdate();

                if (result > 0) {
                    JOptionPane.showMessageDialog(
                        this,
                        "Additional details saved successfully!"
                    );
                    new AccountType(formno);
                dispose();
                }
            }

            con.connection.close();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                this, "Error: " + ex.getMessage()
            );
            ex.printStackTrace();
        }
    }
}

    public static void main(String[] args) {
    SwingUtilities.invokeLater(() -> {
        new signup2("6762");
    });
}
}

