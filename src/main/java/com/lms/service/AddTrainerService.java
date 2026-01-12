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

import org.springframework.data.mongodb.core.MongoOperations;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDDocumentInformation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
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
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lms.config.ResponseStructure;
import com.lms.dao.AddTrainerDao;
import com.lms.dto.AddTrainerDto;
import com.lms.entity.AddTrainer;
import com.lms.entity.Courses;
import com.lms.exceptions.CourseIdnotFoundException;
import com.lms.exceptions.FieldcannotbeEmpty;
import com.lms.exceptions.IdAlreadyExistsException;
import com.lms.repository.AddTrainerRepository;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class AddTrainerService {
	
	@Value("${task.file.path:uploads/}")
	private String taskFilePath;
	@Autowired
	AddTrainerDao addtrainerdao;
	@Autowired
	AddTrainerRepository trainerrepo;
	 @Autowired
	  private MongoOperations mongoOperations;
	
	private Map<String, Object> extractPdfMetadata(File file) throws Exception {

		Map<String, Object> map = new HashMap<>();

		PDDocument document = PDDocument.load(file);
		PDDocumentInformation info = document.getDocumentInformation();

		map.put("author", info.getAuthor());
		map.put("title", info.getTitle());
		map.put("pages", document.getNumberOfPages());

		if (info.getCreationDate() != null) {
			map.put("createdISO", info.getCreationDate().getTime().toInstant().toString());
		}

		document.close();
		return map;
	}
	
//	public ResponseEntity<?> uploadAndGetMetadata(MultipartFile[] files) {
//
//		String UPLOAD_DIR = "uploads/";
//		List<Map<String, Object>> metadataList = new ArrayList<>();
//
//		try {
//			for (MultipartFile file : files) {
//
//				String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
//				Path filePath = Paths.get(UPLOAD_DIR + fileName);
//
//				Files.createDirectories(filePath.getParent());
//				Files.write(filePath, file.getBytes());
//
//				String mime = file.getContentType();
//				Map<String, Object> map = new HashMap<>();
//
//				map.put("fileName", fileName);
//				map.put("fileSizeKB", file.getSize() / 1024);
//				map.put("mimeType", mime);
//
//				File savedFile = filePath.toFile();
//
//				 if (mime.equals("application/pdf")) {
//					map.putAll(extractPdfMetadata(savedFile));
//				} 
//
//				metadataList.add(map);
//			}
//
//			return ResponseEntity.ok(metadataList);
//
//		} catch (Exception e) {
//			e.printStackTrace();
//			return ResponseEntity.status(500).body("Error extracting metadata");
//		}
//	}
	public ResponseEntity<?> uploadAndGetMetadata(MultipartFile[] files) {

	    List<Map<String, Object>> metadataList = new ArrayList<>();

	    if (files == null || files.length == 0) {
	        return ResponseEntity.ok(metadataList);
	    }

	    try {
	        // Ensure directory exists
	        Files.createDirectories(Paths.get(taskFilePath));

	        for (MultipartFile file : files) {

	            String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
	            Path filePath = Paths.get(taskFilePath, fileName);

	            Files.write(filePath, file.getBytes());

	            String mime = file.getContentType();
	            Map<String, Object> map = new HashMap<>();

	            map.put("fileName", fileName);
	            map.put("filePath", filePath.toString());
	            map.put("fileSizeKB", file.getSize() / 1024);
	            map.put("mimeType", mime);

	            File savedFile = filePath.toFile();

	            if ("application/pdf".equals(mime)) {
	                map.putAll(extractPdfMetadata(savedFile));
	            }
	            else if (mime.startsWith("image")) {
					map.putAll(extractImageMetadata(savedFile));}

	            metadataList.add(map);
	        }

	        return ResponseEntity.ok(metadataList);

	    } catch (Exception e) {
	        log.error("Error extracting metadata", e);
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
	                .body("Error extracting metadata");
	    }
	}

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
	public ResponseEntity<ResponseStructure<AddTrainerDto>> savetrainer(AddTrainer trainer,MultipartFile[] files) {
		
		File folder = new File("uploads");
		String[] fil = folder.list();

		if (files != null && files.length > 0) {
			log.info("Files present in uploads folder:");
			for (String f : fil) {
				System.out.println(f);
			}
		} else {
			log.info("No files found in uploads folder");
		}
		if (folder.exists() && folder.isDirectory()) {
			log.info("Folder exists");
		} else {
			log.info("Folder does NOT exist");
		}
	



		if (trainer == null) {
			throw new FieldcannotbeEmpty("Trainer cannot be null");
		}
		ResponseEntity<?> metaResponse = uploadAndGetMetadata(files);
		
		if (metaResponse.getStatusCode().is2xxSuccessful()) {
			@SuppressWarnings("unchecked")
			List<Map<String, Object>> metadataList = (List<Map<String, Object>>) metaResponse.getBody();

			trainer.setMetadata(metadataList);
		}
		boolean exists=trainerrepo.existsByTrainerid(trainer.getTrainerid());
		System.err.println(exists);
		if(exists)
		{
	    throw new IdAlreadyExistsException("id already exists");
		}
		else {
		   trainer=addtrainerdao.addnewtarineer(trainer);
		    log.info("trainer"+trainer);
	         AddTrainerDto dto=new AddTrainerDto();
	         dto.setAbouttrainer(trainer.getAbouttrainer());
	         dto.setAddress(trainer.getAddress());
	         dto.setAdminid(trainer.getAdminid());
	         dto.setAreoferperience(trainer.getAreoferperience());
	        
	         dto.setAssignedcourse(trainer.getAssignedcourse());
	         dto.setAttachresume(trainer.getAttachresume());
	         dto.setCity(trainer.getCity());
	         dto.setContactnumber(trainer.getContactnumber());
	         dto.setCourselevel(trainer.getCourselevel());
	         dto.setDateofbirth(trainer.getDateofbirth());
	         dto.setLanguageknown(trainer.getLanguageknown());
	         dto.setYearofexperience(trainer.getYearofexperience());
	         dto.setTrainerstatus(trainer.getTrainerstatus());
	         dto.setTrainername(trainer.getTrainername());
	         dto.setTrainerid(trainer.getTrainerid());
	         dto.setTemporaraypassword(trainer.getTemporaraypassword());
	         dto.setState(trainer.getState());
	         dto.setAssignedcourseid(trainer.getAssignedcourseid());
	         dto.setQualification(trainer.getQualification());
	         dto.setLoginemail(trainer.getLoginemail());
	         dto.setPersonalemailid(trainer.getPersonalemailid());
	         dto.setMetadata(trainer.getMetadata());
	         dto.setStatus(trainer.getStatus());
	         ResponseStructure<AddTrainerDto>responseStructure= new ResponseStructure<>();
			responseStructure.setMessage("trainer created successfully");
			responseStructure.setStatus(HttpStatus.CREATED.value());
			responseStructure.setData(dto);
			return new ResponseEntity<ResponseStructure<AddTrainerDto>>(responseStructure,HttpStatus.OK);
		}
		
	}
	
	
	
	
	public ResponseEntity<ResponseStructure<String>> updateTrainer(String id, AddTrainerDto request) {
         log.info("update tainer srvice called");		
	    Map<String, Object> fields =new ObjectMapper().convertValue(request, Map.class);
	     System.out.println(fields);
	    fields.entrySet().removeIf(entry -> entry.getValue() == null);
	    if (fields.isEmpty()) {
	         throw new FieldcannotbeEmpty("fieldcannot be empty");
	    }
	    Update update = new Update();
	    fields.forEach(update::set);
	    Query query = new Query(Criteria.where("trainerid").is(id));
	    var result =  mongoOperations.updateFirst(query, update, AddTrainer.class);
	    
	    if (result.getModifiedCount() > 0) {
	    	  ResponseStructure<String>responseStructure= new ResponseStructure<>();
				responseStructure.setMessage("trainer updated successfully");
				responseStructure.setStatus(HttpStatus.CREATED.value());
				responseStructure.setData(null);
				return new ResponseEntity<ResponseStructure<String>>(responseStructure,HttpStatus.OK);
	    } else {
	    	 ResponseStructure<String>responseStructure= new ResponseStructure<>();
				responseStructure.setMessage("Trainer not found or no changes applied");
				responseStructure.setStatus(HttpStatus.NOT_FOUND.value());
				responseStructure.setData(null);
				return new ResponseEntity<ResponseStructure<String>>(responseStructure,HttpStatus.OK);
	    }
	}

	
	public ResponseEntity<ResponseStructure<List<AddTrainer>>> findallthetrainer() {
		List<AddTrainer> trainer =addtrainerdao.findalltrainer(); 
		List<AddTrainerDto> addtrainerdto = new ArrayList<>();
		if (trainer != null && !trainer.isEmpty()) {
			for (AddTrainer t : trainer) {
//				System.err.println(b.getCourseid());
				AddTrainerDto trainerdto = new 	AddTrainerDto();
				trainerdto.setAddress(t.getAddress());
				trainerdto.setAbouttrainer(t.getAbouttrainer());
				trainerdto.setAdminid(t.getAdminid());
				trainerdto.setAreoferperience(t.getAreoferperience());
				trainerdto.setAssignedcourse(t.getAssignedcourse());
				trainerdto.setAttachresume(t.getAttachresume());
				trainerdto.setCity(t.getCity());
				trainerdto.setContactnumber(t.getContactnumber());
				trainerdto.setCourselevel(t.getCourselevel());
				trainerdto.setDateofbirth(t.getDateofbirth());
				trainerdto.setMetadata(t.getMetadata());
				trainerdto.setTrainerstatus(t.getTrainerstatus());
				trainerdto.setAssignedcourseid(t.getAssignedcourseid());
				trainerdto.setYearofexperience(t.getYearofexperience());
				trainerdto.setState(t.getState());
				trainerdto.setLoginemail(t.getLoginemail());
				trainerdto.setTemporaraypassword(t.getTemporaraypassword());
				trainerdto.setTrainerid(t.getTrainerid());
				trainerdto.setTrainername(t.getTrainername());
				trainerdto.setPersonalemailid(t.getPersonalemailid());
				trainerdto.setQualification(t.getQualification());
				trainerdto.setLanguageknown(t.getLanguageknown());
				trainerdto.setStatus(t.getStatus());
				
				addtrainerdto.add(trainerdto);

			}

			ResponseStructure<List<AddTrainer>> structure = new ResponseStructure<>();
			structure.setData(addtrainerdto);
			structure.setMessage("Batch founded");
			structure.setStatus(HttpStatus.OK.value());
			return new ResponseEntity<ResponseStructure<List<AddTrainer>>>(structure, HttpStatus.OK);
		} else {
			throw new CourseIdnotFoundException("Batch not found");
		}

	}

	
	
	public ResponseEntity<ResponseStructure<List<AddTrainer>>> deactivethetrainer(String trainerid) {

		
		  Query query = new Query(Criteria.where("trainerid").is(trainerid));
		    Update update = new Update().set("Status", "D");
		    var result = mongoOperations.updateFirst(query, update, AddTrainer.class);
		  if (result.getMatchedCount() == 0) {

			ResponseStructure<List<AddTrainer>> structure = new ResponseStructure<>();
			structure.setMessage("trainer not found");
			structure.setStatus(HttpStatus.NOT_FOUND.value());
//         structure.setData(dtoList);
			return new ResponseEntity<ResponseStructure<List<AddTrainer>>>(structure,HttpStatus.OK);
		}
		ResponseStructure<List<AddTrainer>> structure = new ResponseStructure<>();
		structure.setData(new ArrayList<>());
		structure.setMessage("Trainer deactivated successfully");
		structure.setStatus(HttpStatus.OK.value());
		return new ResponseEntity<ResponseStructure<List<AddTrainer>>>(structure, HttpStatus.OK);
	}
}
