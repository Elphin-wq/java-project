 package com.foodrescue;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.sql.*;

public class VolunteerForm extends JFrame {
    JTextField idField, nameField, phoneField, searchField;
    JTable table;
    DefaultTableModel model;

    public VolunteerForm() {
        setTitle("Volunteer Management");
        setSize(700, 550);
        setLayout(null);

        // Labels
        JLabel l1 = new JLabel("ID"); l1.setBounds(20, 20, 80, 25);
        JLabel l2 = new JLabel("Name"); l2.setBounds(20, 50, 80, 25);
        JLabel l3 = new JLabel("Phone"); l3.setBounds(20, 80, 80, 25);

        // TextFields
        idField = new JTextField(); idField.setBounds(120, 20, 150, 25);
        nameField = new JTextField(); nameField.setBounds(120, 50, 150, 25);
        phoneField = new JTextField(); phoneField.setBounds(120, 80, 150, 25);

        // Search field
        JLabel searchLabel = new JLabel("Search:");
        searchLabel.setBounds(300, 20, 80, 25);
        searchField = new JTextField();
        searchField.setBounds(380, 20, 150, 25);

        // Buttons
        JButton addBtn = new JButton("Add"); addBtn.setBounds(20, 120, 80, 25);
        JButton updateBtn = new JButton("Update"); updateBtn.setBounds(110, 120, 80, 25);
        JButton deleteBtn = new JButton("Delete"); deleteBtn.setBounds(200, 120, 80, 25);
        JButton readBtn = new JButton("Read"); readBtn.setBounds(290, 120, 80, 25);
        JButton searchBtn = new JButton("Search"); searchBtn.setBounds(540, 20, 100, 25);

        // Table
        model = new DefaultTableModel();
        table = new JTable(model);
        model.addColumn("ID");
        model.addColumn("Name");
        model.addColumn("Phone");

        JScrollPane sp = new JScrollPane(table);
        sp.setBounds(20, 160, 640, 320);

        // Add components
        add(l1); add(l2); add(l3);
        add(idField); add(nameField); add(phoneField);
        add(searchLabel); add(searchField);
        add(addBtn); add(updateBtn); add(deleteBtn); add(readBtn); add(searchBtn);
        add(sp);

        loadTable();

        // Button actions
        addBtn.addActionListener(e -> addVolunteer());
        updateBtn.addActionListener(e -> updateVolunteer());
        deleteBtn.addActionListener(e -> deleteVolunteer());
        readBtn.addActionListener(e -> loadTable());
        searchBtn.addActionListener(e -> searchVolunteer());

        // Table click
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = table.getSelectedRow();
                idField.setText(table.getValueAt(row, 0).toString());
                nameField.setText(table.getValueAt(row, 1).toString());
                phoneField.setText(table.getValueAt(row, 2).toString());
            }
        });

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
    }

    void loadTable() {
        model.setRowCount(0);
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM volunteers")) {
            while(rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("volunteer_id"),
                        rs.getString("name"),
                        rs.getString("phone_number")
                });
            }
        } catch(Exception e) { e.printStackTrace(); }
    }

    void addVolunteer() {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "INSERT INTO volunteers (name, phone_number) VALUES (?,?)")) {
            ps.setString(1, nameField.getText());
            ps.setString(2, phoneField.getText());
            ps.executeUpdate();
            loadTable();
            JOptionPane.showMessageDialog(this, "Volunteer Added!");
        } catch(Exception e) { e.printStackTrace(); }
    }

    void updateVolunteer() {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "UPDATE volunteers SET name=?, phone_number=? WHERE volunteer_id=?")) {
            ps.setString(1, nameField.getText());
            ps.setString(2, phoneField.getText());
            ps.setInt(3, Integer.parseInt(idField.getText()));
            ps.executeUpdate();
            loadTable();
            JOptionPane.showMessageDialog(this, "Volunteer Updated!");
        } catch(Exception e) { e.printStackTrace(); }
    }

    void deleteVolunteer() {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM volunteers WHERE volunteer_id=?")) {
            ps.setInt(1, Integer.parseInt(idField.getText()));
            ps.executeUpdate();
            loadTable();
            JOptionPane.showMessageDialog(this, "Volunteer Deleted!");
        } catch(Exception e) { e.printStackTrace(); }
    }

    void searchVolunteer() {
        model.setRowCount(0); // clear table
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT * FROM volunteers WHERE name LIKE ? OR phone_number LIKE ? OR volunteer_id LIKE ?")) {
            String keyword = "%" + searchField.getText().trim() + "%";
            ps.setString(1, keyword);
            ps.setString(2, keyword);
            ps.setString(3, keyword);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("volunteer_id"),
                        rs.getString("name"),
                        rs.getString("phone_number")
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args){
        new VolunteerForm();
    }
}