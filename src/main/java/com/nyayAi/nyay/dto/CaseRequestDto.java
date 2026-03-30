package com.nyayAi.nyay.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CaseRequestDto {

	private Long userId;
	
	@NotBlank(message = "Description cannot be Blank")
	private String description;
	
}
