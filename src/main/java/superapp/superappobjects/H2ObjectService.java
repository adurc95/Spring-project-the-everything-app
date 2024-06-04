package superapp.superappobjects;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import exception.InputException;
import exception.NotFoundException;
import superapp.users.UserConverter;


@Service
public class  H2ObjectService implements ObjectService {

	private ObjectDao superAppDao;
	private ObjectConverter objectconverter;
	private UserConverter userconverter;
	private String defaultName;

	public H2ObjectService(ObjectDao superAppDao, ObjectConverter objectconverter,
			UserConverter userconverter) {
		this.superAppDao = superAppDao;
		this.objectconverter = objectconverter;
		this.userconverter = userconverter;
	}
	
	@Override
	@Transactional(readOnly = true)
	public Optional<ObjectBoundary> retrieveObject(String superApp,String id) {
		String idStr = this.userconverter.convertToEntityId(superApp,id);
		Optional<ObjectEntity> entityOp = this.superAppDao.findById(idStr);
		Optional<ObjectBoundary> boundaryOp = entityOp.map(this.objectconverter::toBoundary);
		if(boundaryOp.isEmpty())
			new NotFoundException("no superApps found");
		
		return boundaryOp;
	}

	@Override
	@Transactional(readOnly = true)
	public List<ObjectBoundary> retrieveAllObject() {
		List<ObjectEntity> entities = this.superAppDao.findAll();
		List<ObjectBoundary> boundaries = new ArrayList<>();
		for (ObjectEntity entity : entities) {
			boundaries.add(this.objectconverter.toBoundary(entity));
		}
		return boundaries;
	}
	@Override
	@Transactional(readOnly = false)
	public ObjectBoundary createAnObject(ObjectBoundary demoBoundary) {
		demoBoundary.getObjectId().setId(UUID.randomUUID().toString());
		demoBoundary.getObjectId().setSuperApp(defaultName);
		demoBoundary.setCreatedAt(new Date());
		if(demoBoundary.getAlias() == null || demoBoundary.getAlias().isEmpty())
			demoBoundary.setAlias(demoBoundary.getObjectId().getSuperApp());
		if(!LocationIsCorect(demoBoundary.getLocation()))
			demoBoundary.setLocation(Map.of("Latitude",0.0,"Longitude",0.0));
		if(demoBoundary.getCreatedBy() == null ||
				demoBoundary.getCreatedBy().getUserid().getEmail() == null ||
				demoBoundary.getCreatedBy().getUserid().getSuperApp() == null||
				demoBoundary.getCreatedBy().getUserid() == null)
			throw new InputException("object must have a user with a superApp name and email");
			
		ObjectEntity entity = this.objectconverter.toEntity(demoBoundary);
		entity = this.superAppDao.save(entity);
		return this.objectconverter.toBoundary(entity);
	}

	public boolean LocationIsCorect(Map<String, Double> location) {
		if(location.size() != 2)
			return false;
		if(location.get("Longitude") == null || location.get("Latitude") == null)
			return false;
		if(location.get("Latitude").doubleValue() < 0 || location.get("Longitude").doubleValue() < 0)
			return false;
		return true;
	}

	@Override
	@Transactional(readOnly = false)
	public void deleteAllObjects() {
		this.superAppDao.deleteAll();
	}

	@Override
	@Transactional(readOnly = false)
	public void updateAnObject(String superApp,String id, ObjectBoundary update) {
		String objectID = this.userconverter.convertToEntityId(superApp,id);
		ObjectEntity entity = this.superAppDao.findById(objectID)
				.orElseThrow(()->new NotFoundException(
				"************Could not find super app object for update by id: " + objectID));
		/*if(update.getObjectId() != null)
		{
			if(update.getObjectId().getSuperApp().compareTo(superApp) != 0)
			{
				entity.setId(this.userconverter.convertToEntityId(update.getObjectId().getSuperApp(),id));
			}
		}*/
		if(update.getAlias() != null)
			entity.setAlias(update.getAlias());
		if(update.getDetails() != null)
			entity.setDetails(update.getDetails());
		if(update.getType() != null)
			entity.setType(update.getType());
		if(update.getLocation() != null && LocationIsCorect(update.getLocation()))
			entity.setLocation(update.getLocation());
		if(update.getActive() != null)
			entity.setActive(update.getActive());
		if(update.getCreatedBy() != null)
			entity.setCreatedBy(this.userconverter.convertToEntityId(update.getCreatedBy().getUserid().getSuperApp()
					,update.getCreatedBy().getUserid().getEmail()));
		entity = this.superAppDao.save(entity);
	}

	@Override
	public List<ObjectBoundary> searchByType(String message) {
		return this.superAppDao
				.findAllByType(message)
				.stream()
				.map(entity->this.objectconverter.toBoundary(entity))
				.toList();
	}
	@Value("${spring.application.name}")
	public void setDefaultSuperAppName(String name) {
		this.defaultName = name;
	}


	
	
	

}
