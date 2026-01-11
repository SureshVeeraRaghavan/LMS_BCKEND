package com.lms.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lms.config.ResponseStructure;
import com.lms.entity.Certificate;
import com.lms.service.CertificateService;

import io.jsonwebtoken.io.IOException;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/certificate")
@Slf4j
public class CertificateController {
	
	@Autowired
	CertificateService certiservice;


	@PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<?> saveCourses(@RequestParam("certificate") String courseJson,
			@RequestParam("file") MultipartFile[] files)
			throws IOException, JsonMappingException, JsonProcessingException {
		ObjectMapper mapper = new ObjectMapper();
		Certificate courses = mapper.readValue(courseJson, Certificate.class);
		return certiservice.savecourse(courses, files);
	}
	
	@GetMapping("/getcertificate/{id}")
	public ResponseEntity<ResponseStructure<List<Certificate>>> getcertificatebyid(@PathVariable String id) {
		return certiservice.findallceriticate(id);

	}

}
