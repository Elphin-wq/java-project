package com.foodrescue;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.sql.*;

public class PickupForm extends JFrame {
    JTextField idField, statusField, searchField;
    JComboBox<String> foodCombo, volunteerCombo;
    JTable table;
    DefaultTableModel model;

    public PickupForm() {
        setTitle("Pickup Management");
        setSize(850, 550);
        setLayout(null);

        // Labels
        JLabel l1 = new JLabel("ID"); l1.setBounds(20, 20, 80, 25);
        JLabel l2 = new JLabel("Food"); l2.setBounds(20, 50, 80, 25);
        JLabel l3 = new JLabel("Volunteer"); l3.setBounds(20, 80, 80, 25);
        JLabel l4 = new JLabel("Status"); l4.setBounds(20, 110, 80, 25);

        // Fields
        idField = new JTextField(); idField.setBounds(120, 20, 150, 25);
        foodCombo = new JComboBox<>(); foodCombo.setBounds(120, 50, 150, 25);
        volunteerCombo = new JComboBox<>(); volunteerCombo.setBounds(120, 80, 150, 25);
        statusField = new JTextField(); statusField.setBounds(120, 110, 150, 25);

        // Search field
        JLabel searchLabel = new JLabel("Search:");
        searchLabel.setBounds(300, 20, 80, 25);
        searchField = new JTextField();
        searchField.setBounds(380, 20, 150, 25);
        JButton searchBtn = new JButton("Search");
        searchBtn.setBounds(550, 20, 100, 25);

        // Buttons
        JButton addBtn = new JButton("Add"); addBtn.setBounds(20, 150, 80, 25);
        JButton updateBtn = new JButton("Update"); updateBtn.setBounds(110, 150, 80, 25);
        JButton deleteBtn = new JButton("Delete"); deleteBtn.setBounds(200, 150, 80, 25);
        JButton readBtn = new JButton("Read"); readBtn.setBounds(290, 150, 80, 25);

        // Table
        model = new DefaultTableModel();
        table = new JTable(model);
        model.addColumn("ID");
        model.addColumn("Food");
        model.addColumn("Volunteer");
        model.addColumn("Status");

        JScrollPane sp = new JScrollPane(table);
        sp.setBounds(20, 190, 800, 280);

        // Add components
        add(l1); add(l2); add(l3); add(l4);
        add(idField); add(foodCombo); add(volunteerCombo); add(statusField);
        add(searchLabel); add(searchField); add(searchBtn);
        add(addBtn); add(updateBtn); add(deleteBtn); add(readBtn); add(sp);

        loadFoodVolunteers();
        loadTable();

        // Button actions
        addBtn.addActionListener(e -> addPickup());
        updateBtn.addActionListener(e -> updatePickup());
        deleteBtn.addActionListener(e -> deletePickup());
        readBtn.addActionListener(e -> loadTable());
        searchBtn.addActionListener(e -> searchPickup());

        // Table click
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = table.getSelectedRow();
                idField.setText(table.getValueAt(row, 0).toString());
                foodCombo.setSelectedItem(table.getValueAt(row, 1).toString());
                volunteerCombo.setSelectedItem(table.getValueAt(row, 2).toString());
                statusField.setText(table.getValueAt(row, 3).toString());
            }
        });

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
    }

    void loadFoodVolunteers() {
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement()) {
            // Load food
            ResultSet rsFood = st.executeQuery("SELECT food_id, name FROM food_listing");
            foodCombo.removeAllItems();
            while(rsFood.next()){
                foodCombo.addItem(rsFood.getInt("food_id") + " - " + rsFood.getString("name"));
            }
            // Load volunteers
            ResultSet rsVol = st.executeQuery("SELECT volunteer_id, name FROM volunteers");
            volunteerCombo.removeAllItems();
            while(rsVol.next()){
                volunteerCombo.addItem(rsVol.getInt("volunteer_id") + " - " + rsVol.getString("name"));
            }
        } catch(Exception e){ e.printStackTrace(); }
    }

    void loadTable() {
        model.setRowCount(0);
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT p.pickup_id, f.name AS food_name, v.name AS volunteer_name, p.status " +
                             "FROM pickup p " +
                             "JOIN food_listing f ON p.food_id = f.food_id " +
                             "JOIN volunteers v ON p.volunteer_id = v.volunteer_id")) {
            while(rs.next()){
                model.addRow(new Object[]{
                        rs.getInt("pickup_id"),
                        rs.getString("food_name"),
                        rs.getString("volunteer_name"),
                        rs.getString("status")
                });
            }
        } catch(Exception e){ e.printStackTrace(); }
    }

    void addPickup() {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "INSERT INTO pickup (food_id, volunteer_id, status) VALUES (?,?,?)")) {
            int foodId = Integer.parseInt(foodCombo.getSelectedItem().toString().split(" - ")[0]);
            int volId = Integer.parseInt(volunteerCombo.getSelectedItem().toString().split(" - ")[0]);
            ps.setInt(1, foodId);
            ps.setInt(2, volId);
            ps.setString(3, statusField.getText());
            ps.executeUpdate();
            loadTable();
            JOptionPane.showMessageDialog(this, "Pickup Added!");
        } catch(Exception e){ e.printStackTrace(); }
    }

    void updatePickup() {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "UPDATE pickup SET food_id=?, volunteer_id=?, status=? WHERE pickup_id=?")) {
            int foodId = Integer.parseInt(foodCombo.getSelectedItem().toString().split(" - ")[0]);
            int volId = Integer.parseInt(volunteerCombo.getSelectedItem().toString().split(" - ")[0]);
            ps.setInt(1, foodId);
            ps.setInt(2, volId);
            ps.setString(3, statusField.getText());
            ps.setInt(4, Integer.parseInt(idField.getText()));
            ps.executeUpdate();
            loadTable();
            JOptionPane.showMessageDialog(this, "Pickup Updated!");
        } catch(Exception e){ e.printStackTrace(); }
    }

    void deletePickup() {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM pickup WHERE pickup_id=?")) {
            ps.setInt(1, Integer.parseInt(idField.getText()));
            ps.executeUpdate();
            loadTable();
            JOptionPane.showMessageDialog(this, "Pickup Deleted!");
        } catch(Exception e){ e.printStackTrace(); }
    }

    void searchPickup() {
        model.setRowCount(0); // clear table
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT p.pickup_id, f.name AS food_name, v.name AS volunteer_name, p.status " +
                             "FROM pickup p " +
                             "JOIN food_listing f ON p.food_id = f.food_id " +
                             "JOIN volunteers v ON p.volunteer_id = v.volunteer_id " +
                             "WHERE f.name LIKE ? OR v.name LIKE ? OR p.status LIKE ? OR p.pickup_id LIKE ?")) {
            String keyword = "%" + searchField.getText().trim() + "%";
            ps.setString(1, keyword);
            ps.setString(2, keyword);
            ps.setString(3, keyword);
            ps.setString(4, keyword);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("pickup_id"),
                        rs.getString("food_name"),
                        rs.getString("volunteer_name"),
                        rs.getString("status")
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args){
        new PickupForm();
    }
}