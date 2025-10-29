const token = localStorage.getItem('jwt');
if (!token) window.location.href = '/login.html';

document.getElementById('logoutBtn').addEventListener('click', () => {
  localStorage.removeItem('jwt');
  window.location.href = '/';
});

const params = new URLSearchParams(location.search);
const amka = params.get('amka');
const id = params.get('id');
const backBtn = document.getElementById('backToPatient');
backBtn.href = `/patient.html?amka=${encodeURIComponent(amka)}`;

// patient fields
const pAmka = document.getElementById('pAmka');
const pName = document.getElementById('pName');
const pDob = document.getElementById('pDob');
const pPhone = document.getElementById('pPhone');
const pEmail = document.getElementById('pEmail');

// record fields
const form = document.getElementById('editForm');
const dateEl = document.getElementById('date');
const sicknessEl = document.getElementById('sickness');
const examsEl = document.getElementById('exams');
const visitTypeEl = document.getElementById('visitType');
const facilityEl = document.getElementById('facility');
const symptomsEl = document.getElementById('symptoms');
const diagnosisCodeEl = document.getElementById('diagnosisCode');
const followUpDateEl = document.getElementById('followUpDate');
const notesEl = document.getElementById('notes');
const saveBtn = document.getElementById('saveBtn');
const msg = document.getElementById('msg');
const deleteRecBtn = document.getElementById('deleteRecBtn');
const recDoctor = document.getElementById('recDoctor');
const recDoctorSpec = document.getElementById('recDoctorSpec');
const recDoctorAddr = document.getElementById('recDoctorAddr');
const recDoctorPhone = document.getElementById('recDoctorPhone');
const recDoctorEmail = document.getElementById('recDoctorEmail');
const recCreated = document.getElementById('recCreated');
const recUpdated = document.getElementById('recUpdated');
const doctorCard = document.getElementById('doctorCard');
const pDobField = document.getElementById('pDobField');
const pPhoneField = document.getElementById('pPhoneField');
const pEmailField = document.getElementById('pEmailField');
// medications dynamic list
const rxList = document.getElementById('rxList');
const addRxBtn = document.getElementById('addRxBtn');
let currentDoctorSpec = '';

function addRxRow(values = {}) {
  const row = document.createElement('div');
  row.className = 'row g-2 rx-item';
  const esc = (s) => (s||'').replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;').replace(/"/g,'&quot;');
  row.innerHTML = `
    <div class="col-md-5">
      <label class="form-label">Φάρμακο</label>
      <input class="form-control to-upper rx-drug" value="${esc(values.drug)}">
    </div>
    <div class="col-md-3">
      <label class="form-label">Δοσολογία</label>
      <input class="form-control to-upper rx-dose" value="${esc(values.dosage)}">
    </div>
    <div class="col-md-3">
      <label class="form-label">Διάρκεια</label>
      <input class="form-control to-upper rx-duration" value="${esc(values.duration)}">
    </div>
    <div class="col-md-1 col-auto d-flex align-items-end">
      <button type="button" class="btn btn-outline-danger btn-sm rx-remove">−</button>
    </div>`;
  rxList.appendChild(row);
  const removeBtn = row.querySelector('.rx-remove');
  if (removeBtn) removeBtn.addEventListener('click', () => row.remove());
}
if (addRxBtn) addRxBtn.addEventListener('click', () => addRxRow());

async function loadPatient() {
  const res = await fetch(`/patients/search?amka=${encodeURIComponent(amka)}`, {
    headers: { 'Authorization': 'Bearer ' + token }
  });
  if (!res.ok) return;
  const p = await res.json();
  pAmka.textContent = p.amka || '';
  pName.textContent = `${p.firstName||''} ${p.lastName||''}`.trim();
  if (pDob) pDob.textContent = p.dateOfBirth ? new Date(p.dateOfBirth).toLocaleDateString('el-GR') : '';
  if (pPhone) pPhone.textContent = p.phone || '';
  if (pEmail) pEmail.textContent = p.email || '';
}

async function loadRecord() {
  const res = await fetch(`/medicalrecords/${encodeURIComponent(id)}`, {
    headers: { 'Authorization': 'Bearer ' + token }
  });
  if (!res.ok) return;
  const r = await res.json();
  dateEl.value = r.date || '';
  sicknessEl.value = r.sickness || '';
  // medications: parse semicolon-separated lists and map by index
  const drugs = (r.medication || '').split(/;\s*/).filter(Boolean);
  examsEl.value = r.exams || '';
  visitTypeEl.value = r.visitType || '';
  // If value not in dropdown options (legacy free-text), append it
  if (visitTypeEl && r.visitType) {
    const has = Array.from(visitTypeEl.options).some(o => o.value === r.visitType);
    if (!has) {
      const opt = document.createElement('option');
      opt.value = r.visitType;
      opt.textContent = r.visitType;
      visitTypeEl.appendChild(opt);
      visitTypeEl.value = r.visitType;
    }
  }
  facilityEl.value = r.facility || '';
  symptomsEl.value = r.symptoms || '';
  diagnosisCodeEl.value = r.diagnosisCode || '';
  const pairs = (r.dosage || '').split(/;\s*/).map(s => {
    const [dosage = '', duration = ''] = s.split('|');
    return { dosage: (dosage||'').trim(), duration: (duration||'').trim() };
  });
  const count = Math.max(drugs.length, pairs.length);
  if (count === 0) addRxRow();
  for (let i=0;i<count;i++) {
    addRxRow({ drug: drugs[i]||'', dosage: (pairs[i]&&pairs[i].dosage)||'', duration: (pairs[i]&&pairs[i].duration)||'' });
  }
  followUpDateEl.value = r.followUpDate || '';
  notesEl.value = r.notes || '';

  // Date constraints: date <= today, followUpDate > today
  const today = new Date();
  const yyyy = today.getFullYear();
  const mm = String(today.getMonth() + 1).padStart(2, '0');
  const dd = String(today.getDate()).padStart(2, '0');
  const todayStr = `${yyyy}-${mm}-${dd}`;
  if (dateEl) dateEl.max = todayStr;
  if (followUpDateEl) {
    const tomorrow = new Date(today.getTime() + 24*60*60*1000);
    const tyyyy = tomorrow.getFullYear();
    const tmm = String(tomorrow.getMonth() + 1).padStart(2, '0');
    const tdd = String(tomorrow.getDate()).padStart(2, '0');
    followUpDateEl.min = `${tyyyy}-${tmm}-${tdd}`;
  }

  // Show doctor info
  const docName = r.doctor ? `${r.doctor.firstName||''} ${r.doctor.lastName||''}`.trim() : '';
  if (recDoctor) recDoctor.textContent = docName;
  const spec = r.doctorSpecialty || (r.doctor && r.doctor.specialty) || '';
  if (recDoctorSpec) recDoctorSpec.textContent = spec;
  // Address / contact
  if (r.doctor) {
    const street = (r.doctor.officeStreet||'').trim();
    const city = (r.doctor.officeCity||'').trim();
    const postal = (r.doctor.officePostalCode||'').trim();
    let addr='';
    if (street) addr += street;
    if (city) addr += (addr?', ':'') + city;
    if (postal) addr += (addr?', ':'') + postal;
    if (recDoctorAddr) recDoctorAddr.textContent = addr;
    if (recDoctorPhone) recDoctorPhone.textContent = r.doctor.phone || '';
    if (recDoctorEmail) recDoctorEmail.textContent = r.doctor.email || '';
  }
  currentDoctorSpec = spec || '';
  if (recCreated) recCreated.textContent = r.createdAt ? new Date(r.createdAt).toLocaleString('el-GR') : '';
  if (recUpdated) recUpdated.textContent = r.updatedAt ? new Date(r.updatedAt).toLocaleString('el-GR') : '';

  // Access control: only the doctor who created the record can edit/delete it
  // Decode token to get current user's AMKA
  let myAmka = null;
  try {
    const parts = token.split('.');
    if (parts.length >= 2) {
      const payloadB64 = parts[1].replace(/-/g, '+').replace(/_/g, '/');
      const bin = atob(payloadB64);
      const bytes = new Uint8Array(bin.length);
      for (let i = 0; i < bin.length; i++) bytes[i] = bin.charCodeAt(i);
      const payload = JSON.parse(new TextDecoder('utf-8').decode(bytes));
      myAmka = payload && payload.sub;
    }
  } catch {}
  // AMKA του γιατρού που δημιούργησε την εγγραφή (από τα δεδομένα του backend)
  const creatorAmka = r.doctor && r.doctor.amka ? r.doctor.amka : null;
  if (!myAmka || !creatorAmka || myAmka !== creatorAmka) {
    // Διαφορετικός γιατρός: κλείδωσε όλα τα πεδία και κρύψε πράξεις ενημέρωσης/διαγραφής
    [dateEl,sicknessEl,examsEl,visitTypeEl,facilityEl,symptomsEl,diagnosisCodeEl,followUpDateEl,notesEl]
      .forEach(el => el && el.setAttribute('disabled','disabled'));
    if (saveBtn) saveBtn.style.display = 'none';
    if (rxList) {
      rxList.querySelectorAll('input').forEach(i => i.setAttribute('disabled','disabled'));
      rxList.querySelectorAll('.rx-remove').forEach(btn => btn.style.display = 'none');
    }
    if (addRxBtn) addRxBtn.style.display = 'none';
    // Αντικατάστησε το dropdown της επίσκεψης με απλό πεδίο κειμένου
    if (visitTypeEl) {
      const text = (visitTypeEl.options && visitTypeEl.selectedIndex >= 0)
        ? visitTypeEl.options[visitTypeEl.selectedIndex].text
        : (visitTypeEl.value || '');
      const txt = document.createElement('input');
      txt.id = 'visitTypeDisplay';
      txt.className = 'form-control';
      txt.value = text;
      txt.setAttribute('disabled','disabled');
      visitTypeEl.parentNode.replaceChild(txt, visitTypeEl);
    }
    // Κρύψε ευαίσθητα στοιχεία ασθενούς
    if (pDobField) pDobField.style.display = 'none';
    if (pPhoneField) pPhoneField.style.display = 'none';
    if (pEmailField) pEmailField.style.display = 'none';
    if (deleteRecBtn) deleteRecBtn.style.display = 'none';
  } else {
    // Ο ίδιος γιατρός: επέτρεψε edit/delete
    if (deleteRecBtn) deleteRecBtn.style.display = 'inline-block';
  }

  // Εμφάνιση ενότητας «Στοιχεία Γιατρού» μόνο όταν ο τρέχων δεν είναι ο δημιουργός
  if (doctorCard) {
    const showDoctorCard = (myAmka && creatorAmka && myAmka !== creatorAmka);
    doctorCard.style.display = showDoctorCard ? '' : 'none';
  }
}

form.addEventListener('submit', async (e) => {
  e.preventDefault();
  msg.textContent = '';
  // Client-side date rules
  const today = new Date(); today.setHours(0,0,0,0);
  if (dateEl && dateEl.value) {
    const d = new Date(dateEl.value); d.setHours(0,0,0,0);
    if (d.getTime() > today.getTime()) {
      msg.textContent = 'Η ημερομηνία δεν μπορεί να είναι στο μέλλον';
      dateEl.reportValidity && dateEl.reportValidity();
      return;
    }
  }
  if (followUpDateEl && followUpDateEl.value) {
    const f = new Date(followUpDateEl.value); f.setHours(0,0,0,0);
    if (f.getTime() <= today.getTime()) {
      msg.textContent = 'Η επανεξέταση πρέπει να είναι σε μελλοντική ημερομηνία';
      followUpDateEl.reportValidity && followUpDateEl.reportValidity();
      return;
    }
  }
  // Build medications from dynamic list
  const rxItems = Array.from(rxList ? rxList.querySelectorAll('.rx-item') : [])
    .map(row => ({
      drug: row.querySelector('.rx-drug')?.value.trim() || '',
      dosage: row.querySelector('.rx-dose')?.value.trim() || '',
      duration: row.querySelector('.rx-duration')?.value.trim() || ''
    }))
    .filter(i => i.drug || i.dosage || i.duration);

  const payload = {
    date: dateEl.value,
    sickness: sicknessEl.value.trim(),
    medication: rxItems.map(i => i.drug).join('; '),
    exams: examsEl.value.trim(),
    visitType: visitTypeEl.value.trim(),
    facility: facilityEl.value.trim(),
    doctorSpecialty: (currentDoctorSpec || '').trim(),
    symptoms: symptomsEl.value.trim(),
    diagnosisCode: diagnosisCodeEl.value.trim(),
    dosage: rxItems.map(i => `${i.dosage}|${i.duration}`).join('; '),
    followUpDate: followUpDateEl.value,
    notes: notesEl.value.trim(),
    patientAmka: amka
  };
  if (!payload.date || !payload.sickness) {
    msg.textContent = 'Συμπληρώστε ημερομηνία και διάγνωση';
    return;
  }
  try {
    const res = await fetch(`/medicalrecords/${encodeURIComponent(id)}`, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json', 'Authorization': 'Bearer ' + token },
      body: JSON.stringify(payload)
    });
    const data = await res.json().catch(() => ({}));
    if (!res.ok) {
      const m = (Array.isArray(data.errors) && data.errors[0]?.message) || data.error || 'Αποτυχία ενημέρωσης';
      msg.textContent = m;
      return;
    }
    msg.style.color = 'green';
    msg.textContent = 'Αποθηκεύτηκε';
    setTimeout(() => { window.location.href = `/patient.html?amka=${encodeURIComponent(amka)}`; }, 800);
  } catch (err) {
    console.error(err);
    msg.textContent = 'Σφάλμα σύνδεσης με τον server';
  }
});

// Διαγραφή ιατρικής εγγραφής (μόνο για δημιουργό — κουμπί κρύβεται αν δεν είναι δημιουργός)
if (deleteRecBtn) {
  deleteRecBtn.addEventListener('click', async () => {
    const ok = confirm('Επιβεβαίωση διαγραφής της ιατρικής εγγραφής; Η ενέργεια δεν αναιρείται.');
    if (!ok) return;
    msg.textContent = '';
    try {
      const res = await fetch(`/medicalrecords/${encodeURIComponent(id)}`, {
        method: 'DELETE',
        headers: { 'Authorization': 'Bearer ' + token }
      });
      if (!res.ok) {
        msg.textContent = 'Αποτυχία διαγραφής';
        return;
      }
      window.location.href = `/patient.html?amka=${encodeURIComponent(amka)}`;
    } catch (err) {
      console.error(err);
      msg.textContent = 'Σφάλμα σύνδεσης με τον server';
    }
  });
}

loadPatient();
loadRecord();
