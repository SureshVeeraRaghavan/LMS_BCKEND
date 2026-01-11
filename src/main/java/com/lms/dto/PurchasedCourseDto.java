package com.lms.dto;

import org.springframework.stereotype.Component;

import com.lms.entity.UserPurchasedCourse;

import lombok.Data;

@Component
@Data
public class PurchasedCourseDto {
 
	
	private String purchaseid;
	private String courseid;
	private String userid;
    private String status;
	
}
