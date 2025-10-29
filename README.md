# Medical App — README & Technical Overview

Εφαρμογή Quarkus για διαχείριση ιατρικού ιστορικού ασθενών από γιατρούς. Παρέχει REST APIs με JWT, αποθήκευση σε PostgreSQL μέσω Hibernate Panache και απλό frontend (static HTML + vanilla JS). Οι κωδικοί αποθηκεύονται ως BCrypt hashes και ισχύουν κανόνες επικύρωσης σε client και server.

—

## Περιγραφή (Features)
- Εγγραφή/Σύνδεση γιατρών (AMKA + password) και έκδοση JWT
- Διαχείριση ασθενών (create/update/delete, αναζητήσεις)
- Διαχείριση ιατρικού ιστορικού (create/read/update/delete)
- Audit logging για κάθε ενέργεια (doctorId, patientAmka, recordId, action, at)
- Επικύρωση δεδομένων (Bean Validation) και ομοιόμορφα JSON errors

—

## Stack
- Backend: Quarkus, JAX‑RS (RESTEasy Reactive), Hibernate ORM + Panache, SmallRye JWT, Bean Validation, Elytron BCrypt
- DB: PostgreSQL
- Frontend: Static HTML + vanilla JS (fetch + Bearer JWT)
- Build: Maven Wrapper, Quarkus dev mode, JAR packaging, Dockerfiles

—

## Αρχιτεκτονική
- UI: static σε `src/main/resources/META-INF/resources` (π.χ. `login.html`, `register.html`, `profile.html`). JS κάτω από `.../resources/js` για client-side validation και κλήσεις API.
- API: JAX‑RS resources κάτω από `org.medical.resource` για doctors, patients, medical records, audit logs.
- AuthN/AuthZ: JWT με ρόλο `doctor`; το subject του token είναι το AMKA του γιατρού.
- Persistence: JPA entities με Panache Active Record.

### Service Layer
- Business rules συγκεντρωμένα σε services:
  - `DoctorService`: register/login/me/updateMe/changePassword (+ mapping σε `DoctorProfileDTO`).
  - `PatientService`: list/register/update/delete/getByAmka/getMyPatients/search (+ mapping σε `PatientDTO`).
  - `MedicalRecordService`: create/getByPatient/getById/update/delete (ownership, κανόνες ημερομηνιών, auditing, mapping σε `MedicalRecordDTO`).
  - Cross‑cutting: `AuditService` (καταγραφή CREATE/READ/UPDATE/DELETE).

### Ενδεικτική ροή
1) Login → POST `/doctors/login` με AMKA/password → έκδοση JWT
2) Frontend αποθηκεύει το token (localStorage) και το στέλνει σε `Authorization: Bearer ...`
3) Προστατευμένα endpoints ανακτούν τον γιατρό μέσω `SecurityIdentity`

—

## API (JAX‑RS Resources)

### `/doctors` (DoctorResource)
- `GET /hello`: απλό health check
- `POST /register`: δημιουργία γιατρού, έλεγχος confirm password, μοναδικό AMKA/email, αποθήκευση BCrypt hash
- `POST /login`: έλεγχος credential και επιστροφή JWT
- `GET /me`: στοιχεία συνδεδεμένου γιατρού
- `PUT /me`: ενημέρωση προφίλ, έλεγχος διπλού email
- `PUT /me/password`: αλλαγή κωδικού με έλεγχο τρέχοντος και επιβεβαίωσης

### `/patients` (PatientResource)
- `GET /`: λίστα ασθενών (επιστρέφει `PatientDTO[]`)
- `POST /`: δημιουργία ασθενή (θέτει `createdBy` τον τρέχοντα γιατρό)
- `PUT /{id}`: ενημέρωση, με έλεγχο AMKA conflict (επιστρέφει `PatientDTO`)
- `DELETE /{id}`: διαγραφή (σβήνει πρώτα τα medical records)
- `GET /{amka}`: ανάγνωση προφίλ ασθενή βάσει AMKA (με audit READ, επιστρέφει `PatientDTO`)
- `GET /search?amka=`: αναζήτηση βάσει AMKA
- `GET /mine`: ασθενείς με τουλάχιστον ένα record από τον τρέχοντα γιατρό
- `GET /search-any?q=`: exact first/last name (case‑insensitive) ή partial AMKA
- `GET /search-adv?amka=&first=&last=`: συνδυαστική αναζήτηση (AND)

### `/medicalrecords` (MedicalRecordResource)
- `POST /`: δημιουργία medical record (σύνδεση σε τρέχοντα doctor και patient μέσω AMKA)
- `GET /patient/{amka}`: όλες οι εγγραφές ιστορικού ασθενή
- `GET /{id}`: ένα record
- `PUT /{id}`: ενημέρωση (μόνο ο δημιουργός‑γιατρός μπορεί να ενημερώσει, αλλιώς 403)
- `DELETE /{id}`: μόνο ο δημιουργός‑γιατρός μπορεί να διαγράψει (403 αλλιώς)
  - Τα endpoints επιστρέφουν `MedicalRecordDTO` (ή λίστα), με ενσωματωμένα στοιχεία γιατρού (`DoctorMiniDTO`).

### `/audit-logs` (AuditLogResource)
- Απαιτεί ρόλο `audit_viewer` (διακριτός από τον ρόλο των γιατρών). Δεν υπάρχει UI, view μόνο μέσω Postman/API.
- `GET /audit-logs`: αναζήτηση καταγραφών με φίλτρα (`doctorId`, `patientAmka`, `recordId`, `action`, `from`, `to`, `page`, `size`)
- `GET /audit-logs/export`: επιστροφή των ίδιων δεδομένων σε CSV (`text/csv`)

### `/dev/audit-token` (DevTokenResource)
- Μόνο σε dev/test προφίλ. Επιστρέφει JWT με group `audit_viewer` για δοκιμές (σε production γυρίζει 404).

—

## Entities (JPA/Panache)
- `Doctor`: amka (unique), ονοματεπώνυμο, email (unique), `passwordHash`, specialty, licenseNumber, medicalAssociation, phone, office address
- `Patient`: amka (unique), στοιχεία επικοινωνίας, `createdBy` (ManyToOne Doctor), διεύθυνση, timestamps
- `MedicalRecord`: κλινικά πεδία, `doctor` (ManyToOne Doctor), `patient` (ManyToOne Patient), timestamps
- `AuditLog`: `doctorId`, `patientAmka`, `recordId`, `action`, `at` με indexes

—

## DTOs & Validation
- DTOs εισόδου: `RegisterDoctorDTO`, `LoginDoctorDTO`, `UpdateDoctorDTO`, `ChangePasswordDTO`, `RegisterPatientDTO`, `CreateMedicalRecordDTO`
- DTOs εξόδου (API responses):
  - `DoctorProfileDTO` (GET/PUT `/doctors/me`)
  - `PatientDTO` (GET/POST/PUT Patients)
  - `MedicalRecordDTO` (GET/POST/PUT Medical Records) με `DoctorMiniDTO` (embedded στοιχεία γιατρού)
- Κανόνες (server‑side Bean Validation):
  - AMKA: `@Pattern("\\d{11}")` (doctor/patient/login & `patientAmka` σε medical record)
  - Phone: `@Pattern("\\d{10}")` (doctor phone)
  - TK: `@Pattern("\\d{5}")` (doctor office & patient address)
  - AFM: `@Pattern("\\d{9}")` (optional πεδίο)
  - Email: `@Email`; required με `@NotBlank`/`@NotNull`
  - Password: regex πολυπλοκότητας
  - Cross‑field: επιβεβαίωση password ελέγχεται στους resources (όχι custom validator)
  - Validation errors: HTTP 400 με `{ errors: [ { field, message } ] }` από `ValidationExceptionMapper`
  - Επιπλέον κανόνες για ιατρικό ιστορικο (server‑side):
    - `date` δεν μπορεί να είναι μελλοντική
    - `followUpDate` πρέπει να είναι μελλοντική (αν δοθεί)

—

## Security
- Αποθήκευση κωδικών: BCrypt (`io.quarkus.elytron.security.common.BcryptUtil`)
- JWT (SmallRye JWT):
  - Verification key: `src/main/resources/META-INF/publicKey.pem`
  - Signing key: `src/main/resources/META-INF/privateKey.pem` (git‑ignored, να παρέχεται τοπικά)
  - Config: `mp.jwt.verify.publickey.location`, `mp.jwt.verify.issuer`, `smallrye.jwt.sign.key.location`, `mp.jwt.token.lifetime`
- Authorization: `@RolesAllowed("doctor")`
- Claims: subject=AMKA, issuer `medical-app`, role `doctor`, basic name claims

### Ρόλοι
- `doctor`: πρόσβαση στο UI και στα endpoints ασθενών/ιατρικού ιστορικού.
- `audit_viewer`: πρόσβαση ΜΟΝΟ στα `/audit-logs` endpoints (προβολή/εξαγωγή). Δεν υπάρχει UI.

### Dev/Test Token για Audit Viewer
- Σε dev/test υπάρχει helper endpoint για έκδοση JWT με group `audit_viewer`:
  - `GET /dev/audit-token` → `{ "token": "..." }` (διαρκεί ~2 ώρες). Σε production επιστρέφει 404.
- Postman: Στον φάκελο "Dev Tools" υπάρχει request που αποθηκεύει το token στο `{{token}}`.

—

## Audit Logging
- `AuditService.log(...)`: `@Transactional`, αντλεί τον γιατρό από `SecurityIdentity` (JWT) όταν δεν δίνεται ρητά, βρίσκει `doctor.id` και κάνει persist την εγγραφή
- Χρήση: σε create/update/delete ιστορικού/ασθενών και σε reads όπου έχει νόημα (π.χ. `READ_PATIENT_PROFILE`, `READ_MEDICAL_RECORD_LIST`, `READ_MEDICAL_RECORD`)

—

## Frontend
- Σελίδες: `login.html`, `register.html`, `profile.html`, `dashboard.html`, `patient[-new|-edit].html`, `medicalrecord[-new].html`
- Client validation: AMKA 11 ψηφία (live sanitize), Phone 10, TK 5, password policy με αναλυτικά μηνύματα
- Κλήσεις API με fetch και `Authorization: Bearer <token>` από `localStorage`
- Εμφάνιση σφαλμάτων: δείχνει backend `error` ή το πρώτο validation message από `errors[]`
 - Προβολή ιατρικού ιστορικού: Η κάρτα «Στοιχεία Γιατρού» εμφανίζεται μόνο όταν ο τρέχων γιατρός δεν είναι ο δημιουργός της εγγραφής. Περιλαμβάνει ονοματεπώνυμο, ειδικότητα, διεύθυνση ιατρείου, τηλέφωνο και email.

—

## Error Handling & Conventions
Όλα τα errors γυρίζουν ομοιόμορφο JSON:

```
{ "error": "<code>", "code": "<code>", "message": "<human-friendly>", "path": "/request/path" }
```

Validation (400):

```
{ "error": "validation_error", "code": "validation_error", "message": "Validation failed", "path": "/doctors/register", "errors": [ { "field": "email", "message": "must be a well-formed email address" } ] }
```

Codes: 400 `bad_request|validation_error`, 401 `unauthorized`, 403 `forbidden`, 404 `not_found`, 409 `conflict`

—

## Dev/Test Seed Data
Σε dev και test προφίλ γίνεται αυτόματο seed ενδεικτικών δεδομένων:
- Doctor Α: AMKA `10101010101`, email `d.oikonomou@example.gr`, password `Asfaleia1!`
- Doctor Β: AMKA `20202020202`, email `e.karamitrou@example.gr`, password `Asfaleia1!`
- Patients: `50505050505`, `60606060606`, `70707070707` με δείγματα medical records (ιδιοκτησίας των παραπάνω γιατρών)

—

## Postman Collection
- Αρχείο: `postman/medical-app.postman_collection.json`
- Μεταβλητές: `{{base_url}}` (default `http://localhost:8080`), `{{token}}`, `{{patientId}}`, `{{patientAmka}}`, `{{recordId}}` + helpers για seeded data
- Φάκελοι/Κατηγορίες:
  - Doctors (login/register/me/update/password)
  - Patients (CRUD, search, search-adv, profile by AMKA)
  - Medical Records (CRUD)
  - Audit Logs (search, export CSV) — απαιτεί `audit_viewer` token
  - Dev Tools (λήψη audit viewer token σε dev/test)
  - Errors (Examples) για 400/401/403/404/409

—

## Scripts
- `scripts/curl-errors.sh`: αυτοματοποιεί κλήσεις που παράγουν τυποποιημένα σφάλματα (400/401/403/404/409). Τρέχει μετά το `mvn quarkus:dev`.

—

## Testing
- Εκτέλεση: `./mvnw test`
- Καλύπτει:
  - ApiExceptionMapper: 400/404/409 με ενιαίο envelope
  - ValidationExceptionMapper: 400 με `errors[]`
  - Security mappers: 401 χωρίς token, 403 forbidden
  - AuditService: ότι γράφει σωστά `doctorId/patientAmka/recordId/action`
  - Service Layer:
    - `DoctorServiceTest`: login (success/404), changePassword (success/401), conflict email
    - `PatientServiceTest`: conflict AMKA στο update
    - `MedicalRecordServiceTest`: κανόνες ημερομηνιών (400), ownership στο update (403)
    - `AuditLogCountsTest`: ότι οι READ εγγραφές αυξάνονται κατά το αναμενόμενο σε getByPatient/getById

## Build & Run
- Build: `./mvnw -DskipTests package`
- Dev run: `./mvnw quarkus:dev` (προεπιλογή port 8080, αλλάζει με `-Dquarkus.http.port=8081`)
- Docker: Dockerfiles (JVM/native) στο `src/main/docker/` για container builds

### Configuration (application.properties)
- DB: `quarkus.datasource.jdbc.url=jdbc:postgresql://<host>:5432/medicaldb`
- JWT: `mp.jwt.verify.publickey.location=META-INF/publicKey.pem`, `smallrye.jwt.sign.key.location=META-INF/privateKey.pem`, `mp.jwt.verify.issuer=medical-app`, `mp.jwt.token.lifetime=3600`
- Hibernate: `%dev.quarkus.hibernate-orm.database.generation=drop-and-create`, `%test.quarkus.hibernate-orm.database.generation=drop-and-create`, `quarkus.hibernate-orm.log.sql=true`

—περιστ

## Data Model (high level)

```
Doctor (id, amka[unique], firstName, lastName, email[unique], passwordHash, specialty, licenseNumber, medicalAssociation, phone, officeStreet, officeCity, officePostalCode)

Patient (id, amka[unique], firstName, lastName, dateOfBirth, phone, email, afm, idNumber, insuranceType, addressStreet, addressCity, addressPostalCode, createdBy->Doctor, createdAt, updatedAt)

MedicalRecord (id, date, sickness, medication, exams, visitType, facility, doctorSpecialty, symptoms, diagnosisCode, dosage, followUpDate, notes, doctor->Doctor, patient->Patient, createdAt, updatedAt)

AuditLog (id, doctorId[idx], patientAmka[idx], recordId[idx], action, at)
```

—

## Repository Layout
- Backend: `src/main/java/org/medical/...`
- Frontend: `src/main/resources/META-INF/resources/...`
- Config: `src/main/resources/application.properties`
- Keys: `src/main/resources/META-INF/publicKey.pem` (tracked) και `META-INF/privateKey.pem` (git‑ignored)
- Docs: `docs/ERRORS_DEMO.md`
  - Diagrams: `docs/DIAGRAMS.md` (PlantUML + Mermaid)

—

## Quick Demo
1) Εκκίνηση DB (PostgreSQL) και ρύθμιση `application.properties`
2) `./mvnw quarkus:dev`
3) Login με seeded γιατρό (AMKA `10101010101` / password `Asfaleia1!`) ή εγγραφή νέου μέσω `/register.html`
4) Καταχώρηση ασθενή και ιατρικού ιστορικού
5) Προβολή/ενημέρωση εγγραφών, έλεγχος read-only ανά ownership
6) Αλλαγή κωδικού από `/profile.html`
