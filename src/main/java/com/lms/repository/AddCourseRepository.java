package com.lms.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.lms.entity.AddCourse;



@Repository
public interface AddCourseRepository extends MongoRepository<AddCourse, String> {

}
