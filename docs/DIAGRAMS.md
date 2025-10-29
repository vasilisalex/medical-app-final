# Diagrams

This document provides both PlantUML and Mermaid definitions for the system Use Cases and ERD. You can render PlantUML locally or via an IDE plugin; Mermaid renders on GitHub and in many Markdown viewers.

## Use Case — PlantUML

File: `docs/diagrams/usecase.puml`

```plantuml
@startuml
left to right direction
actor Doctor as D

rectangle "Medical App" {
  usecase "Register" as UC1
  usecase "Login" as UC2
  usecase "View Profile" as UC3
  usecase "Update Profile" as UC4
  usecase "Change Password" as UC5

  usecase "Create Patient" as UCP1
  usecase "Update Patient" as UCP2
  usecase "Delete Patient" as UCP3
  usecase "Search Patient by AMKA" as UCP4
  usecase "Get Patient Profile by AMKA" as UCP8
  usecase "My Patients" as UCP5
  usecase "Search Any" as UCP6
  usecase "Search Advanced" as UCP7

  usecase "Create Record" as UCM1
  usecase "View Records by Patient" as UCM2
  usecase "View Record by ID" as UCM3
  usecase "Update Record" as UCM4
  usecase "Delete Record" as UCM5

  usecase "View Audit Logs" as UAL1
  usecase "Export Audit CSV" as UAL2
}

D --> UC1
D --> UC2
D --> UC3
D --> UC4
D --> UC5

D --> UCP1
D --> UCP2
D --> UCP3
D --> UCP4
D --> UCP8
D --> UCP5
D --> UCP6
D --> UCP7

D --> UCM1
D --> UCM2
D --> UCM3
D --> UCM4
D --> UCM5

D --> UAL1
D --> UAL2

note right of UCM5
Only the creating doctor can delete
end note

note bottom of UC1
Public
end note
note bottom of UC2
Public
end note
@enduml
```

## Use Case — Mermaid

```mermaid
flowchart LR
  D(Doctor)

  subgraph Medical_App
    UC1[Register]
    UC2[Login]
    UC3[View Profile]
    UC4[Update Profile]
    UC5[Change Password]

    UCP1[Create Patient]
    UCP2[Update Patient]
    UCP3[Delete Patient]
    UCP4[Search Patient by AMKA]
    UCP8[Get Patient Profile by AMKA]
    UCP5[My Patients]
    UCP6[Search Any]
    UCP7[Search Advanced]

    UCM1[Create Record]
    UCM2[View Records by Patient]
    UCM3[View Record by ID]
    UCM4[Update Record]
    UCM5[Delete Record]

    UAL1[View Audit Logs]
    UAL2[Export Audit CSV]
  end

  D --> UC1 --> UC2
  D --> UC3 --> UC4 --> UC5
  D --> UCP1 --> UCP2 --> UCP3
  D --> UCP4 --> UCP8
  D --> UCP5 --> UCP6 --> UCP7
  D --> UCM1 --> UCM2 --> UCM3 --> UCM4 --> UCM5
  AV(Audit Viewer)
  AV --> UAL1
  AV --> UAL2
```

Rules
- Only the creating doctor can Update/Delete a medical record.
- When viewing a record not created by you, the UI shows the creator doctor's details (name, specialty, office address, phone, email).
- Audit Logs (view/export) are available only to an Audit Viewer (not doctors).

## ERD — PlantUML

File: `docs/diagrams/erd.puml`

```plantuml
@startuml
hide methods
hide stereotypes
skinparam class {
  BackgroundColor<<T>> #FFF5F5
  BorderColor #D9534F
}

class Doctor <<T>> {
  +id: bigint [PK]
  amka: varchar [UQ]
  firstName: varchar
  lastName: varchar
  email: varchar [UQ]
  passwordHash: varchar
  specialty: varchar
  licenseNumber: varchar
  medicalAssociation: varchar
  phone: varchar
  officeStreet: varchar
  officeCity: varchar
  officePostalCode: varchar
}

class Patient <<T>> {
  +id: bigint [PK]
  amka: varchar [UQ]
  firstName: varchar
  lastName: varchar
  dateOfBirth: date
  phone: varchar
  email: varchar
  afm: varchar
  idNumber: varchar
  insuranceType: varchar
  addressStreet: varchar
  addressCity: varchar
  addressPostalCode: varchar
  createdAt: timestamp
  updatedAt: timestamp
  createdBy_id: bigint [FK -> Doctor.id]
}

class MedicalRecord <<T>> {
  +id: bigint [PK]
  date: date
  sickness: varchar
  medication: varchar
  exams: varchar
  visitType: varchar
  facility: varchar
  doctorSpecialty: varchar
  symptoms: varchar(2000)
  diagnosisCode: varchar
  dosage: varchar
  followUpDate: date
  notes: varchar(4000)
  createdAt: timestamp
  updatedAt: timestamp
  doctor_id: bigint [FK -> Doctor.id]
  patient_id: bigint [FK -> Patient.id]
}

class AuditLog <<T>> {
  +id: bigint [PK]
  doctorId: bigint [idx]
  patientAmka: varchar [idx]
  recordId: bigint [idx]
  action: varchar
  at: timestamp
}

Doctor "1" -- "0..*" Patient : createdBy
Doctor "1" -- "0..*" MedicalRecord : doctor
Patient "1" -- "0..*" MedicalRecord : patient
@enduml
```

## ERD — Mermaid

```mermaid
erDiagram
  DOCTOR ||--o{ PATIENT : "createdBy"
  DOCTOR ||--o{ MEDICAL_RECORD : "doctor"
  PATIENT ||--o{ MEDICAL_RECORD : "patient"

  DOCTOR {
    bigint id PK
    string amka UQ
    string firstName
    string lastName
    string email UQ
    string passwordHash
    string specialty
    string licenseNumber
    string medicalAssociation
    string phone
    string officeStreet
    string officeCity
    string officePostalCode
  }

  PATIENT {
    bigint id PK
    string amka UQ
    string firstName
    string lastName
    date   dateOfBirth
    string phone
    string email
    string afm
    string idNumber
    string insuranceType
    string addressStreet
    string addressCity
    string addressPostalCode
    timestamp createdAt
    timestamp updatedAt
    bigint createdBy_id FK
  }

  MEDICAL_RECORD {
    bigint id PK
    date   date
    string sickness
    string medication
    string exams
    string visitType
    string facility
    string doctorSpecialty
    string symptoms
    string diagnosisCode
    string dosage
    date   followUpDate
    string notes
    timestamp createdAt
    timestamp updatedAt
    bigint doctor_id FK
    bigint patient_id FK
  }

  AUDIT_LOG {
    bigint id PK
    bigint doctorId
    string patientAmka
    bigint recordId
    string action
    timestamp at
  }

  %% Logical (no FK) relationships used for reporting/auditing
  DOCTOR ||--o{ AUDIT_LOG : "by doctorId (logical)"
  PATIENT ||--o{ AUDIT_LOG : "by patientAmka (logical)"
  MEDICAL_RECORD ||--o{ AUDIT_LOG : "by recordId (logical)"
```

## Package Structure — PlantUML

File: `docs/diagrams/structure.puml`

```plantuml
@startuml
skinparam packageStyle rectangle
hide methods
hide stereotypes

package "org.medical" {
  package resource {
    [DoctorResource]
    [PatientResource]
    [MedicalRecordResource]
    [AuditLogResource]
    [DevTokenResource]
  }

  package service {
    [DoctorService]
    [PatientService]
    [MedicalRecordService]
    [AuditService]
  }

  package model {
    [Doctor]
    [Patient]
    [MedicalRecord]
    [AuditLog]
  }

  package dto {
    [RegisterDoctorDTO]
    [LoginDoctorDTO]
    [UpdateDoctorDTO]
    [ChangePasswordDTO]
    [RegisterPatientDTO]
    [CreateMedicalRecordDTO]
    [DoctorProfileDTO]
    [PatientDTO]
    [MedicalRecordDTO]
    [DoctorMiniDTO]
  }

  package error {
    [ApiException]
    [ApiExceptionMapper]
    [ValidationExceptionMapper]
    [BadRequestExceptionMapper]
    [NotFoundExceptionMapper]
    [SecurityExceptionMappers]
    [AuthzExceptionMappers]
  }

  package bootstrap {
    [DevTestDataSeeder]
  }
}

resource --> service : calls
service  --> model   : persist/query
resource ..> dto     : request/response
service  ..> dto     : mapping
resource ..> error   : throw ApiException
service  ..> error   : throw ApiException
bootstrap ..> model  : seed entities

note right of AuditService
Cross-cutting auditing (CREATE/READ/UPDATE/DELETE)
used by domain services
end note

@enduml
```

---

## Rendering PlantUML locally

Option A — Docker (recommended):

```
docker run --rm -v "$(pwd)":/ws plantuml/plantuml -tpng docs/diagrams/*.puml
```

Option B — Java JAR:

```
java -jar plantuml.jar -tpng docs/diagrams/*.puml
```

The images will be generated alongside the `.puml` files by default.
