package com.foodrescue;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.sql.*;

public class DonorForm extends JFrame {
    JTextField idField, nameField, locationField, phoneField, searchField;
    JTable table;
    DefaultTableModel model;

    public DonorForm() {
        setTitle("Donor Management");
        setSize(750, 550);
        setLayout(null);

        // Labels
        JLabel l1 = new JLabel("ID"); l1.setBounds(20, 20, 80, 25);
        JLabel l2 = new JLabel("Name"); l2.setBounds(20, 50, 80, 25);
        JLabel l3 = new JLabel("Location"); l3.setBounds(20, 80, 80, 25);
        JLabel l4 = new JLabel("Phone"); l4.setBounds(20, 110, 80, 25);

        // TextFields
        idField = new JTextField(); idField.setBounds(100, 20, 150, 25);
        nameField = new JTextField(); nameField.setBounds(100, 50, 150, 25);
        locationField = new JTextField(); locationField.setBounds(100, 80, 150, 25);
        phoneField = new JTextField(); phoneField.setBounds(100, 110, 150, 25);

        // Search field
        JLabel searchLabel = new JLabel("Search:");
        searchLabel.setBounds(300, 20, 80, 25);
        searchField = new JTextField();
        searchField.setBounds(380, 20, 150, 25);

        // Buttons
        JButton addBtn = new JButton("Add"); addBtn.setBounds(20, 150, 80, 25);
        JButton updateBtn = new JButton("Update"); updateBtn.setBounds(110, 150, 80, 25);
        JButton deleteBtn = new JButton("Delete"); deleteBtn.setBounds(200, 150, 80, 25);
        JButton readBtn = new JButton("Read"); readBtn.setBounds(290, 150, 80, 25);
        JButton searchBtn = new JButton("Search"); searchBtn.setBounds(540, 20, 100, 25);

        // Table
        model = new DefaultTableModel();
        table = new JTable(model);
        model.addColumn("ID");
        model.addColumn("Name");
        model.addColumn("Location");
        model.addColumn("Phone");

        JScrollPane sp = new JScrollPane(table);
        sp.setBounds(20, 190, 700, 280);

        // Add components
        add(l1); add(l2); add(l3); add(l4);
        add(idField); add(nameField); add(locationField); add(phoneField);
        add(searchLabel); add(searchField);
        add(addBtn); add(updateBtn); add(deleteBtn); add(readBtn); add(searchBtn);
        add(sp);

        loadTable();

        // Button actions
        addBtn.addActionListener(e -> addDonor());
        updateBtn.addActionListener(e -> updateDonor());
        deleteBtn.addActionListener(e -> deleteDonor());
        readBtn.addActionListener(e -> loadTable());
        searchBtn.addActionListener(e -> searchDonor());

        // Table click
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = table.getSelectedRow();
                idField.setText(table.getValueAt(row, 0).toString());
                nameField.setText(table.getValueAt(row, 1).toString());
                locationField.setText(table.getValueAt(row, 2).toString());
                phoneField.setText(table.getValueAt(row, 3).toString());
            }
        });

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
    }

    void loadTable() {
        model.setRowCount(0);
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM donor")) {
            while(rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("donor_id"),
                        rs.getString("name"),
                        rs.getString("location"),
                        rs.getString("phone_number")
                });
            }
        } catch(Exception e) { e.printStackTrace(); }
    }

    void addDonor() {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "INSERT INTO donor (name, location, phone_number) VALUES (?,?,?)")) {
            ps.setString(1, nameField.getText());
            ps.setString(2, locationField.getText());
            ps.setString(3, phoneField.getText());
            ps.executeUpdate();
            loadTable();
            JOptionPane.showMessageDialog(this, "Donor Added!");
        } catch(Exception e) { e.printStackTrace(); }
    }

    void updateDonor() {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "UPDATE donor SET name=?, location=?, phone_number=? WHERE donor_id=?")) {
            ps.setString(1, nameField.getText());
            ps.setString(2, locationField.getText());
            ps.setString(3, phoneField.getText());
            ps.setInt(4, Integer.parseInt(idField.getText()));
            ps.executeUpdate();
            loadTable();
            JOptionPane.showMessageDialog(this, "Donor Updated!");
        } catch(Exception e) { e.printStackTrace(); }
    }

    void deleteDonor() {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM donor WHERE donor_id=?")) {
            ps.setInt(1, Integer.parseInt(idField.getText()));
            ps.executeUpdate();
            loadTable();
            JOptionPane.showMessageDialog(this, "Donor Deleted!");
        } catch(Exception e) { e.printStackTrace(); }
    }

    void searchDonor() {
        model.setRowCount(0); // clear table
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT * FROM donor WHERE name LIKE ? OR location LIKE ? OR phone_number LIKE ? OR donor_id LIKE ?")) {
            String keyword = "%" + searchField.getText().trim() + "%";
            ps.setString(1, keyword);
            ps.setString(2, keyword);
            ps.setString(3, keyword);
            ps.setString(4, keyword);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("donor_id"),
                        rs.getString("name"),
                        rs.getString("location"),
                        rs.getString("phone_number")
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        new DonorForm();
    }
}