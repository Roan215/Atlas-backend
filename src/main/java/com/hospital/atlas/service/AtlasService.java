package com.hospital.atlas.service;

import com.hospital.atlas.entities.*;
import com.hospital.atlas.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AtlasService {

	private final HospitalRepository hospitalRepo;
	private final PatientRepository patientRepo;
	private final TriageTagRepository tagRepo;
	private final InsurancePlanRepository planRepo;
	private final InsuranceRecordRepository recordRepo;

	// --- READ OPERATIONS ---

	public List<Hospital> getAllHospitals() {
		return hospitalRepo.findAll();
	}

	public Hospital getHospitalById(Long id) {
		return hospitalRepo.findById(id).orElseThrow(() -> new RuntimeException("Hospital not found"));
	}

	public List<TriageTag> getTriageFeed(Long hospitalId) {
		return tagRepo.findByHospitalId(hospitalId);
	}

	// --- WRITE OPERATIONS ---

	@Transactional
	public TriageTag admitPatientFromParamedic(Long hospitalId, Patient patientData, String severity, String condition,
			String vitals) {
		Hospital hosp = getHospitalById(hospitalId);

		if (hosp.getAvailableBeds() > 0) {
			hosp.setAvailableBeds(hosp.getAvailableBeds() - 1);
			hospitalRepo.save(hosp);
		}

		if (patientData.getFirstName() == null || patientData.getFirstName().isEmpty()) {
			patientData.setFirstName("Unknown");
			patientData.setLastName("Patient");
			patientData.setAge(0);
			patientData.setGender("UNKNOWN");
		}

		Patient savedPatient = patientRepo.save(patientData);

		TriageTag tag = new TriageTag();
		tag.setPatient(savedPatient);
		tag.setHospital(hosp);
		tag.setTagColor(severity); // Current Status
		tag.setInitialSeverity(severity); // NEW: Fixed Billing Status
		tag.setCondition(condition);
		tag.setVitalSigns(vitals);

		return tagRepo.save(tag);
	}

	// Update the method signature to accept policyNumber
	@Transactional
	public Patient updatePatientDetails(Long id, Patient updatedData, String policyNumber) {
		return patientRepo.findById(id).map(patient -> {
			if (updatedData.getFirstName() != null && !updatedData.getFirstName().isEmpty())
				patient.setFirstName(updatedData.getFirstName());
			if (updatedData.getLastName() != null && !updatedData.getLastName().isEmpty())
				patient.setLastName(updatedData.getLastName());
			if (updatedData.getAge() != 0)
				patient.setAge(updatedData.getAge());
			if (updatedData.getGender() != null && !updatedData.getGender().isEmpty())
				patient.setGender(updatedData.getGender());
			if (updatedData.getContactNumber() != null)
				patient.setContactNumber(updatedData.getContactNumber());

			// --- FIX: LINK INSURANCE RECORD ---
			if (policyNumber != null && !policyNumber.isEmpty()) {
				// Find the record by string (e.g. "POL-888")
				InsuranceRecord record = recordRepo.findByPolicyNumber(policyNumber)
						.orElseThrow(() -> new RuntimeException("Policy ID Invalid"));

				// Link it to the patient
				patient.setInsuranceRecord(record);
			}
			// ----------------------------------

			return patientRepo.save(patient);
		}).orElseThrow(() -> new RuntimeException("Patient not found"));
	}

	public TriageTag updateTriageStatus(Long id, String newColor) {
		return tagRepo.findById(id).map(tag -> {
			tag.setTagColor(newColor);
			return tagRepo.save(tag);
		}).orElseThrow(() -> new RuntimeException("Triage Tag not found with ID: " + id));
	}

	// --- INSURANCE & BILLING ---

	public InsuranceRecord verifyInsurance(String policyNumber) {
		return recordRepo.findByPolicyNumber(policyNumber).orElseThrow(() -> new RuntimeException("Policy Not Found"));
	}

	public Bill generateBillPreview(Long patientId) {
		// 1. Fetch Patient & Triage Info
		Patient patient = patientRepo.findById(patientId).orElseThrow(() -> new RuntimeException("Patient not found"));
		TriageTag tag = tagRepo.findByPatientId(patientId)
				.orElseThrow(() -> new RuntimeException("Triage info not found"));

		// 2. Determine Base Cost based on INITIAL Condition (The fix we made earlier)
		double baseCost = 500.00; // Standard Fee
		String severity = tag.getInitialSeverity() != null ? tag.getInitialSeverity() : tag.getTagColor();

		if ("RED".equals(severity))
			baseCost = 2500.00; // Critical
		else if ("YELLOW".equals(severity))
			baseCost = 1200.00; // Urgent

		// 3. Calculate Discount
		double discount = 0.0;

		// CRITICAL CHECK: Does the patient have a linked Insurance Record?
		if (patient.getInsuranceRecord() != null) {
			// Calculate: 2500 * 0.80 = 2000 discount
			discount = baseCost * patient.getInsuranceRecord().getPlan().getCoveragePercentage();
		}

		// 4. Build Bill
		Bill bill = new Bill();
		bill.setPatient(patient);
		bill.setTotalAmount(baseCost);
		bill.setInsuranceCoverage(discount);
		bill.setPatientPayable(baseCost - discount); // e.g. 2500 - 2000 = 500 Payable

		return bill;
	}

	@Transactional
	public void processDischarge(Long patientId) {
		TriageTag tag = tagRepo.findByPatientId(patientId)
				.orElseThrow(() -> new RuntimeException("Triage tag not found"));

		// FIX: TriageTag has a Hospital object, not an ID field.
		// We must access the object, then get the ID.
		Hospital hosp = tag.getHospital();

		// Increase Beds
		hosp.setAvailableBeds(hosp.getAvailableBeds() + 1);
		hospitalRepo.save(hosp);

		// Remove from Triage Feed
		tagRepo.delete(tag);
	}

	// --- SEED DATA (Consolidated) ---

	@Transactional
	public String seedDatabase() {
		if (hospitalRepo.count() == 0) {
			// 1. Create Hospitals
			Hospital h1 = new Hospital();
			h1.setName("Central City General");
			h1.setAddress("Downtown Metro");
			h1.setTotalBeds(100);
			h1.setAvailableBeds(50);
			h1.setContactNumber("555-0101");
			hospitalRepo.save(h1);

			Hospital h2 = new Hospital();
			h2.setName("St. Mary's Memorial");
			h2.setAddress("North District");
			h2.setTotalBeds(200);
			h2.setAvailableBeds(12);
			h2.setContactNumber("555-0102");
			hospitalRepo.save(h2);

			// 2. Create Insurance Plans
			InsurancePlan p1 = planRepo.save(new InsurancePlan(null, "BlueCross", "Gold", 0.80));
			InsurancePlan p2 = planRepo.save(new InsurancePlan(null, "Aetna", "Silver", 0.50));

			// 3. Create Insurance Records (Policies you can search for)
			recordRepo.save(new InsuranceRecord(null, "POL-888", p1, "John", "Doe", 45));
			recordRepo.save(new InsuranceRecord(null, "POL-999", p2, "Jane", "Smith", 28));

			return "Database Seeded with Hospitals & Insurance Data!";
		}
		return "Database already has data.";
	}

	// ... inside AtlasService class ...

	// NEW: Search Insurance by Name
	public List<InsuranceRecord> searchInsuranceByName(String name) {
		return recordRepo.searchByName(name);
	}
}