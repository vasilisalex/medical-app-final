-- Seed doctors referenced across tests
INSERT INTO doctor (
    id, amka, firstname, lastname, email, passwordhash, specialty,
    licensenumber, medicalassociation, phone, officestreet, officecity, officepostalcode
)
VALUES
  (nextval('doctor_seq'), '11111111111', 'Γιάννης', 'Παπαδόπουλος', 'doca@example.com',
   '$2a$10$GHh4Rwwlvde1eUSk0llHueCIweVToJRBzXpiVmXGTk0zwLe.42VvK',
   'Καρδιολογία', 'ΑΤΤ-10001', 'Ιατρικός Σύλλογος Αθηνών', '2106543210',
   'Λεωφόρος Συγγρού 210', 'Αθήνα', '11745'),
  (nextval('doctor_seq'), '22222222222', 'Μαρία', 'Καραγιάννη', 'docb@example.com',
   '$2a$10$GHh4Rwwlvde1eUSk0llHueCIweVToJRBzXpiVmXGTk0zwLe.42VvK',
   'Ενδοκρινολογία', 'ΑΤΤ-20002', 'Ιατρικός Σύλλογος Πειραιά', '2107778899',
   'Ηρώων Πολυτεχνείου 35', 'Πειραιάς', '18535'),
  (nextval('doctor_seq'), '30030030030', 'Γιάννης', 'Παπαδόπουλος', 'giannis.papadopoulos@example.gr',
   '$2a$10$dR4PmXzHPO1E06Z23UV4tONo.jwnln4iAZOhRXuQSGcAhkLwZ.gg.',
   'Καρδιολογία', 'ΑΤΤ-123456', 'Ιατρικός Σύλλογος Αθηνών', '2104512367',
   'Αγίου Κωνσταντίνου 12', 'Αθήνα', '10437'),
  (nextval('doctor_seq'), '40040040040', 'Μαρία', 'Καραγιάννη', 'maria.karagianni@example.gr',
   '$2a$10$dR4PmXzHPO1E06Z23UV4tONo.jwnln4iAZOhRXuQSGcAhkLwZ.gg.',
   'Παθολογία', 'ΑΤΤ-654321', 'Ιατρικός Σύλλογος Πειραιά', '2109988776',
   'Ελευθερίου Βενιζέλου 5', 'Πειραιάς', '18532')
ON CONFLICT (amka) DO NOTHING;

-- Seed patients required for scenarios
INSERT INTO patient (
    id, amka, firstname, lastname, dateofbirth, phone, email, afm, idnumber, insurancetype,
    addressstreet, addresscity, addresspostalcode, createdat, updatedat, createdby_id
)
VALUES
  (nextval('patient_seq'), '99999999999', 'Παναγιώτης', 'Αντωνίου', DATE '1981-06-12',
   '6945123456', 'pan.antonioy@example.gr', '123456789', 'ΑΒ6789', 'public',
   'Ελ. Βενιζέλου 18', 'Νέα Σμύρνη', '17123', NOW(), NOW(),
   (SELECT id FROM doctor WHERE amka = '11111111111')),
  (nextval('patient_seq'), '60606060606', 'Σοφία', 'Γεωργίου', DATE '1990-11-03',
   '6944001122', 'sofia.georgiou@example.gr', '234567890', 'ΑΒ7890', 'public',
   'Πατησίων 143', 'Αθήνα', '11255', NOW(), NOW(),
   (SELECT id FROM doctor WHERE amka = '11111111111')),
  (nextval('patient_seq'), '70707070707', 'Χρήστος', 'Μακρής', DATE '1975-02-08',
   '6933557799', 'christos.makris@example.gr', '345678901', 'ΑΒ8901', 'public',
   'Αγίου Ανδρέα 6', 'Πειραιάς', '18541', NOW(), NOW(),
   (SELECT id FROM doctor WHERE amka = '22222222222')),
  (nextval('patient_seq'), '55555555555', 'Αθηνά', 'Λεβέντη', DATE '1985-05-20',
   '6945123456', 'athina.leventi@example.gr', '987654321', 'ΒΧ4321', 'public',
   'Πατησίων 101', 'Αθήνα', '11472', NOW(), NOW(),
   (SELECT id FROM doctor WHERE amka = '30030030030'))
ON CONFLICT (amka) DO NOTHING;

-- Seed reference medical record for patient 999... created by doctor 111...
INSERT INTO medicalrecord (
    id, date, sickness, medication, exams, visittype, facility, doctorspecialty, symptoms,
    diagnosiscode, dosage, followupdate, notes, doctor_id, patient_id, createdat, updatedat
)
SELECT nextval('medicalrecord_seq'), DATE '2024-01-15', 'Καταγραφή δημιουργίας', 'Μετοπρολόλη 50mg',
       'ΗΚΓ 12 καταγραφών', 'Τακτικό ραντεβού', 'Ιδιωτικό ιατρείο Συγγρού', 'Καρδιολογία',
       'Ταχυκαρδία, δυσφορία', 'I49', '1 δισκίο|30 ημέρες', DATE '2024-02-15', 'Αρχικό ιστορικό για δοκιμές',
       d.id, p.id, NOW(), NOW()
FROM doctor d
JOIN patient p ON p.amka = '99999999999'
WHERE d.amka = '11111111111'
ON CONFLICT DO NOTHING;
