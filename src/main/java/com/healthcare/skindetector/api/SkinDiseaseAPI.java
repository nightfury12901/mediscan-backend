package com.healthcare.skindetector.api;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.healthcare.skindetector.database.DatabaseManager;
import com.healthcare.skindetector.models.Diagnosis;
import com.healthcare.skindetector.models.Patient;
import com.healthcare.skindetector.vertexai.VertexAIPredictor;

@SpringBootApplication
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:3000") // Allow Next.js dev server
public class SkinDiseaseAPI {

    private final DatabaseManager dbManager = DatabaseManager.getInstance();
    private final VertexAIPredictor predictor = new VertexAIPredictor();

    public static void main(String[] args) {
        SpringApplication.run(SkinDiseaseAPI.class, args);
    }

    // Analyze skin image endpoint
    @PostMapping("/analyze")
    public ResponseEntity<Map<String, Object>> analyzeSkinImage(
            @RequestParam("image") MultipartFile image) {

        try {
            // Save uploaded file temporarily
            File tempFile = File.createTempFile("skin-", ".jpg");
            image.transferTo(tempFile);

            // Get AI prediction
            String prediction = predictor.predictSkinDisease(tempFile);

            // Parse prediction result
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("prediction", extractPrediction(prediction));
            response.put("confidence", extractConfidence(prediction));
            response.put("rawResult", prediction);

            // Clean up temp file
            tempFile.delete();

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorResponse);
        }
    }

    // Save patient endpoint
    @PostMapping("/patients")
    public ResponseEntity<Map<String, Object>> savePatient(@RequestBody Patient patient) {
        try {
            int patientId = dbManager.savePatient(patient);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("patientId", patientId);
            response.put("message", "Patient saved successfully");

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorResponse);
        }
    }

    // Save diagnosis endpoint
    @PostMapping("/diagnoses")
    public ResponseEntity<Map<String, Object>> saveDiagnosis(@RequestBody Diagnosis diagnosis) {
        try {
            dbManager.saveDiagnosis(diagnosis);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Diagnosis saved successfully");

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorResponse);
        }
    }

    // Get all patients endpoint - includes latest diagnosis for each patient
    @GetMapping("/patients")
    public ResponseEntity<Map<String, Object>> getAllPatients() {
        try {
            List<Patient> patients = dbManager.getAllPatientsWithLatestDiagnosis();

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("patients", patients);
            response.put("count", patients.size());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorResponse);
        }
    }

    // Get patient diagnoses endpoint
    @GetMapping("/patients/{patientId}/diagnoses")
    public ResponseEntity<Map<String, Object>> getPatientDiagnoses(
            @PathVariable int patientId) {
        try {
            List<Diagnosis> diagnoses = dbManager.getDiagnosesByPatient(patientId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("diagnoses", diagnoses);
            response.put("count", diagnoses.size());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorResponse);
        }
    }

    // Helper methods
    private String extractPrediction(String result) {
        if (result.contains("Detected Condition:")) {
            int start = result.indexOf("Detected Condition:") + 20;
            int end = result.indexOf("\n", start);
            if (end > start) {
                return result.substring(start, end).trim();
            }
        }
        return "Unknown";
    }

    private double extractConfidence(String result) {
        if (result.contains("Confidence Level:")) {
            try {
                int start = result.indexOf("Confidence Level:") + 18;
                int end = result.indexOf("%", start);
                if (end > start) {
                    return Double.parseDouble(result.substring(start, end).trim());
                }
            } catch (Exception e) {
                // Fallback
            }
        }
        return 0.0;
    }
}
