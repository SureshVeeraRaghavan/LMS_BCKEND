package com.lms.service;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import com.lms.config.ResponseStructure;
import com.lms.dao.PurchasedCourseDao;
import com.lms.entity.AddCourse;
import com.lms.entity.UserPurchasedCourse;
import com.lms.exceptions.CourseIdnotFoundException;
import com.lms.exceptions.FieldcannotbeEmpty;
import com.lms.exceptions.IdNotFoundException;


import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class PurchasedCourseService {

	@Autowired
	PurchasedCourseDao purchasedao;

	@Autowired
	private MongoOperations mongoOperations;

	public ResponseEntity<ResponseStructure<List<UserPurchasedCourse>>> savepurchasedcourse(
			UserPurchasedCourse purchasedcourse) {
		log.info("batch" + purchasedcourse);
		UserPurchasedCourse parchased = purchasedao.savepurchasedcourse(purchasedcourse);
		if (parchased != null) {

			ResponseStructure<List<UserPurchasedCourse>> responseStructure = new ResponseStructure<>();
			responseStructure.setMessage("Batch created successfully");
			responseStructure.setStatus(HttpStatus.CREATED.value());
			responseStructure.setData(parchased);

			return new ResponseEntity<ResponseStructure<List<UserPurchasedCourse>>>(HttpStatus.OK);
		} else {
			throw new FieldcannotbeEmpty("Field can not be empty");
		}
	}
	 public ResponseEntity<ResponseStructure<List<AddCourse>>> getCoursesByUserI(String userId) {
		 System.out.println(userId);
		 if(userId==null&& userId.isBlank())
		 {
			 throw new 	IdNotFoundException("User id not found");
		 }
	        Aggregation aggregation = Aggregation.newAggregation(
	         Aggregation.match(Criteria.where("userid").is(userId) .and("status").is("p") ),
	            Aggregation.lookup("Add_courses",  // target collection name
	                "courseid",     // field in purchases
	                "course_id",    // field in courses
	                "course"        // alias for joined courses
	            ),
	             Aggregation.unwind("course", true), Aggregation.replaceRoot("course") );
	             List<AddCourse> courses = mongoOperations .aggregate(aggregation, "User_Purchasedcourse", AddCourse.class)
	                .getMappedResults(); 
//	        courses.forEach(System.err::println);
	        if(courses!=null)
	        {
	        	 ResponseStructure<List<AddCourse>> structure = new ResponseStructure<>();
	 			structure.setData(courses);
	 			structure.setMessage("course founded");
	 			structure.setStatus(HttpStatus.OK.value());
	 			return new ResponseEntity<ResponseStructure<List<AddCourse>>>(structure, HttpStatus.OK);
	        }
	        else {
	        	throw new CourseIdnotFoundException("course not found");
	        }
	              
	    }
}
