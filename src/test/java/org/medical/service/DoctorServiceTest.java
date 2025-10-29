package org.medical.service;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import jakarta.inject.Inject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import io.quarkus.elytron.security.common.BcryptUtil;
import org.medical.dto.ChangePasswordDTO;
import org.medical.dto.UpdateDoctorDTO;
import org.medical.error.ApiException;
import org.medical.model.Doctor;
import org.medical.support.TestData;

import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
class DoctorServiceTest {

    @Inject
    DoctorService doctorService;

    @Inject
    TestData testData;

    @BeforeEach
    void ensureSeedData() {
        testData.ensureDataset();
    }

    @Test
    @TestSecurity(user = "11111111111", roles = {"doctor"})
    void updateMe_conflictEmail() {
        UpdateDoctorDTO dto = new UpdateDoctorDTO();
        Doctor me = doctorService.getCurrentDoctor();
        dto.firstName = me.firstName;
        dto.lastName = me.lastName;
        dto.email = "docb@example.com"; // seeded B email
        dto.specialty = me.specialty;
        dto.licenseNumber = me.licenseNumber;
        dto.medicalAssociation = me.medicalAssociation;
        dto.phone = me.phone;
        dto.officeStreet = me.officeStreet;
        dto.officeCity = me.officeCity;
        dto.officePostalCode = me.officePostalCode;

        ApiException ex = assertThrows(ApiException.class, () -> doctorService.updateMe(dto));
        assertEquals("conflict", ex.code);
        assertEquals(409, ex.status);
    }

    @Test
    @TestSecurity(user = "11111111111", roles = {"doctor"})
    void changePassword_wrongCurrent_returnsUnauthorized() {
        ChangePasswordDTO dto = new ChangePasswordDTO();
        dto.currentPassword = "WRONG";
        dto.newPassword = "Abcdef1!";
        dto.confirmPassword = "Abcdef1!";
        ApiException ex = assertThrows(ApiException.class, () -> doctorService.changePassword(dto));
        assertEquals("unauthorized", ex.code);
        assertEquals(401, ex.status);
    }

    @Test
    @TestSecurity(user = "11111111111", roles = {"doctor"})
    void login_success_returnsToken() {
        var dto = new org.medical.dto.LoginDoctorDTO();
        dto.amka = "11111111111";
        dto.password = "Abcdef1!";
        String token = doctorService.login(dto);
        assertNotNull(token);
        assertFalse(token.isBlank());
    }

    @Test
    @TestSecurity(user = "11111111111", roles = {"doctor"})
    void login_notFound_throws404() {
        var dto = new org.medical.dto.LoginDoctorDTO();
        dto.amka = "00000000000"; // not existing
        dto.password = "Abcdef1!";
        ApiException ex = assertThrows(ApiException.class, () -> doctorService.login(dto));
        assertEquals("not_found", ex.code);
        assertEquals(404, ex.status);
    }

    @Test
    @TestSecurity(user = "33333333333", roles = {"doctor"})
    void changePassword_success_updatesHash() {
        // register a new doctor that matches the TestSecurity identity
        var reg = new org.medical.dto.RegisterDoctorDTO();
        reg.amka = "33333333333";
        reg.firstName = "Demo";
        reg.lastName = "User";
        reg.email = "doc333@example.com";
        reg.password = "Abcdef1!";
        reg.confirmPassword = "Abcdef1!";
        reg.specialty = "General";
        reg.licenseNumber = "LIC-333";
        reg.medicalAssociation = "Assoc";
        reg.phone = "2100000333";
        reg.officeStreet = "Street 3";
        reg.officeCity = "Athens";
        reg.officePostalCode = "12345";
        doctorService.register(reg);

        ChangePasswordDTO dto = new ChangePasswordDTO();
        dto.currentPassword = "Abcdef1!";
        dto.newPassword = "Abcdef1!"; // same pattern accepted
        dto.confirmPassword = "Abcdef1!";
        doctorService.changePassword(dto);

        Doctor me = doctorService.getCurrentDoctor();
        assertTrue(BcryptUtil.matches("Abcdef1!", me.passwordHash));
    }
}
