package com.foodrescue;
import javax.swing.*;
import java.awt.event.*;

public class MAIN extends JFrame {

    public MAIN() {
        setTitle("Food Rescue Management System");
        setSize(400, 400);
        setLayout(null);

        JLabel label = new JLabel("Select Module:");
        label.setBounds(120, 20, 200, 30);
        add(label);

        JButton donorBtn = new JButton("Donor");
        donorBtn.setBounds(120, 70, 150, 30);
        add(donorBtn);

        JButton ngoBtn = new JButton("NGO");
        ngoBtn.setBounds(120, 110, 150, 30);
        add(ngoBtn);

        JButton volunteerBtn = new JButton("Volunteer");
        volunteerBtn.setBounds(120, 150, 150, 30);
        add(volunteerBtn);

        JButton foodBtn = new JButton("Food Listing");
        foodBtn.setBounds(120, 190, 150, 30);
        add(foodBtn);

        JButton pickupBtn = new JButton("Pickup");
        pickupBtn.setBounds(120, 230, 150, 30);
        add(pickupBtn);

        // Button Actions
        donorBtn.addActionListener(e -> new DonorForm());
        ngoBtn.addActionListener(e -> new NGOForm());
        volunteerBtn.addActionListener(e -> new VolunteerForm());
        foodBtn.addActionListener(e -> new FoodForm());
        pickupBtn.addActionListener(e -> new PickupForm());

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
    }

    public static void main(String[] args) {
        new MAIN();
    }
}