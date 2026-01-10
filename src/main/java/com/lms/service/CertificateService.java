package com.lms.service;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDDocumentInformation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.lms.config.ResponseStructure;
import com.lms.dao.CertificateDao;
import com.lms.dto.AddCourseDto;
import com.lms.dto.CertificateDto;
import com.lms.dto.CourseDto;
import com.lms.entity.AddCourse;
import com.lms.entity.Certificate;
import com.lms.entity.Courses;
import com.lms.exceptions.CourseIdnotFoundException;
import com.lms.exceptions.FieldcannotbeEmpty;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class CertificateService {
	
	@Autowired
	CertificateDao certificatedao;
	
	public ResponseEntity<?> uploadAndGetMetadata(MultipartFile[] files) {

		String UPLOAD_DIR = "uploads/";
		List<Map<String, Object>> metadataList = new ArrayList<>();

		try {
			for (MultipartFile file : files) {

				String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
				Path filePath = Paths.get(UPLOAD_DIR + fileName);

				Files.createDirectories(filePath.getParent());
				Files.write(filePath, file.getBytes());

				String mime = file.getContentType();
				Map<String, Object> map = new HashMap<>();

				map.put("fileName", fileName);
				map.put("fileSizeKB", file.getSize() / 1024);
				map.put("mimeType", mime);

				File savedFile = filePath.toFile();

				 if (mime.equals("application/pdf")) {
					map.putAll(extractPdfMetadata(savedFile));
				} 
				metadataList.add(map);
			}

			return ResponseEntity.ok(metadataList);

		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.status(500).body("Error extracting metadata");
		}
	}
	private Map<String, Object> extractPdfMetadata(File file) throws Exception {

		Map<String, Object> map = new HashMap<>();

		PDDocument document = PDDocument.load(file);
		PDDocumentInformation info = document.getDocumentInformation();

		map.put("author", info.getAuthor());
		map.put("title", info.getTitle());
		map.put("pages", document.getNumberOfPages());

		if (info.getCreationDate() != null) {
			map.put("createdISO", info.getCreationDate().getTime().toInstant().toString());
		}

		document.close();
		return map;
	}
	
	public ResponseEntity<ResponseStructure<?>> savecourse(Certificate course, MultipartFile[] files) {

//        log.info("Entered savecourse()");
	File folder = new File("uploads");
	String[] fil = folder.list();

	if (files != null && files.length > 0) {
		log.info("Files present in uploads folder:");
		for (String f : fil) {
			System.out.println(f);
		}
	} else {
		log.info("No files found in uploads folder");
	}
	if (folder.exists() && folder.isDirectory()) {
		log.info("Folder exists");
	} else {
		log.info("Folder does NOT exist");
	}

	if (course == null) {
		throw new FieldcannotbeEmpty("Course field cannot be empty");
	}
	ResponseEntity<?> metaResponse = uploadAndGetMetadata(files);

	if (metaResponse.getStatusCode().is2xxSuccessful()) {
		List<Map<String, Object>> metadataList = (List<Map<String, Object>>) metaResponse.getBody();

		course.setMetadata(metadataList);
	}

	course = certificatedao.newcertificate(course);
	

	ResponseStructure<CourseDto> structure = new ResponseStructure<>();
	structure.setMessage("certificate  created successfully");
	structure.setStatus(HttpStatus.CREATED.value());
//	structure.setData(coursedto);

	return new ResponseEntity<>(structure, HttpStatus.CREATED);
}
	
	public ResponseEntity<ResponseStructure<List<Certificate>>> findallceriticate(String id) {
		List<Certificate> courses = certificatedao.findcertificatebyid(id);
		List<CertificateDto> coursedto = new ArrayList<>();
		if (courses != null && !courses.isEmpty()) {
			for (Certificate c : courses) {
				
				CertificateDto coudto=new CertificateDto();
				 coudto.setMetadata(c.getMetadata());
				 coudto.setUserid(c.getUserid());
				 
				  coursedto.add(coudto);
				
			}
			
			ResponseStructure<List<Certificate>> structure = new ResponseStructure<>();
			structure.setData(coursedto);
			structure.setMessage("certificate founded");
			structure.setStatus(HttpStatus.OK.value());
			return new ResponseEntity<ResponseStructure<List<Certificate>>>(structure, HttpStatus.OK);
		} else {
			throw new CourseIdnotFoundException("certificate not found");
		}

	}



}
