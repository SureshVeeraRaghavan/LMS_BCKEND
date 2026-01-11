package com.lms.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.lms.config.ResponseStructure;
import com.lms.entity.AddCourse;
import com.lms.entity.Batch;
import com.lms.service.BatchService;


import lombok.extern.slf4j.Slf4j;
@RestController
@RequestMapping("/batch")
@Slf4j
public class BatchController {
	
	@Autowired
	BatchService batchservice;
	
	@PostMapping("/add")
	public ResponseEntity<ResponseStructure<List<Batch>>> saveqbatch(@RequestBody Batch batch)
	{
		return batchservice.savebatch(batch);
	}
	@GetMapping("/getallbatch")
	public ResponseEntity<ResponseStructure<List<Batch>>> getllallcourses() {
		return batchservice.findallthebatch();

	}

}
