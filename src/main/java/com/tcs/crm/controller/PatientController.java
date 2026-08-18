package com.tcs.crm.controller;

import com.tcs.crm.dto.PatientDTO;
import com.tcs.crm.entity.Patient;
import com.tcs.crm.service.PatientService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/patients")
public class PatientController {

    private final PatientService patientService;

    public PatientController(PatientService patientService) {
        this.patientService = patientService;
    }

    // =========================
    // ADMIN APIs
    // =========================

    @PostMapping
    public ResponseEntity<PatientDTO> createPatient(
            @RequestBody Patient patient) {

        PatientDTO savedPatient =
                patientService.createPatient(patient);

        return ResponseEntity.ok(savedPatient);
    }

    @GetMapping
    public ResponseEntity<List<PatientDTO>> getAllPatients() {

        return ResponseEntity.ok(
                patientService.getAllPatients()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<PatientDTO> getPatientById(
            @PathVariable Long id) {

        return patientService.getPatientById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<PatientDTO> updatePatient(
            @PathVariable Long id,
            @RequestBody Patient patient) {

        return patientService.updatePatient(id, patient)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePatient(
            @PathVariable Long id) {

        boolean deleted =
                patientService.deletePatient(id);

        if (!deleted) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }

    // =========================
    // USER - MY PROFILE APIs
    // =========================

    @GetMapping("/me")
    public ResponseEntity<PatientDTO> getMyProfile(
            Authentication authentication) {

        String username = authentication.getName();

        return patientService
                .getMyProfile(username)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/me")
    public ResponseEntity<PatientDTO> createMyProfile(
            @RequestBody Patient patient,
            Authentication authentication) {

        String username = authentication.getName();

        return ResponseEntity.ok(
                patientService.createMyProfile(
                        username,
                        patient
                )
        );
    }

    @PutMapping("/me")
    public ResponseEntity<PatientDTO> updateMyProfile(
            @RequestBody Patient patient,
            Authentication authentication) {

        String username = authentication.getName();

        return patientService
                .updateMyProfile(username, patient)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}