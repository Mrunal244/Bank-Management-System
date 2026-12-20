package bankmanagementsystem;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Random;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JRadioButton;
import javax.swing.JTextField;

public class SignUp extends JFrame implements ActionListener{
    JRadioButton r1,r2,m1,m2,m3;
    JButton next;
    JTextField textName,textFname,DOB,textEmail,textAdd,textcity,textpin,textstate;
    Random ran = new Random();

String first = String.valueOf(
    ran.nextInt(9000) + 1000
);
    public SignUp() {
        super("APPLICATION FORM");

        JLabel Label1 = new JLabel("APPLICATION FORM NO:"+first);
        Label1.setBounds(160,20,600,40);
        Label1.setFont(new Font("Raleway",Font.BOLD,38));
        add(Label1);

        JLabel Label2 = new JLabel("Page 1");
        Label2.setBounds(330,60,600,30);
        Label1.setFont(new Font("Raleway",Font.BOLD,22));
        add(Label2);

        JLabel Label3 = new JLabel("Personal Details");
        Label3.setBounds(290,90,600,30);
        Label3.setFont(new Font("Raleway",Font.BOLD,22));
        add(Label3);

        JLabel LabelName = new JLabel("Name");
        LabelName.setBounds(100,140,100,30);
        LabelName.setFont(new Font("Raleway",Font.BOLD,20));
        add(LabelName);

        textName = new JTextField();
        textName.setFont(new Font("Raleway",Font.BOLD,14));
        textName.setBounds(300,140,400,30);
        add(textName);

        JLabel LabelfName = new JLabel("Father Name");
        LabelfName.setBounds(100,190,200,30);
        LabelfName.setFont(new Font("Raleway",Font.BOLD,20));
        add(LabelfName);

        textFname = new JTextField();
        textFname.setFont(new Font("Raleway",Font.BOLD,14));
        textFname.setBounds(300,190,400,30);
        add(textFname);

        JLabel labelDate = new JLabel("Date of Birth");
        labelDate.setBounds(100,240,200,30);
        labelDate.setFont(new Font("Raleway",Font.BOLD,20));
        add(labelDate);

        DOB = new JTextField();
        DOB.setFont(new Font("Raleway",Font.BOLD,14));
        DOB.setBounds(300,240,400,30);
        add(DOB);

        JLabel LabelG = new JLabel("Gender");
        LabelG.setBounds(100,290,200,30);
        LabelG.setFont(new Font("Raleway",Font.BOLD,20));
        add(LabelG);

        r1 = new JRadioButton("Male");
        r1.setFont(new Font("Raleway",Font.BOLD,14));
        r1.setBounds(300,290,60,30);
        add(r1);

        r2 = new JRadioButton("Female");
        r2.setFont(new Font("Raleway",Font.BOLD,14));
        r2.setBounds(450,290,90,30);
        add(r2);

        ButtonGroup buttonGroup = new ButtonGroup();
        buttonGroup.add(r1);
        buttonGroup.add(r2);

        JLabel labelEmail = new JLabel("Email address:");
        labelEmail.setBounds(100,340,200,30);
        labelEmail.setFont(new Font("Raleway",Font.BOLD,20));
        add(labelEmail);

        textEmail = new JTextField();
        textEmail.setFont(new Font("Raleway",Font.BOLD,20));
        textEmail.setBounds(300,340,400,30);
        add(textEmail);

        JLabel labelMs= new JLabel("Marital Status:");
        labelMs.setBounds(100,390,200,30);
        labelMs.setFont(new Font("Raleway",Font.BOLD,20));
        add(labelMs);

        m1 = new JRadioButton("Married");
        m1.setBounds(300,390,100,30);
        m1.setBackground(new Color(222,255,228));
        m1.setFont(new Font("Raleway",Font.BOLD,14));
        add(m1);

        m2 = new JRadioButton("UnMarried");
        m2.setBounds(450,390,100,30);
        m2.setBackground(new Color(222,255,228));
        m2.setFont(new Font("Raleway",Font.BOLD,14));
        add(m2);
        
        m3 = new JRadioButton("Other");
        m3.setBounds(635,390,100,30);
        m3.setBackground(new Color(222,255,228));
        m3.setFont(new Font("Raleway",Font.BOLD,14));
        add(m3);

        ButtonGroup buttonGroup1 = new ButtonGroup();
        buttonGroup1.add(m1);
        buttonGroup1.add(m2);
        buttonGroup1.add(m3);
        

        JLabel labelAdd= new JLabel("Address:");
        labelAdd.setBounds(100,440,600,30);
        labelAdd.setFont(new Font("Raleway",Font.BOLD,20));
        add( labelAdd);

        textAdd = new JTextField();
        textAdd.setFont(new Font("Raleway",Font.BOLD,20));
        textAdd.setBounds(300,440,400,30);
        add( textAdd);

        JLabel labelCity= new JLabel("City:");
        labelCity.setBounds(100,490,200,30);
        labelCity.setFont(new Font("Raleway",Font.BOLD,20));
        add( labelCity);

        textcity = new JTextField();
        textcity.setFont(new Font("Raleway",Font.BOLD,20));
        textcity.setBounds(300,490,400,30);
        add(textcity);

        JLabel labelPin= new JLabel("Pin Code:");
        labelPin.setBounds(100,540,200,30);
        labelPin.setFont(new Font("Raleway",Font.BOLD,20));
        add( labelPin);

        textpin = new JTextField();
        textpin.setFont(new Font("Raleway",Font.BOLD,20));
        textpin.setBounds(300,540,400,30);
        add(textpin);

        JLabel labelState= new JLabel("State:");
        labelState.setBounds(100,590,200,30);
        labelState.setFont(new Font("Raleway",Font.BOLD,20));
        add( labelState);

        textstate = new JTextField();
        textstate.setFont(new Font("Raleway",Font.BOLD,20));
        textstate.setBounds(300,590,400,30);
        add(textstate);

        next = new JButton("Next");
        next.setFont(new Font("Raleway",Font.BOLD,14));
        next.setBackground(Color.BLACK);
        next.setForeground(Color.WHITE);
        next.setBounds(620,630,80,30);
        next.addActionListener(this);
        add(next);

        getContentPane().setBackground(new Color(222,255,228));
        setLayout(null);
        setSize(850,800);
        setLocation(360,40);
        setVisible(true);
    }
    
@Override
public void actionPerformed(ActionEvent e) {

    String formno = first;
    String name = textName.getText().trim();
    String fname = textFname.getText().trim();
    String dob = DOB.getText().trim();
    String email = textEmail.getText().trim();
    String address = textAdd.getText().trim();
    String city = textcity.getText().trim();
    String pincode = textpin.getText().trim();
    String state = textstate.getText().trim();

    String gender = null;
    String marital = null;

    if (r1.isSelected()) {
        gender = "Male";
    } else if (r2.isSelected()) {
        gender = "Female";
    }

    if (m1.isSelected()) {
        marital = "Married";
    } else if (m2.isSelected()) {
        marital = "UnMarried";
    } else if (m3.isSelected()) {
        marital = "Other";
    }

    // Validate fields
    if (name.isEmpty() || fname.isEmpty() ||
        dob.isEmpty() || email.isEmpty() ||
        address.isEmpty() || city.isEmpty() ||
        pincode.isEmpty() || state.isEmpty() ||
        gender == null || marital == null) {

        JOptionPane.showMessageDialog(
            this, "Please fill all the fields!"
        );
        return;
    }

    // Insert query
    String query = "INSERT INTO signup "
        + "(form_no, name, father_name, dob, gender, email, "
        + "marital_status, address, city, pincode, state) "
        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    try {
        conn con = new conn();

        if (con.connection == null) {
            JOptionPane.showMessageDialog(
                this, "Database connection failed!"
            );
            return;
        }

        try (PreparedStatement pstmt =
                 con.connection.prepareStatement(query)) {

            pstmt.setString(1, formno);
            pstmt.setString(2, name);
            pstmt.setString(3, fname);
            pstmt.setString(4, dob);
            pstmt.setString(5, gender);
            pstmt.setString(6, email);
            pstmt.setString(7, marital);
            pstmt.setString(8, address);
            pstmt.setString(9, city);
            pstmt.setString(10, pincode);
            pstmt.setString(11, state);

            int result = pstmt.executeUpdate();

            if (result > 0) {

                JOptionPane.showMessageDialog(
                    this,
                    "Customer details saved successfully!"
                );

                new signup2(formno);
                dispose();
            }
        }

        con.connection.close();

    } catch (SQLException ex) {

        JOptionPane.showMessageDialog(
            this,
            "Database Error: " + ex.getMessage()
        );

        ex.printStackTrace();
    }
}
public static void main(String[] args) {
    new signup2("6762");
}
}
