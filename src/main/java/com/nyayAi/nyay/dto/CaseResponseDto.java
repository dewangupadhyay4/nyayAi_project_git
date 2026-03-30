package com.nyayAi.nyay.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CaseResponseDto {
	
	private String caseType;
	private String recommendation;

}
