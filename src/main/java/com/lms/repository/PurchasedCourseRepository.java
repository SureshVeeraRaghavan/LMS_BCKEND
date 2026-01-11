package com.lms.repository;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.lms.entity.PasswordResetToken;
import com.lms.entity.UserPurchasedCourse;

public interface PurchasedCourseRepository extends MongoRepository<UserPurchasedCourse, String>{
	
	
	

}
