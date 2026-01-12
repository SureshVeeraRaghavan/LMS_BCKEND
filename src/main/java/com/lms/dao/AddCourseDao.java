package com.lms.dao;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.lms.entity.AddCourse;
import com.lms.entity.Courses;
import com.lms.repository.AddCourseRepository;


@Component
public class AddCourseDao {
	

	@Autowired
	AddCourseRepository courserepository;

	
	
	public AddCourse addnewcourse(AddCourse courses) {
		

//		courses.setCourseid(System.currentTimeMillis());

		return courserepository.save(courses);

	}
	
	public List<AddCourse> findallcourses() {
		return courserepository.findAll();

	}
}
