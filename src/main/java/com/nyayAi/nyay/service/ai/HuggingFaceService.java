package com.nyayAi.nyay.service.ai;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class HuggingFaceService implements AiProvider {

	@Value("${huggingface.api.token}")
	private String token;

	@Value("${huggingface.api.url}")
	private String url;

	private final RestTemplate restTemplate = new RestTemplate();

	@Override
	public String analyze(String description) {

		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);
		headers.setBearerAuth(token);
		headers.set("Accept", "application/json");
		
		System.out.println("Hugging face url is: "+url);

		String prompt = """

				You are an expert Indian legal assistant.

				    Classify into:
				    EMPLOYMENT, PROPERTY, CRIMINAL, CIVIL, FAMILY

				    Suggest:
				    MEDIATION, LEGAL_NOTICE, COURT_CASE

				    Return ONLY JSON:
				    {
				      "caseType": "",
				      "suggestion": "",
				      "confidence": 0.0
				    }

				    Issue:

				"""+description;
		
		Map<String, Object> body=new HashMap<>();
		body.put("inputs", prompt);
		
		Map<String, Object> options=new HashMap<>();
		options.put("wait_for_model", true);
		body.put("options", options);
		
		HttpEntity<Map<String, Object>> entity=new HttpEntity<Map<String,Object>>(body, headers);

		 try {
	            ResponseEntity<String> response = restTemplate.exchange(
	                    url,
	                    HttpMethod.POST,
	                    entity,
	                    String.class
	            );

	            return response.getBody();

	        } catch (Exception e) {
	            throw new RuntimeException("HuggingFace API error: " + e.getMessage());
	        }
	}

}
