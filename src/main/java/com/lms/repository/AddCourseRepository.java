package com.lms.repository;


import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import org.springframework.stereotype.Repository;

import com.lms.entity.AddCourse;
import com.lms.entity.UserPurchasedCourse;



@Repository
public interface AddCourseRepository extends MongoRepository<AddCourse, String> {

	@Query(value = "{ 'course_id' : ?0 }", exists = true)
	boolean existsBycourseid(String courseid);
	
	@Query(value = "{ 'course_id' : ?0 }")
	List<AddCourse> findByCourseId(String courseid);
	
	
	
	


}
