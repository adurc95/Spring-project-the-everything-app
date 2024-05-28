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
public class  H2SuperAppService implements SuperAppService {

	private SuperAppDao superAppDao;
	private String defaultSuperApp;
	public H2SuperAppService(SuperAppDao superAppDao) {
		this.superAppDao = superAppDao;
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<SuperAppBoundary> getSpecificSuperApp(String id) {
		Optional<SuperAppEntity> entityOp = this.superAppDao.findById(id);
		Optional<SuperAppBoundary> boundaryOp = entityOp.map(this::toBoundary);
		if(boundaryOp.isEmpty())
			System.err.println("no superApp found");
		
		return boundaryOp;
	}
	@Value("${Default.SuperApp:SuperApp.Demo}")//@Value("${spring.application.name:2024b.Gal.Israeli}")
	public void setDefaultSuperApp(String defaultSuperApp) {
		System.err.println("**** reading from configuration default first name: " + defaultSuperApp);
		this.defaultSuperApp = defaultSuperApp;
	}

	@Override
	@Transactional(readOnly = true)
	public List<SuperAppBoundary> getAllSuperApps() {
		List<SuperAppEntity> entities = this.superAppDao.findAll();
		List<SuperAppBoundary> boundaries = new ArrayList<>();
		for (SuperAppEntity entity : entities) {
			boundaries.add(this.toBoundary(entity));
		}
		return boundaries;
	}

	@Override
	@Transactional(readOnly = false)
	public SuperAppBoundary createSuperApp(SuperAppBoundary demoBoundary) {
		demoBoundary.getObjectId().setId(UUID.randomUUID().toString());
		demoBoundary.setCreatedAt(new Date());
		if(demoBoundary.getObjectId().getSuperApp() == null)
			demoBoundary.getObjectId().setSuperApp(defaultSuperApp);
		if(demoBoundary.getAlias() == null)
			demoBoundary.setAlias(demoBoundary.getObjectId().getSuperApp());
		
		SuperAppEntity entity = this.toEntity(demoBoundary);
		entity = this.superAppDao.save(entity);
		return this.toBoundary(entity);
	}

	@Override
	@Transactional(readOnly = false)
	public void deleteAllSuperApp() {
		this.superAppDao.deleteAll();
	}

	@Override
	@Transactional(readOnly = false)
	public void updateSuperApp(String superApp,String id, SuperAppBoundary update) {
		String objectID = convertToEntityString(superApp,id);
		//TODO fixed the getById its not the same as in eyal code
		//SuperAppEntity entity1 = this.superAppDao.getById(objectID);
		SuperAppEntity entity = this.superAppDao.findById(objectID)
				.orElseThrow(()->new RuntimeException(
				"************Could not find super app object for update by id: " + objectID));
		
		if(update.getAlias() != null)
			entity.setAlias(update.getAlias());
		if(update.getDetails() != null)
			entity.setDetails(update.getDetails());
		if(update.getCreatedBy().getUserId() != null)
		{
			if(update.getCreatedBy().getUserId().getSuperApp() != null)
				entity.setName(update.getCreatedBy().getUserId().getSuperApp());
			if(update.getCreatedBy().getUserId().getEmail() != null)
				entity.setId(update.getCreatedBy().getUserId().getEmail());
		}
		entity = this.superAppDao.save(entity);
	}

	private SuperAppBoundary toBoundary(SuperAppEntity entity) {
		SuperAppBoundary boundary = new SuperAppBoundary();
		boundary.setObjectId(new ObjectId(entity.getName(),entity.getId()));
		if(entity.getAlias() != null)
			boundary.setAlias(entity.getAlias());
		if(entity.getDetails() != null)
			boundary.setDetails(entity.getDetails());
		return boundary;
	}

	private SuperAppEntity toEntity (SuperAppBoundary boundary) {
		SuperAppEntity entity = new SuperAppEntity();
		entity.setId(boundary.getObjectId().getId());
		entity.setName(boundary.getObjectId().getSuperApp());
		if(boundary.getAlias() != null)
		{
			entity.setAlias(boundary.getAlias());
		}else {
			entity.setAlias("default alias: " + boundary.getObjectId().getSuperApp());
		}
		if(boundary.getDetails() != null)
		{
			entity.setDetails(boundary.getDetails());
		}
		return entity;
	}
	
	
	private String convertToEntityString(String start,String end)
	{
		return start +"@@"+end;
	}
	
	
	

}
