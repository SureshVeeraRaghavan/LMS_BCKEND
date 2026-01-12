package com.lms.entity;


import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import lombok.Data;

@Document(collection = "Batch")
@Data
public class Batch {
	
	@Field("course_id")
	private String courseid;
	@Field("Batch_id")
	private long Batchid;
    @Field("batch_no")
	private String batchno;
    @Field("training_ngmode")
	private String trainingmode;
    @Field("Student_capacity")
	private String studentcapacity;
    @Field("start_data")
	private String startdate;
    @Field("end_date")
	private String Enddate;
}
