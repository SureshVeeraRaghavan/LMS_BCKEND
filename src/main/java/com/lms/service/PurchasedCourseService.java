package com.lms.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.aggregation.ConvertOperators;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.lms.config.ResponseStructure;
import com.lms.dao.PurchasedCourseDao;
import com.lms.dto.BatchDto;
import com.lms.entity.AddCourse;
import com.lms.entity.Batch;
import com.lms.entity.Questions;
import com.lms.entity.UserPurchasedCourse;
import com.lms.exceptions.CourseIdnotFoundException;
import com.lms.exceptions.FieldcannotbeEmpty;
import com.lms.exceptions.UserAlreadyExistsException;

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

	public List<AddCourse> getCoursesByUserId(String userId) {
		Query query = Query.query(Criteria.where("userid").is(userId)
                .and("status").is("p"));

List<UserPurchasedCourse> purchases = mongoOperations.find(query, UserPurchasedCourse.class);
System.err.println(purchases);
		Aggregation aggregation = Aggregation.newAggregation(
				
				 Aggregation.match(Criteria.where("userid").is(userId)
                         .and("status").is("p")),
				// Lookup courses collection
//				Aggregation.lookup("courses", // target collection
//						"courseid", // field in purchases collection
//						"course_id", // field in courses collection
//						"course" // alias
//				),
				  Aggregation.addFields()
                  .addFieldWithValue("courseidStr", ConvertOperators.ToString.toString("$courseid"))
                  .build(),

       // Step 3: Lookup courses collection
                  Aggregation.lookup("courses", "courseid", "course_id", "course"),

				Aggregation.unwind("course",true), Aggregation.replaceRoot("course"));
		System.err.println("Purchases:");
		List<UserPurchasedCourse> purchasess = mongoOperations.find(query, UserPurchasedCourse.class);
		purchasess.forEach(System.err::println);
		AggregationResults<org.bson.Document> rawResults =
		        mongoOperations.aggregate(aggregation, "purchases", org.bson.Document.class);

		rawResults.forEach(doc -> System.err.println(doc.toJson()));
		System.err.println("Aggregated Courses:");
		List<AddCourse> courses = mongoOperations.aggregate(aggregation, "purchases", AddCourse.class).getMappedResults();
		courses.forEach(System.err::println);

		//////////////return courses;


		

		return mongoOperations.aggregate(aggregation, "purchases", AddCourse.class).getMappedResults();
	}
	
	 public List<AddCourse> getCoursesByUserI(String userId) {

	        // Step 1: Match purchases for the user with status "p"
	        Aggregation aggregation = Aggregation.newAggregation(
	            Aggregation.match(
	                Criteria.where("userid").is(userId)
	                        .and("status").is("p")
	            ),

	            // Step 2: Lookup courses from Add_courses collection
	            Aggregation.lookup(
	                "Add_courses",  // target collection name
	                "courseid",     // field in purchases
	                "course_id",    // field in courses
	                "course"        // alias for joined courses
	            ),

	            // Step 3: Unwind course array, preserve empty to avoid errors
	            Aggregation.unwind("course", true),

	            // Step 4: Replace root with the course document
	            Aggregation.replaceRoot("course")
	        );

	        // Step 5: Debugging (optional)
	        AggregationResults<org.bson.Document> rawResults =
	                mongoOperations.aggregate(aggregation, "User_Purchasedcourse", org.bson.Document.class);

	        System.err.println("Raw Aggregation Results:");
	        rawResults.forEach(doc -> System.err.println(doc.toJson()));

	        // Step 6: Map results to AddCourse objects
	        List<AddCourse> courses = mongoOperations
	                .aggregate(aggregation, "User_Purchasedcourse", AddCourse.class)
	                .getMappedResults();

	        System.err.println("Mapped Courses:");
	        courses.forEach(System.err::println);

	        return courses;
	    }
}
