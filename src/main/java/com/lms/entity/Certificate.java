package com.lms.entity;

import java.util.List;
import java.util.Map;

import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "certificate")
public class Certificate {
	
	public String getUserid() {
		return userid;
	}

	public Certificate() {
		super();
	}

	public void setUserid(String userid) {
		this.userid = userid;
	}
	public List<Map<String, Object>> getMetadata() {
		return metadata;
	}
	public void setMetadata(List<Map<String, Object>> metadata) {
		this.metadata = metadata;
	}
	private String userid;
	 private List<Map<String, Object>> metadata;
	 public Certificate(String userid, List<Map<String, Object>> metadata) {
		super();
		this.userid = userid;
		this.metadata = metadata;
	 }

}
