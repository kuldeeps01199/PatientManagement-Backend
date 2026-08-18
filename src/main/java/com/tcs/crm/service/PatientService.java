package com.tcs.crm.service;

import com.tcs.crm.dto.PatientDTO;
import com.tcs.crm.entity.Patient;
import com.tcs.crm.entity.User;
import com.tcs.crm.repository.PatientRepository;
import com.tcs.crm.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class PatientService {

    private final PatientRepository patientRepository;
    private final UserRepository userRepository;

    public PatientService(
            PatientRepository patientRepository,
            UserRepository userRepository) {

        this.patientRepository = patientRepository;
        this.userRepository = userRepository;
    }

    // =========================
    // ADMIN METHODS
    // =========================

    public PatientDTO createPatient(Patient patient) {

        Patient savedPatient = patientRepository.save(patient);

        return convertToDTO(savedPatient);
    }

    public List<PatientDTO> getAllPatients() {

        return patientRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public Optional<PatientDTO> getPatientById(Long id) {

        return patientRepository.findById(id)
                .map(this::convertToDTO);
    }

    public Optional<PatientDTO> updatePatient(
            Long id,
            Patient patient) {

        return patientRepository.findById(id)
                .map(existingPatient -> {

                    updateFields(existingPatient, patient);

                    Patient updatedPatient =
                            patientRepository.save(existingPatient);

                    return convertToDTO(updatedPatient);
                });
    }

    public boolean deletePatient(Long id) {

        if (!patientRepository.existsById(id)) {
            return false;
        }

        patientRepository.deleteById(id);
        return true;
    }

    // =========================
    // USER - MY PROFILE
    // =========================

    public Optional<PatientDTO> getMyProfile(String username) {

        Optional<User> user =
                userRepository.findByUsername(username);

        if (user.isEmpty()) {
            return Optional.empty();
        }

        return patientRepository
                .findByUserId(user.get().getId())
                .map(this::convertToDTO);
    }

    public PatientDTO createMyProfile(
            String username,
            Patient patient) {

        User user = userRepository
                .findByUsername(username)
                .orElseThrow(() ->
                        new RuntimeException("User not found")
                );

        Optional<Patient> existingProfile =
                patientRepository.findByUserId(user.getId());

        if (existingProfile.isPresent()) {
            throw new RuntimeException(
                    "Patient profile already exists"
            );
        }

        patient.setUser(user);

        Patient savedPatient =
                patientRepository.save(patient);

        return convertToDTO(savedPatient);
    }

    public Optional<PatientDTO> updateMyProfile(
            String username,
            Patient patient) {

        Optional<User> user =
                userRepository.findByUsername(username);

        if (user.isEmpty()) {
            return Optional.empty();
        }

        Optional<Patient> existingProfile =
                patientRepository.findByUserId(user.get().getId());

        if (existingProfile.isEmpty()) {
            return Optional.empty();
        }

        Patient existingPatient = existingProfile.get();

        updateFields(existingPatient, patient);

        Patient updatedPatient =
                patientRepository.save(existingPatient);

        return Optional.of(
                convertToDTO(updatedPatient)
        );
    }

    // =========================
    // COMMON UPDATE LOGIC
    // =========================

    private void updateFields(
            Patient existingPatient,
            Patient patient) {

        if (patient.getPhoneNumber() != null) {
            existingPatient.setPhoneNumber(
                    patient.getPhoneNumber()
            );
        }

        if (patient.getDateOfBirth() != null) {
            existingPatient.setDateOfBirth(
                    patient.getDateOfBirth()
            );
        }

        if (patient.getOccupation() != null) {
            existingPatient.setOccupation(
                    patient.getOccupation()
            );
        }

        if (patient.getNationality() != null) {
            existingPatient.setNationality(
                    patient.getNationality()
            );
        }

        if (patient.getPpsn() != null) {
            existingPatient.setPpsn(
                    patient.getPpsn()
            );
        }

        if (patient.getAddressLine1() != null) {
            existingPatient.setAddressLine1(
                    patient.getAddressLine1()
            );
        }

        if (patient.getAddressLine2() != null) {
            existingPatient.setAddressLine2(
                    patient.getAddressLine2()
            );
        }

        if (patient.getCity() != null) {
            existingPatient.setCity(
                    patient.getCity()
            );
        }

        if (patient.getCounty() != null) {
            existingPatient.setCounty(
                    patient.getCounty()
            );
        }

        if (patient.getState() != null) {
            existingPatient.setState(
                    patient.getState()
            );
        }

        if (patient.getCountry() != null) {
            existingPatient.setCountry(
                    patient.getCountry()
            );
        }

        if (patient.getZipCode() != null) {
            existingPatient.setZipCode(
                    patient.getZipCode()
            );
        }

        if (patient.getProfileImageKey() != null) {
            existingPatient.setProfileImageKey(
                    patient.getProfileImageKey()
            );
        }

        if (patient.getStatus() != null) {
            existingPatient.setStatus(
                    patient.getStatus()
            );
        }

        if (patient.getProfileStatus() != null) {
            existingPatient.setProfileStatus(
                    patient.getProfileStatus()
            );
        }

        if (patient.getUpdatedAt() != null) {
            existingPatient.setUpdatedAt(
                    patient.getUpdatedAt()
            );
        }

        if (patient.getUpdatedBy() != null) {
            existingPatient.setUpdatedBy(
                    patient.getUpdatedBy()
            );
        }
    }

    // =========================
    // ENTITY -> DTO
    // =========================

    private PatientDTO convertToDTO(Patient patient) {

        PatientDTO dto = new PatientDTO();

        dto.setId(patient.getId());

        if (patient.getUser() != null) {
            dto.setUserId(
                    patient.getUser().getId()
            );
        }

        dto.setPhoneNumber(
                patient.getPhoneNumber()
        );

        dto.setDateOfBirth(
                patient.getDateOfBirth()
        );

        dto.setOccupation(
                patient.getOccupation()
        );

        dto.setNationality(
                patient.getNationality()
        );

        dto.setPpsn(
                patient.getPpsn()
        );

        dto.setAddressLine1(
                patient.getAddressLine1()
        );

        dto.setCity(
                patient.getCity()
        );

        dto.setState(
                patient.getState()
        );

        dto.setCountry(
                patient.getCountry()
        );

        dto.setZipCode(
                patient.getZipCode()
        );

        dto.setProfileImageKey(
                patient.getProfileImageKey()
        );

        dto.setStatus(
                patient.getStatus()
        );

        dto.setProfileStatus(
                patient.getProfileStatus()
        );

        dto.setAddressLine2(
                patient.getAddressLine2()
        );

        dto.setCounty(
                patient.getCounty()
        );

        dto.setCreatedAt(
                patient.getCreatedAt()
        );

        dto.setCreatedBy(
                patient.getCreatedBy()
        );

        dto.setUpdatedAt(
                patient.getUpdatedAt()
        );

        dto.setUpdatedBy(
                patient.getUpdatedBy()
        );

        return dto;
    }
}