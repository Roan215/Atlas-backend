package com.hospital.atlas.controller;

import com.hospital.atlas.entities.*;
import com.hospital.atlas.service.AtlasService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AtlasController {

	private final AtlasService atlasService;

	@GetMapping("/hospitals")
	public List<Hospital> getAllHospitals() {
		return atlasService.getAllHospitals();
	}

	@GetMapping("/hospitals/{id}")
	public Hospital getHospital(@PathVariable Long id) {
		return atlasService.getHospitalById(id);
	}

	@PostMapping("/paramedic/admit")
	public TriageTag admitPatient(@RequestParam Long hospitalId, @RequestBody Patient patientData,
			@RequestParam String severity, @RequestParam String condition, @RequestParam String vitals) {

		return atlasService.admitPatientFromParamedic(hospitalId, patientData, severity, condition, vitals);
	}

	@GetMapping("/triage/hospital/{hospitalId}")
	public List<TriageTag> getTriageFeed(@PathVariable Long hospitalId) {
		return atlasService.getTriageFeed(hospitalId);
	}

	@GetMapping("/seed")
	public String seedData() {
		return atlasService.seedDatabase();
	}

	// --- NEW ENDPOINT: Update Patient ---
	@PutMapping("/patients/{id}")
    public Patient updatePatient(
            @PathVariable Long id, 
            @RequestBody Patient updatedData,
            @RequestParam(required = false) String policyNumber // <--- ADD THIS
    ) {
        return atlasService.updatePatientDetails(id, updatedData, policyNumber);
    }

	// ... existing endpoints ...

	// NEW: Endpoint to change criticality
	@PatchMapping("/triage/{id}/status")
	public TriageTag updateTagStatus(@PathVariable Long id, @RequestParam String color) {
		return atlasService.updateTriageStatus(id, color);
	}

	// 1. Verify Insurance Policy (Used by PatientDetailsModal)
	@GetMapping("/insurance/{policyNumber}")
	public InsuranceRecord verifyPolicy(@PathVariable String policyNumber) {
		return atlasService.verifyInsurance(policyNumber);
	}

	// 2. Generate Bill Preview (Used by BillingDashboard when selecting a patient)
	@GetMapping("/billing/preview/{patientId}")
	public Bill getBillPreview(@PathVariable Long patientId) {
		return atlasService.generateBillPreview(patientId);
	}

	// 3. Process Discharge (Used by "Process Discharge" button)
	@PostMapping("/billing/discharge/{patientId}")
	public String dischargePatient(@PathVariable Long patientId) {
		atlasService.processDischarge(patientId);
		return "Discharged Successfully";
	}

	// ... inside AtlasController class ...

	// NEW: Search Endpoint
	@GetMapping("/insurance/search")
	public List<InsuranceRecord> searchInsurance(@RequestParam String name) {
		return atlasService.searchInsuranceByName(name);
	}
	
	@GetMapping("/resources")
    public List<MedicalResource> getResources() {
        return atlasService.getAllResources();
    }

    @PostMapping("/billing/{patientId}/add-item")
    public Bill addBillItem(@PathVariable Long patientId, @RequestParam Long resourceId, @RequestParam int quantity) {
        return atlasService.addItemToBill(patientId, resourceId, quantity);
    }
    
 // ... existing addItem ...

    // NEW ENDPOINT: Remove Item
    @DeleteMapping("/billing/items/{itemId}")
    public Bill removeBillItem(@PathVariable Long itemId) {
        return atlasService.removeItemFromBill(itemId);
    }
}
