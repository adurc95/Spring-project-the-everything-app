package superapp.superappobjects;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import exception.DeprecationException;
import exception.InputException;
import exception.NotFoundException;
import superapp.users.UserConverter;

//TODO need to change the name of this class to general name
@Service
public class  H2ObjectService implements ExpandedObjectService {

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
	@Deprecated
	public List<ObjectBoundary> retrieveAllObject() {
		throw new DeprecationException("You should not invoke this method, use the pagaination supporting method instead");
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
	@Deprecated
	public List<ObjectBoundary> searchByType(String message) {
		throw new DeprecationException("You should not invoke this method, use the pagaination supporting method instead");
	}
	@Value("${spring.application.name}")
	public void setDefaultSuperAppName(String name) {
		this.defaultName = name;
	}

	@Override
	@Transactional(readOnly = true)
	public List<ObjectBoundary> getAllObjects(int size, int page) {
		return this.superAppDao
				.findAll(PageRequest.of(page, size, Direction.DESC, "type","alias", "id"))
				.stream()
				.map(this.objectconverter::toBoundary)
				.peek(System.err::println)
				.toList();
	}

	@Override
	public List<ObjectBoundary> searchByType(String type, int size, int page) {
		return this.superAppDao
				.findAllByType(type,
					PageRequest.of(page, size, Direction.ASC, 
						"lastName", "firstName",
						"id"))
				.stream()
				.map(entity->this.objectconverter.toBoundary(entity))
				.toList();
	}


	
	
	

}
