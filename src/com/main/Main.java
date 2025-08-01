package com.main;

import javax.swing.*;


import java.awt.*;
import com.appoint.AppointmentManager;
import com.appoint.PatientManager;
import com.gui.DoctorList;

public class Main {
    public static void main(String[] args) {
        // Set Nimbus Look and Feel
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

        JFrame frame = new JFrame("MediBook – A Doctor Appointment Booking System");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(600, 550);
        frame.setLocationRelativeTo(null);

        // Layout setup
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10); // spacing
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel nameLbl = new JLabel("Patient Name:");
        JTextField nameField = new JTextField(20);

        JLabel ageLbl = new JLabel("Age:");
        JTextField ageField = new JTextField(20);

        JLabel genderLbl = new JLabel("Gender:");
        JComboBox<String> genderCombo = new JComboBox<>(new String[]{"Male", "Female", "Other"});

        JLabel contactLbl = new JLabel("Contact:");
        JTextField contactField = new JTextField(20);

        JLabel diseaseLbl = new JLabel("Disease:");
        JTextField diseaseField = new JTextField(20);

        JLabel dateLbl = new JLabel("Appointment Date (yyyy-mm-dd):");
        JTextField dateField = new JTextField(20);

        JButton bookBtn = new JButton("Book Appointment");
        JButton viewDoctorsBtn = new JButton("View Doctor List");

        JLabel statusLabel = new JLabel("");

        int y = 0;

        gbc.gridx = 0; gbc.gridy = y;
        panel.add(nameLbl, gbc);
        gbc.gridx = 1;
        panel.add(nameField, gbc);

        gbc.gridx = 0; gbc.gridy = ++y;
        panel.add(ageLbl, gbc);
        gbc.gridx = 1;
        panel.add(ageField, gbc);

        gbc.gridx = 0; gbc.gridy = ++y;
        panel.add(genderLbl, gbc);
        gbc.gridx = 1;
        panel.add(genderCombo, gbc);

        gbc.gridx = 0; gbc.gridy = ++y;
        panel.add(contactLbl, gbc);
        gbc.gridx = 1;
        panel.add(contactField, gbc);

        gbc.gridx = 0; gbc.gridy = ++y;
        panel.add(diseaseLbl, gbc);
        gbc.gridx = 1;
        panel.add(diseaseField, gbc);

        gbc.gridx = 0; gbc.gridy = ++y;
        panel.add(dateLbl, gbc);
        gbc.gridx = 1;
        panel.add(dateField, gbc);

        gbc.gridx = 0; gbc.gridy = ++y; gbc.gridwidth = 2;
        panel.add(bookBtn, gbc);

        gbc.gridy = ++y;
        panel.add(viewDoctorsBtn, gbc);

        gbc.gridy = ++y;
        panel.add(statusLabel, gbc);

        frame.add(panel);
        frame.setVisible(true);

        // Action Listeners
        bookBtn.addActionListener(e -> {
            try {
                String name = nameField.getText();
                String ageText = ageField.getText();
                String gender = genderCombo.getSelectedItem().toString();
                String contact = contactField.getText();
                String disease = diseaseField.getText();
                String date = dateField.getText();

                if (name.isEmpty() || ageText.isEmpty() || gender.isEmpty() || contact.isEmpty() || disease.isEmpty() || date.isEmpty()) {
                    statusLabel.setText("❌ All fields are required.");
                    return;
                }

                int age;
                try {
                    age = Integer.parseInt(ageText);
                } catch (NumberFormatException ex) {
                    statusLabel.setText("❌ Age must be a number.");
                    return;
                }

                int patientId = PatientManager.registerPatient(name, age, gender, contact, disease);
                if (patientId == -1) {
                    statusLabel.setText("❌ Patient registration failed.");
                    return;
                }

                String result = AppointmentManager.bookAppointment(patientId, disease, date);
                statusLabel.setText(result);

            } catch (Exception ex) {
                statusLabel.setText("❌ Error: " + ex.getMessage());
            }
        });

        viewDoctorsBtn.addActionListener(e -> new DoctorList());
    }
}
