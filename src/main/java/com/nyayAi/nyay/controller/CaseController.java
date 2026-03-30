package com.nyayAi.nyay.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.nyayAi.nyay.dto.CaseRequestDto;
import com.nyayAi.nyay.dto.CaseResponseDto;
import com.nyayAi.nyay.service.CaseService;


@RequestMapping("api/v1/case")
@RestController
public class CaseController {
	
	@Autowired
	private CaseService caseService;

	@PostMapping("/create")
	public ResponseEntity<CaseResponseDto> analyze(@RequestBody CaseRequestDto caseRequestDto){
		return ResponseEntity.ok(caseService.analyzeCase(caseRequestDto));
	}
	
}
