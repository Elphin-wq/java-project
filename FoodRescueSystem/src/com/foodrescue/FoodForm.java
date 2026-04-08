package com.foodrescue;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.sql.*;

public class FoodForm extends JFrame {
    JTextField idField, nameField, quantityField, expiryField, statusField, searchField;
    JComboBox<String> donorCombo;
    JTable table;
    DefaultTableModel model;

    public FoodForm() {
        setTitle("Food Listing Management");
        setSize(950, 600);
        setLayout(null);

        // Labels
        JLabel l1 = new JLabel("ID"); l1.setBounds(20, 20, 80, 25);
        JLabel l2 = new JLabel("Food Name"); l2.setBounds(20, 50, 100, 25);
        JLabel l3 = new JLabel("Donor"); l3.setBounds(20, 80, 80, 25);
        JLabel l4 = new JLabel("Quantity"); l4.setBounds(20, 110, 80, 25);
        JLabel l5 = new JLabel("Expiry (yyyy-MM-dd HH:mm:ss)"); l5.setBounds(20, 140, 200, 25);
        JLabel l6 = new JLabel("Status"); l6.setBounds(20, 170, 80, 25);

        // TextFields
        idField = new JTextField(); idField.setBounds(220, 20, 150, 25);
        nameField = new JTextField(); nameField.setBounds(220, 50, 150, 25);
        donorCombo = new JComboBox<>(); donorCombo.setBounds(220, 80, 150, 25);
        quantityField = new JTextField(); quantityField.setBounds(220, 110, 150, 25);
        expiryField = new JTextField(); expiryField.setBounds(220, 140, 150, 25);
        statusField = new JTextField(); statusField.setBounds(220, 170, 150, 25);

        // Search field + button
        JLabel searchLabel = new JLabel("Search:");
        searchLabel.setBounds(400, 20, 80, 25);
        searchField = new JTextField();
        searchField.setBounds(480, 20, 150, 25);
        JButton searchBtn = new JButton("Search");
        searchBtn.setBounds(650, 20, 100, 25);

        // Buttons
        JButton addBtn = new JButton("Add"); addBtn.setBounds(20, 210, 80, 25);
        JButton updateBtn = new JButton("Update"); updateBtn.setBounds(110, 210, 80, 25);
        JButton deleteBtn = new JButton("Delete"); deleteBtn.setBounds(200, 210, 80, 25);
        JButton readBtn = new JButton("Read"); readBtn.setBounds(290, 210, 80, 25);

        // Table
        model = new DefaultTableModel();
        table = new JTable(model);
        model.addColumn("ID");
        model.addColumn("Food Name");
        model.addColumn("Donor");
        model.addColumn("Quantity");
        model.addColumn("Expiry Time");
        model.addColumn("Status");

        JScrollPane sp = new JScrollPane(table);
        sp.setBounds(20, 250, 900, 280);

        // Add components
        add(l1); add(l2); add(l3); add(l4); add(l5); add(l6);
        add(idField); add(nameField); add(donorCombo); add(quantityField); add(expiryField); add(statusField);
        add(searchLabel); add(searchField); add(searchBtn);
        add(addBtn); add(updateBtn); add(deleteBtn); add(readBtn); add(sp);

        loadDonors();
        loadTable();

        // Button actions
        addBtn.addActionListener(e -> addFood());
        updateBtn.addActionListener(e -> updateFood());
        deleteBtn.addActionListener(e -> deleteFood());
        readBtn.addActionListener(e -> loadTable());
        searchBtn.addActionListener(e -> searchFood());

        // Table click
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = table.getSelectedRow();
                idField.setText(table.getValueAt(row, 0).toString());
                nameField.setText(table.getValueAt(row, 1).toString());
                donorCombo.setSelectedItem(table.getValueAt(row, 2).toString());
                quantityField.setText(table.getValueAt(row, 3).toString());
                expiryField.setText(table.getValueAt(row, 4).toString());
                statusField.setText(table.getValueAt(row, 5).toString());
            }
        });

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
    }

    void loadDonors() {
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT donor_id, name FROM donor")) {
            donorCombo.removeAllItems();
            while(rs.next()){
                donorCombo.addItem(rs.getInt("donor_id") + " - " + rs.getString("name"));
            }
        } catch(Exception e){ e.printStackTrace(); }
    }

    void loadTable() {
        model.setRowCount(0);
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT f.food_id, f.name, d.name AS donor_name, f.quantity, f.expiry_time, f.status " +
                             "FROM food_listing f JOIN donor d ON f.donor_id = d.donor_id")) {
            while(rs.next()){
                model.addRow(new Object[]{
                        rs.getInt("food_id"),
                        rs.getString("name"),
                        rs.getString("donor_name"),
                        rs.getInt("quantity"),
                        rs.getTimestamp("expiry_time"),
                        rs.getString("status")
                });
            }
        } catch(Exception e){ e.printStackTrace(); }
    }

    void addFood() {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "INSERT INTO food_listing (name, donor_id, quantity, expiry_time, status) VALUES (?,?,?,?,?)")) {

            int donorId = Integer.parseInt(donorCombo.getSelectedItem().toString().split(" - ")[0]);
            ps.setString(1, nameField.getText());
            ps.setInt(2, donorId);
            ps.setInt(3, Integer.parseInt(quantityField.getText()));
            ps.setTimestamp(4, Timestamp.valueOf(expiryField.getText()));
            ps.setString(5, statusField.getText());
            ps.executeUpdate();
            loadTable();
            JOptionPane.showMessageDialog(this, "Food Added!");
        } catch(Exception e){ e.printStackTrace(); }
    }

    void updateFood() {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "UPDATE food_listing SET name=?, donor_id=?, quantity=?, expiry_time=?, status=? WHERE food_id=?")) {

            int donorId = Integer.parseInt(donorCombo.getSelectedItem().toString().split(" - ")[0]);
            ps.setString(1, nameField.getText());
            ps.setInt(2, donorId);
            ps.setInt(3, Integer.parseInt(quantityField.getText()));
            ps.setTimestamp(4, Timestamp.valueOf(expiryField.getText()));
            ps.setString(5, statusField.getText());
            ps.setInt(6, Integer.parseInt(idField.getText()));
            ps.executeUpdate();
            loadTable();
            JOptionPane.showMessageDialog(this, "Food Updated!");
        } catch(Exception e){ e.printStackTrace(); }
    }

    void deleteFood() {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM food_listing WHERE food_id=?")) {
            ps.setInt(1, Integer.parseInt(idField.getText()));
            ps.executeUpdate();
            loadTable();
            JOptionPane.showMessageDialog(this, "Food Deleted!");
        } catch(Exception e){ e.printStackTrace(); }
    }

    void searchFood() {
        model.setRowCount(0); // clear table
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT f.food_id, f.name, d.name AS donor_name, f.quantity, f.expiry_time, f.status " +
                             "FROM food_listing f JOIN donor d ON f.donor_id = d.donor_id " +
                             "WHERE f.name LIKE ? OR d.name LIKE ? OR f.status LIKE ? OR f.food_id LIKE ?")) {
            String keyword = "%" + searchField.getText().trim() + "%";
            ps.setString(1, keyword);
            ps.setString(2, keyword);
            ps.setString(3, keyword);
            ps.setString(4, keyword);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("food_id"),
                        rs.getString("name"),
                        rs.getString("donor_name"),
                        rs.getInt("quantity"),
                        rs.getTimestamp("expiry_time"),
                        rs.getString("status")
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

     
    public static void main(String[] args) {
        new FoodForm();
    }
    
}  