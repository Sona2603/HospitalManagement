package com.appoint;

import java.sql.*;
import com.db.DatabaseConnection;

public class AppointmentManager {

    public static String bookAppointment(int patientId, String disease, String appointmentDate) {
        try (Connection conn = DatabaseConnection.connect()) {
            if (conn == null) {
                return "❌ Database connection failed.";
            }

            // Validate patient
            String patientCheck = "SELECT * FROM patients WHERE patient_id = ?";
            PreparedStatement patientStmt = conn.prepareStatement(patientCheck);
            patientStmt.setInt(1, patientId);
            ResultSet patientRs = patientStmt.executeQuery();
            if (!patientRs.next()) {
                return "❌ Invalid patient ID: " + patientId;
            }

            // ✅ Step 0: Map disease to specialization
            String specialization = getSpecializationForDisease(disease);
            if (specialization == null) {
                return "❌ No doctor available for disease: " + disease;
            }

            // Step 1: Find a doctor for the specialization
            String doctorQuery = "SELECT doctor_id, availability_start FROM doctors WHERE specialization = ? ORDER BY availability_start LIMIT 1";
            PreparedStatement doctorStmt = conn.prepareStatement(doctorQuery);
            doctorStmt.setString(1, specialization);
            ResultSet doctorRs = doctorStmt.executeQuery();

            if (doctorRs.next()) {
                int doctorId = doctorRs.getInt("doctor_id");
                Time startTime = doctorRs.getTime("availability_start");

                if (startTime == null) {
                    return "❌ Doctor's start time not set.";
                }

                // Step 2: Get the last appointment time
                String timeQuery = "SELECT appointment_time FROM appointments WHERE doctor_id = ? AND appointment_date = ? ORDER BY appointment_time DESC LIMIT 1";
                PreparedStatement timeStmt = conn.prepareStatement(timeQuery);
                timeStmt.setInt(1, doctorId);
                timeStmt.setString(2, appointmentDate);
                ResultSet timeRs = timeStmt.executeQuery();

                Time nextAvailableTime = startTime;
                if (timeRs.next()) {
                    nextAvailableTime = Time.valueOf(timeRs.getTime("appointment_time").toLocalTime().plusMinutes(30));
                }

                // Step 3: Insert appointment
                String insertQuery = "INSERT INTO appointments (patient_id, doctor_id, appointment_date, appointment_time) VALUES (?, ?, ?, ?)";
                PreparedStatement insertStmt = conn.prepareStatement(insertQuery);
                insertStmt.setInt(1, patientId);
                insertStmt.setInt(2, doctorId);
                insertStmt.setString(3, appointmentDate);
                insertStmt.setTime(4, nextAvailableTime);
                insertStmt.executeUpdate();

                return "✅ Appointment booked with Doctor ID: " + doctorId + " (" + specialization + ") on " + appointmentDate + " at " + nextAvailableTime;
            } else {
                return "❌ No available doctor for specialization: " + specialization;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return "❌ Error occurred while booking appointment: " + e.getMessage();
        }
    }

    // 🔁 Mapping diseases to specializations
    public static String getSpecializationForDisease(String disease) {
        disease = disease.toLowerCase();
        switch (disease) {
            // General Medicine
            case "fever": case "cold": case "headache": case "cough":
            case "body pain": case "vomiting": case "diarrhea": case "fatigue":
                return "General Medicine";

            // Cardiology
            case "chest pain": case "heart disease": case "high blood pressure":
            case "palpitations": case "irregular heartbeat":
                return "Cardiology";

            // Neurology
            case "migraine": case "seizure": case "stroke":
            case "memory loss": case "paralysis":
                return "Neurology";

            // Dermatology
            case "acne": case "skin rash": case "eczema": case "psoriasis": case "hair fall":
                return "Dermatology";

            // Pediatrics
            case "fever in child": case "child vomiting": case "growth issues":
            case "vaccination": case "cough in child":
                return "Pediatrics";

            // Orthopedics
            case "joint pain": case "fracture": case "arthritis": case "back pain": case "knee pain":
                return "Orthopedics";

            // Gynecology
            case "pcos": case "menstrual cramps": case "pregnancy":
            case "vaginal infection": case "hormonal imbalance":
                return "Gynecology";

            // ENT
            case "ear pain": case "throat infection": case "sinus":
            case "hearing loss": case "nose bleeding":
                return "ENT";

            // Psychiatry
            case "depression": case "anxiety": case "stress":
            case "insomnia": case "mental disorder":
                return "Psychiatry";

            // Ophthalmology
            case "blurry vision": case "eye pain": case "red eyes":
            case "cataract": case "dry eyes":
                return "Ophthalmology";

            default:
                return null;
        }
    }
}
