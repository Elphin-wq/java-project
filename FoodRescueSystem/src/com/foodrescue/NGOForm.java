package com.foodrescue;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.sql.*;

public class NGOForm extends JFrame {
    JTextField idField, nameField, peopleField, phoneField, locationField, searchField;
    JTable table;
    DefaultTableModel model;

    public NGOForm() {
        setTitle("NGO Management");
        setSize(850, 550);
        setLayout(null);

        // Labels
        JLabel l1 = new JLabel("ID"); l1.setBounds(20, 20, 80, 25);
        JLabel l2 = new JLabel("Name"); l2.setBounds(20, 50, 80, 25);
        JLabel l3 = new JLabel("People Count"); l3.setBounds(20, 80, 100, 25);
        JLabel l4 = new JLabel("Phone"); l4.setBounds(20, 110, 80, 25);
        JLabel l5 = new JLabel("Location"); l5.setBounds(20, 140, 80, 25);

        // TextFields
        idField = new JTextField(); idField.setBounds(120, 20, 150, 25);
        nameField = new JTextField(); nameField.setBounds(120, 50, 150, 25);
        peopleField = new JTextField(); peopleField.setBounds(120, 80, 150, 25);
        phoneField = new JTextField(); phoneField.setBounds(120, 110, 150, 25);
        locationField = new JTextField(); locationField.setBounds(120, 140, 150, 25);

        // Search field
        JLabel searchLabel = new JLabel("Search:");
        searchLabel.setBounds(300, 20, 80, 25);
        searchField = new JTextField();
        searchField.setBounds(380, 20, 150, 25);

        // Buttons
        JButton addBtn = new JButton("Add"); addBtn.setBounds(20, 180, 80, 25);
        JButton updateBtn = new JButton("Update"); updateBtn.setBounds(110, 180, 80, 25);
        JButton deleteBtn = new JButton("Delete"); deleteBtn.setBounds(200, 180, 80, 25);
        JButton readBtn = new JButton("Read"); readBtn.setBounds(290, 180, 80, 25);
        JButton searchBtn = new JButton("Search"); searchBtn.setBounds(540, 20, 100, 25);

        // Table
        model = new DefaultTableModel();
        table = new JTable(model);
        model.addColumn("ID");
        model.addColumn("Name");
        model.addColumn("People Count");
        model.addColumn("Phone");
        model.addColumn("Location");

        JScrollPane sp = new JScrollPane(table);
        sp.setBounds(20, 220, 800, 220);

        // Add components
        add(l1); add(l2); add(l3); add(l4); add(l5);
        add(idField); add(nameField); add(peopleField); add(phoneField); add(locationField);
        add(searchLabel); add(searchField);
        add(addBtn); add(updateBtn); add(deleteBtn); add(readBtn); add(searchBtn);
        add(sp);

        loadTable();

        // Button actions
        addBtn.addActionListener(e -> addNGO());
        updateBtn.addActionListener(e -> updateNGO());
        deleteBtn.addActionListener(e -> deleteNGO());
        readBtn.addActionListener(e -> loadTable());
        searchBtn.addActionListener(e -> searchNGO());

        // Table click
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = table.getSelectedRow();
                idField.setText(table.getValueAt(row, 0).toString());
                nameField.setText(table.getValueAt(row, 1).toString());
                peopleField.setText(table.getValueAt(row, 2).toString());
                phoneField.setText(table.getValueAt(row, 3).toString());
                locationField.setText(table.getValueAt(row, 4).toString());
            }
        });

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
    }

    void loadTable() {
        model.setRowCount(0);
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM ngo")) {
            while(rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("ngo_id"),
                        rs.getString("name"),
                        rs.getInt("people_count"),
                        rs.getString("phone_number"),
                        rs.getString("location")
                });
            }
        } catch(Exception e) { e.printStackTrace(); }
    }

    void addNGO() {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "INSERT INTO ngo (name, people_count, phone_number, location) VALUES (?,?,?,?)")) {
            ps.setString(1, nameField.getText());
            ps.setInt(2, Integer.parseInt(peopleField.getText()));
            ps.setString(3, phoneField.getText());
            ps.setString(4, locationField.getText());
            ps.executeUpdate();
            loadTable();
            JOptionPane.showMessageDialog(this, "NGO Added!");
        } catch(Exception e) { e.printStackTrace(); }
    }

    void updateNGO() {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "UPDATE ngo SET name=?, people_count=?, phone_number=?, location=? WHERE ngo_id=?")) {
            ps.setString(1, nameField.getText());
            ps.setInt(2, Integer.parseInt(peopleField.getText()));
            ps.setString(3, phoneField.getText());
            ps.setString(4, locationField.getText());
            ps.setInt(5, Integer.parseInt(idField.getText()));
            ps.executeUpdate();
            loadTable();
            JOptionPane.showMessageDialog(this, "NGO Updated!");
        } catch(Exception e) { e.printStackTrace(); }
    }

    void deleteNGO() {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM ngo WHERE ngo_id=?")) {
            ps.setInt(1, Integer.parseInt(idField.getText()));
            ps.executeUpdate();
            loadTable();
            JOptionPane.showMessageDialog(this, "NGO Deleted!");
        } catch(Exception e) { e.printStackTrace(); }
    }

    void searchNGO() {
        model.setRowCount(0); // clear table
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT * FROM ngo WHERE name LIKE ? OR phone_number LIKE ? OR location LIKE ? OR ngo_id LIKE ?")) {
            String keyword = "%" + searchField.getText().trim() + "%";
            ps.setString(1, keyword);
            ps.setString(2, keyword);
            ps.setString(3, keyword);
            ps.setString(4, keyword);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("ngo_id"),
                        rs.getString("name"),
                        rs.getInt("people_count"),
                        rs.getString("phone_number"),
                        rs.getString("location")
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        new NGOForm();
    }
}