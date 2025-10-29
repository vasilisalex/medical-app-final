package org.medical.service;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import jakarta.inject.Inject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.medical.dto.RegisterPatientDTO;
import org.medical.error.ApiException;
import org.medical.model.Patient;
import org.medical.support.TestData;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
class PatientServiceTest {

    @Inject
    PatientService patientService;

    @Inject
    TestData testData;

    @BeforeEach
    void ensureSeedData() {
        testData.ensureDataset();
    }

    @Test
    @TestSecurity(user = "11111111111", roles = {"doctor"})
    void update_conflictAmka() {
        // create a new patient
        RegisterPatientDTO dto = new RegisterPatientDTO();
        dto.amka = "12345678901";
        dto.firstName = "Test";
        dto.lastName = "Patient";
        dto.dateOfBirth = LocalDate.of(1990,1,1);
        dto.phone = "2100000000";
        dto.email = "p@test.com";
        dto.afm = "123456789";
        dto.idNumber = "AB123456";
        dto.insuranceType = "public";
        dto.addressStreet = "Street 1";
        dto.addressCity = "Athens";
        dto.addressPostalCode = "12345";
        Patient p = patientService.register(dto);

        // try to update AMKA to an existing seeded one (99999999999)
        RegisterPatientDTO up = new RegisterPatientDTO();
        up.amka = "99999999999"; // seeded P AMKA
        up.firstName = p.firstName;
        up.lastName = p.lastName;
        up.dateOfBirth = p.dateOfBirth;
        up.phone = p.phone;
        up.email = p.email;
        up.afm = p.afm;
        up.idNumber = p.idNumber;
        up.insuranceType = p.insuranceType;
        up.addressStreet = p.addressStreet;
        up.addressCity = p.addressCity;
        up.addressPostalCode = p.addressPostalCode;

        ApiException ex = assertThrows(ApiException.class, () -> patientService.update(p.id, up));
        assertEquals("conflict", ex.code);
        assertEquals(409, ex.status);
    }
}
