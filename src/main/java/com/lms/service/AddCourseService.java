package com.lms.service;

import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import com.drew.imaging.ImageMetadataReader;
import com.drew.metadata.Directory;
import com.drew.metadata.Metadata;
import com.lms.config.ResponseStructure;
import com.lms.dao.AddCourseDao;
import com.lms.dto.AddCourseDto;
import com.lms.entity.AddCourse;


import com.lms.exceptions.CourseIdnotFoundException;
import com.lms.exceptions.FieldcannotbeEmpty;
import com.lms.exceptions.IdAlreadyExistsException;
import com.lms.repository.AddCourseRepository;
import com.mongodb.BasicDBObject;
import com.mongodb.client.result.UpdateResult;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class AddCourseService {

	@Autowired
	AddCourseDao coursedao;
	@Autowired
	AddCourseDto addcoursedto;


	@Autowired
	AddCourseRepository courserepository;
	
	  @Autowired
	   private MongoOperations mongoOperations;


	public ResponseEntity<?> uploadAndGetMetadata(MultipartFile[] files) {

		String UPLOAD_DIR = "uploads/";
		List<Map<String, Object>> metadataList = new ArrayList<>();

		try {
			for (MultipartFile file : files) {

				String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
				Path filePath = Paths.get(UPLOAD_DIR + fileName);

				Files.createDirectories(filePath.getParent());
				Files.write(filePath, file.getBytes());

				String mime = file.getContentType();
				Map<String, Object> map = new HashMap<>();

				map.put("fileName", fileName);
				map.put("fileSizeKB", file.getSize() / 1024);
				map.put("mimeType", mime);

				File savedFile = filePath.toFile();

				if (mime.startsWith("image")) {
					map.putAll(extractImageMetadata(savedFile));
				}

				metadataList.add(map);
			}

			return ResponseEntity.ok(metadataList);

		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.status(500).body("Error extracting metadata");
		}
	}

	// image metadata
	private Map<String, Object> extractImageMetadata(File file) throws Exception {

		Map<String, Object> map = new HashMap<>();

		Metadata metadata = ImageMetadataReader.readMetadata(file);

		for (Directory dir : metadata.getDirectories()) {
			for (com.drew.metadata.Tag tag : dir.getTags()) {
				map.put(tag.getTagName(), tag.getDescription());
			}
		}

		BufferedImage img = ImageIO.read(file);
		if (img != null) {
			map.put("width", img.getWidth());
			map.put("height", img.getHeight());
		}

		return map;
	}

	public ResponseEntity<ResponseStructure<?>> savecourse(AddCourse course, MultipartFile[] files) {

//        log.info("Entered savecourse()");
		File folder = new File("uploads");
//	String[] fil = folder.list();
//
//	if (files != null && files.length > 0) {
//		log.info("Files present in uploads folder:");
//		for (String f : fil) {
//			System.out.println(f);
//		}
//	} else {
//		log.info("No files found in uploads folder");
//	}
		if (folder.exists() && folder.isDirectory()) {
			log.info("Folder exists");
		} else {
			log.info("Folder does NOT exist");
		}

		if (course == null) {
			throw new FieldcannotbeEmpty("Course field cannot be empty");
		}
		ResponseEntity<?> metaResponse = uploadAndGetMetadata(files);

		if (metaResponse.getStatusCode().is2xxSuccessful()) {
			List<Map<String, Object>> metadataList = (List<Map<String, Object>>) metaResponse.getBody();

			course.setMetadata(metadataList);
		}

		boolean idexists=courserepository.existsBycourseid(course.getCourseid());
		if(idexists)
		{
			throw new IdAlreadyExistsException("id already exists");
		}
		else {

		course = coursedao.addnewcourse(course);
		addcoursedto.setCertificateavalibility(course.getCertificateavalibility());
		addcoursedto.setCourseid(course.getCourseid());
		addcoursedto.setTrainerId(course.getTrainerId());
		addcoursedto.setCoursename(course.getCoursename());
		addcoursedto.setCourselevel(course.getCourselevel());
		addcoursedto.setNoofmodule(course.getNoofmodule());
		addcoursedto.setModules(course.getModules());
		addcoursedto.setMetadata(course.getMetadata());
		addcoursedto.setCoursecategory(course.getCoursecategory());
		ResponseStructure<AddCourseDto> structure = new ResponseStructure<>();
		structure.setMessage("course detail created successfully");
		structure.setData(addcoursedto);
		structure.setStatus(HttpStatus.CREATED.value());

		return new ResponseEntity<>(structure, HttpStatus.CREATED);
		}


		

	}

	public ResponseEntity<ResponseStructure<List<AddCourse>>> findallthecourses() {
		List<AddCourse> courses = coursedao.findallcourses();
		List<AddCourseDto> coursedto = new ArrayList<>();
		if (courses != null && !courses.isEmpty()) {
			for (AddCourse c : courses) {
				System.err.println(c.getCourseid());
				AddCourseDto coudto = new AddCourseDto();
				coudto.setCertificateavalibility(c.getCertificateavalibility());
				coudto.setCoursecategory(c.getCoursecategory());
				coudto.setTrainerId(c.getTrainerId());
				coudto.setCourselevel(c.getCourselevel());
				coudto.setCoursename(c.getCoursename());
				coudto.setCourseid(c.getCourseid());
				coudto.setMetadata(c.getMetadata());
				coudto.setModules(c.getModules());
				coudto.setNoofmodule(c.getNoofmodule());
				coudto.setRating(c.getRating());
				coursedto.add(coudto);

			}

			ResponseStructure<List<AddCourse>> structure = new ResponseStructure<>();
			structure.setData(coursedto);
			structure.setMessage("course founded");
			structure.setStatus(HttpStatus.OK.value());
			return new ResponseEntity<ResponseStructure<List<AddCourse>>>(structure, HttpStatus.OK);
		} else {
			throw new CourseIdnotFoundException("course not found");
		}

	}

	
	
	public ResponseEntity<ResponseStructure<String>> deleteModule(String courseId, String moduleId) {
		Query query = Query.query(
		        Criteria.where("course_id").is(courseId)
		        .and("Modules.moduleId").is(moduleId)
		);

		Update update = new Update()
				.pull("Modules", new BasicDBObject("moduleId", moduleId));

		UpdateResult result =
		        mongoOperations.updateFirst(query, update, AddCourse.class);
		ResponseStructure<String> responseStructure = new ResponseStructure<>();

        if (result.getMatchedCount() == 0) {
            responseStructure.setMessage("Course or Module not found");
            responseStructure.setStatus(HttpStatus.NOT_FOUND.value());
            responseStructure.setData(null);

            return new ResponseEntity<>(responseStructure, HttpStatus.NOT_FOUND);
        }

        if (result.getModifiedCount() == 0) {
            responseStructure.setMessage("Module already deleted");
            responseStructure.setStatus(HttpStatus.CONFLICT.value());
            responseStructure.setData(null);

            return new ResponseEntity<>(responseStructure, HttpStatus.CONFLICT);
        }

        responseStructure.setMessage("Module deleted successfully");
        responseStructure.setStatus(HttpStatus.OK.value());
        responseStructure.setData("DELETED");

        return new ResponseEntity<>(responseStructure, HttpStatus.OK);
	}


}
