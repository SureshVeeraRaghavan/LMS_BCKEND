package com.lms.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.DeleteMapping;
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
import com.lms.entity.AddCourse;
import com.lms.entity.Courses;
import com.lms.service.AddCourseService;

import io.jsonwebtoken.io.IOException;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/addnewcourses")
@Slf4j
public class AddCourseController {
	
	@Autowired
	AddCourseService addcourservice;
	
	@PostMapping(value = "/uploa", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<?> saveCourses(@RequestParam("course") String courseJson,
			@RequestParam("file") MultipartFile[] files)
			throws IOException, JsonMappingException, JsonProcessingException {
		ObjectMapper mapper = new ObjectMapper();
		AddCourse courses = mapper.readValue(courseJson, AddCourse.class);
		System.err.println(courses +"hlo");
		return addcourservice.savecourse(courses, files);
	}
	
	@GetMapping("/getallcourses")
	public ResponseEntity<ResponseStructure<List<AddCourse>>> getllallcourses() {
		return addcourservice.findallthecourses();

	}

	
	@DeleteMapping("/courses/{courseId}/modules/{moduleId}")
	public ResponseEntity<ResponseStructure<String>>deleteModule( @PathVariable String courseId,@PathVariable String moduleId) {
		log.info("hi",courseId,moduleId);
		System.err.println(courseId);
		System.err.println(moduleId);
		 return addcourservice.deleteModule(courseId, moduleId);
	}



}
