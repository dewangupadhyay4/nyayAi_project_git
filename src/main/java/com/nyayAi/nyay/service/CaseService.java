package com.nyayAi.nyay.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nyayAi.nyay.dto.AiResponseDto;
import com.nyayAi.nyay.dto.CaseRequestDto;
import com.nyayAi.nyay.dto.CaseResponseDto;
import com.nyayAi.nyay.entity.CaseEntity;
import com.nyayAi.nyay.repository.CaseRepository;
import com.nyayAi.nyay.service.ai.AiProvider;

@Service
public class CaseService {

	@Autowired
	private CaseRepository caseRepository;

	@Autowired
	private AiProvider aiProvider;

	public CaseResponseDto analyzeCase(CaseRequestDto caseRequestDto) {
//		String type=classifyCase(caseRequestDto.getDescription());

		String raw = aiProvider.analyze(caseRequestDto.getDescription());

		AiResponseDto recommendation = parseAiResponse(raw);

		CaseEntity caseEntity = new CaseEntity();
		caseEntity.setUserId(caseRequestDto.getUserId());
		caseEntity.setDescription(caseRequestDto.getDescription());
		caseEntity.setCaseType(recommendation.getCaseType());
		caseEntity.setRecommendation(recommendation.getSuggestion());
		caseEntity.setStatus("ANALYZED");
		caseRepository.save(caseEntity);

		return new CaseResponseDto(recommendation.getCaseType(), recommendation.getSuggestion());

	}

	public String classifyCase(String description) {

		if (description == null || description.trim().isEmpty()) {
			return "GENERAL";
		}
		description = description.toLowerCase();

		if (description.contains("salary") || description.contains("not paid")) {
			return "EMPLOYEMENT";
		}

		if (description.contains("landlord") || description.contains("rent")) {
			return "PROPERTY";
		}

		if (description.contains("fraud") || description.contains("scam")) {
			return "CRIMINAL";
		}

		return "GENERAL";
	}

	public String recommendAction(String caseType) {

		switch (caseType) {
		case "EMPLOYEMENT":
			return "Send Legal Notice";
		case "PROPERTY":
			return "Try Mediation";
		case "CRIMINAL":
			return "File FIR / Court Case";
		default:
			return "Consult Lawyer";
		}

	}

	private AiResponseDto parseAiResponse(String json) {
		ObjectMapper mapper = new ObjectMapper();

		try {
			JsonNode root = mapper.readTree(json);

			String content = root.get(0).path("generated_text").asText();

			int start = content.indexOf("{");
			int end = content.lastIndexOf("}");

			if (start != -1 && end != -1) {
				content = content.substring(start, end + 1);
			}

			return mapper.readValue(content, AiResponseDto.class);

		} catch (Exception e) {
			throw new RuntimeException("Parsing error: " + e.getMessage());
		}
	}

}
