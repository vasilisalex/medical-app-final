package org.medical.service;

import io.quarkus.elytron.security.common.BcryptUtil;
import io.quarkus.security.identity.SecurityIdentity;
import io.smallrye.jwt.build.Jwt;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.medical.dto.ChangePasswordDTO;
import org.medical.dto.LoginDoctorDTO;
import org.medical.dto.RegisterDoctorDTO;
import org.medical.dto.UpdateDoctorDTO;
import org.medical.model.Doctor;
import org.medical.dto.DoctorProfileDTO;

import java.time.Duration;

@ApplicationScoped
public class DoctorService {

    @Inject
    SecurityIdentity identity;

    @Inject
    AuditService audit;

    @Transactional
    public Doctor register(RegisterDoctorDTO dto) {
        if (!dto.password.equals(dto.confirmPassword)) {
            throw org.medical.error.ApiException.badRequest(
                    "Ο κωδικός δεν ταιριάζει με την επιβεβαίωση");
        }

        String amka = dto.amka.trim();
        String email = dto.email.trim().toLowerCase();
        boolean exists = Doctor.find("amka", amka).count() > 0
                || Doctor.find("email", email).count() > 0;
        if (exists) {
            throw org.medical.error.ApiException.conflict(
                    "Υπάρχει ήδη γιατρός με αυτό το AMKA ή email");
        }

        Doctor doctor = new Doctor();
        doctor.amka = amka;
        doctor.firstName = dto.firstName.trim();
        doctor.lastName = dto.lastName.trim();
        doctor.email = email;
        doctor.specialty = dto.specialty.trim();
        doctor.licenseNumber = dto.licenseNumber.trim();
        doctor.medicalAssociation = dto.medicalAssociation.trim();
        doctor.phone = dto.phone.trim();
        doctor.officeStreet = dto.officeStreet.trim();
        doctor.officeCity = dto.officeCity.trim();
        doctor.officePostalCode = dto.officePostalCode.trim();
        doctor.passwordHash = BcryptUtil.bcryptHash(dto.password);
        doctor.persist();
        audit.logDoctor("REGISTER_DOCTOR", doctor);
        return doctor;
    }

    public String login(LoginDoctorDTO dto) {
        Doctor doctor = Doctor.find("amka", dto.amka.trim()).firstResult();
        if (doctor == null) {
            throw org.medical.error.ApiException.notFound("Δεν βρέθηκε γιατρός");
        }
        if (!BcryptUtil.matches(dto.password, doctor.passwordHash)) {
            throw org.medical.error.ApiException.unauthorized("Λανθασμένος κωδικός");
        }
        audit.logDoctor("LOGIN", doctor);
        return Jwt.claims()
                .subject(doctor.amka)
                .issuer("medical-app")
                .groups("doctor")
                .claim("firstName", doctor.firstName)
                .claim("lastName", doctor.lastName)
                .expiresIn(Duration.ofHours(4))
                .sign();
    }

    public Doctor getCurrentDoctor() {
        String amka = identity.getPrincipal().getName();
        Doctor d = Doctor.find("amka", amka).firstResult();
        if (d == null) throw org.medical.error.ApiException.notFound("Δεν βρέθηκε γιατρός");
        return d;
    }

    public DoctorProfileDTO toProfileDTO(Doctor d) {
        DoctorProfileDTO dto = new DoctorProfileDTO();
        dto.id = d.id;
        dto.amka = d.amka;
        dto.firstName = d.firstName;
        dto.lastName = d.lastName;
        dto.email = d.email;
        dto.specialty = d.specialty;
        dto.licenseNumber = d.licenseNumber;
        dto.medicalAssociation = d.medicalAssociation;
        dto.phone = d.phone;
        dto.officeStreet = d.officeStreet;
        dto.officeCity = d.officeCity;
        dto.officePostalCode = d.officePostalCode;
        return dto;
    }

    @Transactional
    public Doctor updateMe(UpdateDoctorDTO dto) {
        Doctor d = getCurrentDoctor();
        String newEmail = dto.email.trim().toLowerCase();
        if (!newEmail.equals(d.email)) {
            boolean exists = Doctor.find("email", newEmail).count() > 0;
            if (exists) {
                throw org.medical.error.ApiException.conflict("Το email χρησιμοποιείται ήδη");
            }
        }
        d.firstName = dto.firstName.trim();
        d.lastName = dto.lastName.trim();
        d.email = newEmail;
        d.specialty = dto.specialty.trim();
        d.licenseNumber = dto.licenseNumber.trim();
        d.medicalAssociation = dto.medicalAssociation.trim();
        d.phone = dto.phone.trim();
        d.officeStreet = dto.officeStreet.trim();
        d.officeCity = dto.officeCity.trim();
        d.officePostalCode = dto.officePostalCode.trim();
        audit.logDoctor("UPDATE_DOCTOR_PROFILE", d);
        return d;
    }

    @Transactional
    public void changePassword(ChangePasswordDTO dto) {
        Doctor d = getCurrentDoctor();
        if (!BcryptUtil.matches(dto.currentPassword, d.passwordHash)) {
            throw org.medical.error.ApiException.unauthorized("Ο τρέχων κωδικός είναι λανθασμένος");
        }
        if (!dto.newPassword.equals(dto.confirmPassword)) {
            throw org.medical.error.ApiException.badRequest("Η επιβεβαίωση κωδικού δεν ταιριάζει");
        }
        d.passwordHash = BcryptUtil.bcryptHash(dto.newPassword);
        audit.logDoctor("PASSWORD_CHANGE", d);
    }
}
