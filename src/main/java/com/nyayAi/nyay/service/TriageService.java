package com.nyayAi.nyay.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.nyayAi.nyay.dto.TriageDto;
import com.nyayAi.nyay.entity.Case;
import com.nyayAi.nyay.entity.TriageRequest;
import com.nyayAi.nyay.entity.User;
import com.nyayAi.nyay.repository.TriageRequestRepository;

import java.util.*;

@Service
public class TriageService {

	@Autowired
	private TriageRequestRepository triageRepository;
	@Autowired
	private UserService userService;

	private static final Map<Case.CaseType, List<String>> KEYWORD_MAP = new LinkedHashMap<>();
	static {
		KEYWORD_MAP.put(Case.CaseType.CHEQUE_BOUNCE,
				List.of("cheque bounce", "dishonoured cheque", "bounced check", "cheque return"));
		KEYWORD_MAP.put(Case.CaseType.LANDLORD_TENANT,
				List.of("landlord", "tenant", "rent", "eviction", "lease", "deposit refund"));
		KEYWORD_MAP.put(Case.CaseType.SALARY_DISPUTE,
				List.of("salary", "wages", "unpaid salary", "dues", "employer", "payment not received"));
		KEYWORD_MAP.put(Case.CaseType.FAMILY_MATTER,
				List.of("divorce", "custody", "maintenance", "alimony", "matrimonial", "child support"));
		KEYWORD_MAP.put(Case.CaseType.PROPERTY_DISPUTE,
				List.of("property", "land", "boundary", "ownership", "encroachment", "registry"));
		KEYWORD_MAP.put(Case.CaseType.CONSUMER_COMPLAINT,
				List.of("consumer", "product defect", "service deficiency", "refund", "online shopping", "ecommerce"));
		KEYWORD_MAP.put(Case.CaseType.MOTOR_ACCIDENT,
				List.of("accident", "motor", "vehicle", "car crash", "mact", "compensation injury"));
		KEYWORD_MAP.put(Case.CaseType.LABOUR_DISPUTE,
				List.of("termination", "retrenchment", "labour", "worker", "industrial dispute", "workmen"));
		KEYWORD_MAP.put(Case.CaseType.CONTRACT_DISPUTE,
				List.of("contract", "agreement breach", "business deal", "service agreement", "partnership"));
		KEYWORD_MAP.put(Case.CaseType.CRIMINAL,
				List.of("fir", "assault", "theft", "fraud", "cheating", "criminal", "police", "ipc"));
		KEYWORD_MAP.put(Case.CaseType.CIVIL_DEBT,
				List.of("loan", "money recovery", "debt", "promissory", "borrow", "repayment"));
		KEYWORD_MAP.put(Case.CaseType.DIVORCE,
				List.of("divorce", "separation", "marriage breakdown", "mutual consent divorce"));
		KEYWORD_MAP.put(Case.CaseType.MAINTENANCE,
				List.of("maintenance", "section 125", "alimony", "child support payment"));
	}

	private static final Map<Case.CaseType, TriageRequest.TriageRecommendation> RECOMMENDATION_MAP = new HashMap<>();
	static {
		RECOMMENDATION_MAP.put(Case.CaseType.CHEQUE_BOUNCE, TriageRequest.TriageRecommendation.LEGAL_NOTICE);
		RECOMMENDATION_MAP.put(Case.CaseType.LANDLORD_TENANT, TriageRequest.TriageRecommendation.MEDIATION);
		RECOMMENDATION_MAP.put(Case.CaseType.SALARY_DISPUTE, TriageRequest.TriageRecommendation.LEGAL_NOTICE);
		RECOMMENDATION_MAP.put(Case.CaseType.FAMILY_MATTER, TriageRequest.TriageRecommendation.MEDIATION);
		RECOMMENDATION_MAP.put(Case.CaseType.PROPERTY_DISPUTE, TriageRequest.TriageRecommendation.ODR);
		RECOMMENDATION_MAP.put(Case.CaseType.CONSUMER_COMPLAINT, TriageRequest.TriageRecommendation.ODR);
		RECOMMENDATION_MAP.put(Case.CaseType.MOTOR_ACCIDENT, TriageRequest.TriageRecommendation.COURT_FILING);
		RECOMMENDATION_MAP.put(Case.CaseType.LABOUR_DISPUTE, TriageRequest.TriageRecommendation.MEDIATION);
		RECOMMENDATION_MAP.put(Case.CaseType.CONTRACT_DISPUTE, TriageRequest.TriageRecommendation.ODR);
		RECOMMENDATION_MAP.put(Case.CaseType.CRIMINAL, TriageRequest.TriageRecommendation.EMERGENCY_COURT);
		RECOMMENDATION_MAP.put(Case.CaseType.CIVIL_DEBT, TriageRequest.TriageRecommendation.LEGAL_NOTICE);
		RECOMMENDATION_MAP.put(Case.CaseType.DIVORCE, TriageRequest.TriageRecommendation.MEDIATION);
		RECOMMENDATION_MAP.put(Case.CaseType.MAINTENANCE, TriageRequest.TriageRecommendation.COURT_FILING);
	}

	private static final Map<Case.CaseType, Integer> RESOLUTION_DAYS_MAP = new HashMap<>();
	static {
		RESOLUTION_DAYS_MAP.put(Case.CaseType.CHEQUE_BOUNCE, 90);
		RESOLUTION_DAYS_MAP.put(Case.CaseType.LANDLORD_TENANT, 60);
		RESOLUTION_DAYS_MAP.put(Case.CaseType.SALARY_DISPUTE, 45);
		RESOLUTION_DAYS_MAP.put(Case.CaseType.FAMILY_MATTER, 180);
		RESOLUTION_DAYS_MAP.put(Case.CaseType.PROPERTY_DISPUTE, 365);
		RESOLUTION_DAYS_MAP.put(Case.CaseType.CONSUMER_COMPLAINT, 30);
		RESOLUTION_DAYS_MAP.put(Case.CaseType.MOTOR_ACCIDENT, 270);
		RESOLUTION_DAYS_MAP.put(Case.CaseType.CRIMINAL, 540);
		RESOLUTION_DAYS_MAP.put(Case.CaseType.CIVIL_DEBT, 120);
		RESOLUTION_DAYS_MAP.put(Case.CaseType.DIVORCE, 180);
	}

	private static final Map<Case.CaseType, String> DOCUMENTS_MAP = new HashMap<>();
	static {
		DOCUMENTS_MAP.put(Case.CaseType.CHEQUE_BOUNCE, "Cheque copy, Bank return memo, Legal notice copy, ID proof");
		DOCUMENTS_MAP.put(Case.CaseType.LANDLORD_TENANT,
				"Rental agreement, Rent receipts, Communication records, ID proof");
		DOCUMENTS_MAP.put(Case.CaseType.SALARY_DISPUTE,
				"Appointment letter, Salary slips, Bank statements, Communication with employer");
		DOCUMENTS_MAP.put(Case.CaseType.FAMILY_MATTER,
				"Marriage certificate, ID proofs, Income proofs, Children's birth certificates");
		DOCUMENTS_MAP.put(Case.CaseType.PROPERTY_DISPUTE,
				"Property documents, Sale deed, Survey map, Tax receipts, Chain of title");
		DOCUMENTS_MAP.put(Case.CaseType.CONSUMER_COMPLAINT,
				"Purchase receipt, Warranty card, Complaint correspondence, Photos of defect");
		DOCUMENTS_MAP.put(Case.CaseType.CRIMINAL, "FIR copy, Medical reports (if assault), Witness details, ID proof");
		DOCUMENTS_MAP.put(Case.CaseType.CIVIL_DEBT, "Loan agreement, Bank statements, Demand notices, Correspondence");
	}

	public TriageDto.TriageResult analyzeTriage(TriageDto.TriageRequestInput input, Long userId) {
		String issueText = input.getIssueDescription().toLowerCase();

		Case.CaseType classifiedType = classifyCaseType(issueText);

		boolean isUrgent = isUrgentCase(issueText);
		if (isUrgent) {
			TriageRequest.TriageRecommendation recommendation = TriageRequest.TriageRecommendation.EMERGENCY_COURT;
			return buildAndSaveResult(input, userId, classifiedType, recommendation, 0.95, true);
		}

		TriageRequest.TriageRecommendation recommendation = RECOMMENDATION_MAP.getOrDefault(classifiedType,
				TriageRequest.TriageRecommendation.COURT_FILING);

		double confidence = calculateConfidence(issueText, classifiedType);

		return buildAndSaveResult(input, userId, classifiedType, recommendation, confidence, false);
	}

	private TriageDto.TriageResult buildAndSaveResult(TriageDto.TriageRequestInput input, Long userId,
			Case.CaseType classifiedType, TriageRequest.TriageRecommendation recommendation, double confidence,
			boolean urgent) {
		User user = userId != null ? userService.findById(userId) : null;
		int estimatedDays = RESOLUTION_DAYS_MAP.getOrDefault(classifiedType, 180);
		String documents = DOCUMENTS_MAP.getOrDefault(classifiedType,
				"ID proof, Relevant agreements, Communication records");
		String nextSteps = buildNextSteps(recommendation);
		String reason = buildReason(classifiedType, recommendation);

		TriageRequest triageRequest = TriageRequest.builder().user(user).issueDescription(input.getIssueDescription())
				.issueCategory(input.getIssueCategory()).classifiedCaseType(classifiedType)
				.recommendation(recommendation).recommendationReason(reason).confidenceScore(confidence)
				.estimatedResolutionDays(estimatedDays).documentsNeeded(documents).nextSteps(nextSteps).build();

		TriageRequest saved = triageRepository.save(triageRequest);

		TriageDto.TriageResult result = new TriageDto.TriageResult();
		result.setTriageId(saved.getId());
		result.setClassifiedCaseType(classifiedType);
		result.setRecommendation(recommendation);
		result.setRecommendationReason(reason);
		result.setConfidenceScore(confidence);
		result.setEstimatedResolutionDays(estimatedDays);
		result.setDocumentsNeeded(documents);
		result.setNextSteps(nextSteps);
		result.setCreatedAt(saved.getCreatedAt());
		return result;
	}

	private Case.CaseType classifyCaseType(String text) {
		for (Map.Entry<Case.CaseType, List<String>> entry : KEYWORD_MAP.entrySet()) {
			for (String keyword : entry.getValue()) {
				if (text.contains(keyword)) {
					return entry.getKey();
				}
			}
		}
		return Case.CaseType.OTHER;
	}

	private boolean isUrgentCase(String text) {
		List<String> urgentKeywords = List.of("arrest", "bail", "kidnap", "murder", "rape", "domestic violence",
				"threat to life", "emergency", "immediate danger");
		for (String keyword : urgentKeywords) {
			if (text.contains(keyword))
				return true;
		}
		return false;
	}

	private double calculateConfidence(String text, Case.CaseType type) {
		List<String> keywords = KEYWORD_MAP.getOrDefault(type, List.of());
		long matchCount = keywords.stream().filter(text::contains).count();
		if (matchCount >= 3)
			return 0.92;
		if (matchCount == 2)
			return 0.80;
		if (matchCount == 1)
			return 0.65;
		return 0.40;
	}

	private String buildNextSteps(TriageRequest.TriageRecommendation recommendation) {
		return switch (recommendation) {
		case SELF_RESOLUTION ->
			"1. Send a written communication to the other party.\n2. Keep records of all correspondence.\n3. Try to resolve amicably within 15 days.";
		case MEDIATION ->
			"1. Register on NyayAI portal.\n2. Choose a neutral mediator.\n3. Schedule mediation session online.\n4. Prepare your documents.";
		case LEGAL_NOTICE ->
			"1. Engage a lawyer to draft legal notice.\n2. Send via registered post.\n3. Allow 15-30 days for response.\n4. If no response, escalate to court.";
		case ODR ->
			"1. File the dispute on the ODR platform.\n2. Upload evidence documents.\n3. Participate in online hearings.\n4. Settlement within 30-60 days expected.";
		case COURT_FILING ->
			"1. Consult a lawyer.\n2. Prepare the petition with all documents.\n3. File in appropriate court.\n4. Pay court fees and obtain CNR number.";
		case EMERGENCY_COURT ->
			"1. Contact legal aid helpline: 15100 immediately.\n2. File for urgent relief / anticipatory bail if needed.\n3. Approach nearest magistrate court.\n4. Inform family/trusted person.";
		};
	}

	private String buildReason(Case.CaseType type, TriageRequest.TriageRecommendation rec) {
		return "Your issue has been classified as a " + type.name().replace("_", " ")
				+ " dispute. Based on the nature of the dispute, " + rec.name().replace("_", " ")
				+ " is the most appropriate and efficient resolution path.";
	}
}
