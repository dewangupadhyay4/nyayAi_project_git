package com.nyayAi.nyay.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.nyayAi.nyay.dto.UserDetailsImpl;
import com.nyayAi.nyay.entity.Case;
import com.nyayAi.nyay.entity.Document;
import com.nyayAi.nyay.entity.User;
import com.nyayAi.nyay.repository.DocumentRepository;

import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class DocumentService {

	@Autowired
	private DocumentRepository documentRepository;
	@Autowired
	private CaseService caseService;
	@Autowired
	private UserService userService;

	@Value("${nyayai.upload.dir}")
	private String uploadDir;

	public Document uploadDocument(Long caseId, MultipartFile file, Document.DocumentType documentType,
			String description, UserDetailsImpl currentUser) throws IOException {

		Case courtCase = caseService.findById(caseId);
		User uploadedBy = userService.findById(currentUser.getId());

		// Create upload directory
		Path uploadPath = Paths.get(uploadDir, "cases", caseId.toString());
		Files.createDirectories(uploadPath);

		// Generate unique filename
		String extension = getExtension(file.getOriginalFilename());
		String uniqueName = UUID.randomUUID() + extension;
		Path filePath = uploadPath.resolve(uniqueName);
		Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

		Document document = Document.builder().courtCase(courtCase).fileName(uniqueName)
				.originalName(file.getOriginalFilename()).filePath(filePath.toString()).fileSize(file.getSize())
				.contentType(file.getContentType()).documentType(documentType).uploadedBy(uploadedBy)
				.description(description).build();

		return documentRepository.save(document);
	}

	public List<Document> getCaseDocuments(Long caseId) {
		Case courtCase = caseService.findById(caseId);
		return documentRepository.findByCourtCase(courtCase);
	}

	public Document findById(Long id) {
		return documentRepository.findById(id).orElseThrow(() -> new RuntimeException("Document not found: " + id));
	}

	public void deleteDocument(Long id) {
		Document doc = findById(id);
		try {
			Files.deleteIfExists(Paths.get(doc.getFilePath()));
		} catch (IOException e) {
			// log but continue
		}
		documentRepository.delete(doc);
	}

	private String getExtension(String filename) {
		if (filename == null || !filename.contains("."))
			return "";
		return filename.substring(filename.lastIndexOf("."));
	}
}
