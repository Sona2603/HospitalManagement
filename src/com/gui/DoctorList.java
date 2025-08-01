package com.gui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import com.db.DatabaseConnection;
import java.awt.event.*;
import java.sql.*;

public class DoctorList {
    JFrame frame;
    JTextField filterField;
    JTable table;
    DefaultTableModel model;

    public DoctorList() {
        // Apply Look & Feel
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            System.out.println("Nimbus not available.");
        }

        frame = new JFrame("Doctor List");

        JLabel lblFilter = new JLabel("Filter by Specialization:");
        lblFilter.setBounds(30, 20, 150, 30);
        filterField = new JTextField();
        filterField.setBounds(180, 20, 150, 30);

        JButton filterBtn = new JButton("Search");
        filterBtn.setBounds(340, 20, 100, 30);

        String[] columnNames = {"Doctor ID", "Name", "Specialization", "Availability"};
        model = new DefaultTableModel(columnNames, 0);
        table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBounds(30, 70, 540, 300);

        frame.add(lblFilter);
        frame.add(filterField);
        frame.add(filterBtn);
        frame.add(scrollPane);

        frame.setSize(620, 450);
        frame.setLayout(null);
        frame.setLocationRelativeTo(null); // Center window
        frame.setVisible(true);

        filterBtn.addActionListener(e -> {
            String specialization = filterField.getText().trim();
            loadDoctorData(specialization);
        });

        loadDoctorData(""); // Load all initially
    }

    private void loadDoctorData(String specialization) {
        try (Connection conn = DatabaseConnection.connect()) {
            if (conn == null) {
                JOptionPane.showMessageDialog(frame, "Database connection failed.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String query = "SELECT doctor_id, name, specialization, availability_start FROM doctors";
            if (!specialization.isEmpty()) {
                query += " WHERE specialization LIKE ?";
            }

            PreparedStatement stmt = conn.prepareStatement(query);
            if (!specialization.isEmpty()) {
                stmt.setString(1, "%" + specialization + "%");
            }

            ResultSet rs = stmt.executeQuery();
            model.setRowCount(0);

            while (rs.next()) {
                int doctorId = rs.getInt("doctor_id");
                String name = rs.getString("name");
                String spec = rs.getString("specialization");
                String availableTime = rs.getTime("availability_start").toString();

                model.addRow(new Object[]{doctorId, name, spec, availableTime});
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(frame, "Error loading doctors: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
