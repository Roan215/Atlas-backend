package com.hospital.atlas.service;

import com.hospital.atlas.entities.*;
import com.hospital.atlas.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AtlasService {
	private final MedicalResourceRepository resourceRepo;
	private final BillItemRepository billItemRepo;
	private final BillRepository billRepo;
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
        // 1. CHECK DATABASE FIRST
        // If a bill exists, return it (this fixes the "missing items" bug)
        Optional<Bill> existingBill = billRepo.findByPatientId(patientId);
        if (existingBill.isPresent()) {
            return recalculateBill(existingBill.get());
        }

        // 2. IF NO BILL EXISTS, CREATE PREVIEW
        Patient patient = patientRepo.findById(patientId).orElseThrow(() -> new RuntimeException("Patient not found"));
        
        double baseCost = 100.00; // Fixed ER Fee
        double ambulanceFee = 100.00; // Fixed Ambulance Fee

        double discount = 0.0;
        double grossTotal = baseCost + ambulanceFee;

        if (patient.getInsuranceRecord() != null) {
            discount = grossTotal * patient.getInsuranceRecord().getPlan().getCoveragePercentage();
        }

        Bill bill = new Bill();
        bill.setPatient(patient);
        bill.setAmbulanceFee(ambulanceFee);
        bill.setTotalAmount(grossTotal);
        bill.setInsuranceCoverage(discount);
        bill.setPatientPayable(grossTotal - discount);
        bill.setStatus("PREVIEW"); // Mark as preview so frontend knows it's not saved yet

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
		seedResources();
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

	public void seedResources() {
		if (resourceRepo.count() == 0) {
			resourceRepo.save(new MedicalResource(null, "IV Kit", 50.00, "Pharmacy"));
			resourceRepo.save(new MedicalResource(null, "X-Ray", 200.00, "Radiology"));
			resourceRepo.save(new MedicalResource(null, "MRI Scan", 1200.00, "Radiology"));
			resourceRepo.save(new MedicalResource(null, "Bandages (Pack)", 20.00, "Supplies"));
			resourceRepo.save(new MedicalResource(null, "Painkillers (Dose)", 15.00, "Pharmacy"));
		}
	}

	// 2. GET ALL RESOURCES (For the Dropdown)
	public List<MedicalResource> getAllResources() {
		return resourceRepo.findAll();
	}

	// 3. ADD OR UPDATE ITEM (Aggregation Logic)
    @Transactional
    public Bill addItemToBill(Long patientId, Long resourceId, int quantity) {
        Bill bill = billRepo.findByPatientId(patientId).orElseGet(() -> {
            Bill newBill = new Bill();
            newBill.setPatient(patientRepo.findById(patientId).orElseThrow());
            newBill.setStatus("PENDING");
            newBill.setGeneratedAt(LocalDateTime.now());
            return billRepo.save(newBill);
        });

        MedicalResource res = resourceRepo.findById(resourceId).orElseThrow();

        // CHECK: Does this item already exist in the bill?
        BillItem existingItem = bill.getItems().stream()
                .filter(item -> item.getResource().getId().equals(resourceId))
                .findFirst()
                .orElse(null);

        if (existingItem != null) {
            // UPDATE existing item quantity
            existingItem.setQuantity(existingItem.getQuantity() + quantity);
            existingItem.setTotalPrice(existingItem.getQuantity() * res.getUnitPrice());
            billItemRepo.save(existingItem);
        } else {
            // CREATE new item
            BillItem newItem = new BillItem(bill, res, quantity);
            billItemRepo.save(newItem);
            // We must manually add to the list if we want recalculate to see it immediately
            // (or just rely on the repo fetch in recalculate)
        }

        return recalculateBill(bill);
    }

 // 4. SMART REMOVE: Decrease Quantity or Delete
    @Transactional
    public Bill removeItemFromBill(Long itemId) {
        BillItem item = billItemRepo.findById(itemId)
            .orElseThrow(() -> new RuntimeException("Item not found"));
        Bill bill = item.getBill();

        // CHECK: Is there more than one?
        if (item.getQuantity() > 1) {
            // OPTION A: Just decrease the count
            item.setQuantity(item.getQuantity() - 1);
            // Recalculate the total price for this specific line item
            item.setTotalPrice(item.getQuantity() * item.getResource().getUnitPrice());
            billItemRepo.save(item);
        } else {
            // OPTION B: It's the last one, so delete the row
            billItemRepo.delete(item);
            // We must explicitly remove it from the parent object to update the calculation immediately
            bill.getItems().remove(item);
        }

        return recalculateBill(bill);
    }

	// 4. RECALCULATE LOGIC
private Bill recalculateBill(Bill bill) {
        // A. Base Triage Fee -> CHANGED TO FLAT $100
        double baseFee = 100.00; 

        // B. Sum of Items
        List<BillItem> items = billItemRepo.findByBillId(bill.getId());
        // Force the bill to use the updated list if the repo list is empty (e.g. during delete)
        if (items.isEmpty() && !bill.getItems().isEmpty()) {
             // Fallback to in-memory items if transaction hasn't committed yet
             items = bill.getItems();
        }
        
        double resourcesTotal = items.stream().mapToDouble(BillItem::getTotalPrice).sum();

        // C. Gross Total (Base $100 + Ambulance $100 + Resources)
        double grossTotal = baseFee + bill.getAmbulanceFee() + resourcesTotal;

        // D. Insurance
        double discount = 0.0;
        if (bill.getPatient().getInsuranceRecord() != null) {
            discount = grossTotal * bill.getPatient().getInsuranceRecord().getPlan().getCoveragePercentage();
        }

        bill.setTotalAmount(grossTotal);
        bill.setInsuranceCoverage(discount);
        bill.setPatientPayable(grossTotal - discount);

        return billRepo.save(bill);
    }
}