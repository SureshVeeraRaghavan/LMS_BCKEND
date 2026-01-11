package com.lms.dto;

import java.util.List;
import java.util.Map;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.stereotype.Component;

import lombok.Data;

@Component
@Data
public class AddCourseDto {
	
	
    private String trainerId;
	private String courseid;
    private String coursename;
    private String coursecategory;
    private String courselevel;
    private String certificateavalibility;
    private String noofmodule;
    private int rating;
    private List<Object> modules;  
	  private List<Map<String, Object>> metadata;


}
