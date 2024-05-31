package demo.superapps;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
public class  H2ObjectService implements ObjectService {

	private ObjectDao superAppDao;
	private String defaultSuperApp;
	private ObjectConverter objectconvert;
	public H2ObjectService(ObjectDao superAppDao,ObjectConverter objectconvert) {
		this.superAppDao = superAppDao;
		this.objectconvert = objectconvert;
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<ObjectBoundary> retrieveObject(String superApp,String id) {
		String idStr = this.objectconvert.convertToEntityString(superApp,id);
		Optional<ObjectEntity> entityOp = this.superAppDao.findById(idStr);
		Optional<ObjectBoundary> boundaryOp = entityOp.map(this.objectconvert::toBoundary);
		if(boundaryOp.isEmpty())
			System.err.println("no superApp found");
		
		return boundaryOp;
	}
	@Value("${spring.application.name:2024b.Gal.Israeli}")
	public void setDefaultSuperApp(String defaultSuperApp) {
		System.err.println("**** reading from configuration default first name: " + defaultSuperApp);
		this.defaultSuperApp = defaultSuperApp;
	}

	@Override
	@Transactional(readOnly = true)
	public List<ObjectBoundary> retrieveAllObject() {
		List<ObjectEntity> entities = this.superAppDao.findAll();
		List<ObjectBoundary> boundaries = new ArrayList<>();
		for (ObjectEntity entity : entities) {
			boundaries.add(this.objectconvert.toBoundary(entity));
		}
		return boundaries;
	}
	//TODO add the rest of entity attributes
	@Override
	@Transactional(readOnly = false)
	public ObjectBoundary createAnObject(ObjectBoundary demoBoundary) {
		demoBoundary.getObjectId().setId(UUID.randomUUID().toString());
		demoBoundary.setCreatedAt(new Date());
		if(demoBoundary.getObjectId().getSuperApp() == null)
			demoBoundary.getObjectId().setSuperApp(defaultSuperApp);
		if(demoBoundary.getAlias() == null)
			demoBoundary.setAlias(demoBoundary.getObjectId().getSuperApp());
		
		ObjectEntity entity = this.objectconvert.toEntity(demoBoundary);
		entity = this.superAppDao.save(entity);
		return this.objectconvert.toBoundary(entity);
	}

	@Override
	@Transactional(readOnly = false)
	public void deleteAllObjects() {
		this.superAppDao.deleteAll();
	}

	@Override
	@Transactional(readOnly = false)
	public void updateAnObject(String superApp,String id, ObjectBoundary update) {
		String objectID = this.objectconvert.convertToEntityString(superApp,id);
		ObjectEntity entity = this.superAppDao.findById(objectID)
				.orElseThrow(()->new RuntimeException(
				"************Could not find super app object for update by id: " + objectID));
		
		if(update.getAlias() != null)
			entity.setAlias(update.getAlias());
		if(update.getDetails() != null)
			entity.setDetails(update.getDetails());
		
		entity = this.superAppDao.save(entity);
	}

	@Override
	public List<ObjectBoundary> searchByType(String message) {
		return this.superAppDao
				.findAllByType(message)
				.stream()
				.map(entity->this.objectconvert.toBoundary(entity))
				.toList();
	}


	
	
	

}
