package com.lms.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.lms.config.ResponseStructure;
import com.lms.entity.AddCourse;
import com.lms.entity.Batch;
import com.lms.entity.UserPurchasedCourse;
import com.lms.service.PurchasedCourseService;

@RestController
@RequestMapping("/purchase")
public class PurchasedCourseController {
	
	
	@Autowired
	PurchasedCourseService purchaseservice;
	
	@PostMapping("/add")
	public ResponseEntity<ResponseStructure<List<UserPurchasedCourse>>> saveqbatch(@RequestBody UserPurchasedCourse purchasecourse)
	{
		return purchaseservice.savepurchasedcourse(purchasecourse);
	}
	
	 @GetMapping("/{userId}/getpurchasedcourses")
	    public ResponseEntity<List<AddCourse>> getUserCourses(@PathVariable String userId) {
	        List<AddCourse> courses = purchaseservice.getCoursesByUserId(userId);
	        return ResponseEntity.ok(courses);
	    }

}
