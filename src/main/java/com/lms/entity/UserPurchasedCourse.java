package com.lms.entity;

import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Data;

@Document(collection = "User_Purchasedcourse")
@Data
public class UserPurchasedCourse {
	
	private String purchaseid;
	private String courseid;
	private String userid;
    private String status;
}
