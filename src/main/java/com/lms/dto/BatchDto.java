package com.lms.dto;

import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.stereotype.Component;

import lombok.Data;

@Component
@Data
public class BatchDto {
	
	
	private String courseid;
	private long Batchid;
	private String batchno;
	private String trainingmode;
	private String studentcapacity;
	private String startdate;
	private String Enddate;

}
