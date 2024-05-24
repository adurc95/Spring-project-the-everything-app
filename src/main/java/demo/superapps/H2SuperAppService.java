package demo.superapps;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.transaction.annotation.Transactional;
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
		
		return boundaryOp;
	}
	@Value("${Default.SuperApp:SuperApp.Demo}")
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
	public void updateSuperApp(String id, SuperAppBoundary update) {
		//TODO fixed the getById its not the same as in eyal code
		SuperAppEntity entity = this.superAppDao.getById(id);
		
		if(update.getAlias() != null)
			entity.setAlias(update.getAlias());
		if(update.getDetails() != null)
			entity.setDetails(update.getDetails());
		if(update.getCreatedBy() != null)
		{
			if(update.getCreatedBy().getSuperApp() != null)
				entity.setName(update.getCreatedBy().getSuperApp());
			if(update.getCreatedBy().getUserId() != null)
				entity.setId(update.getCreatedBy().getUserId());
		}
		entity = this.superAppDao.save(entity);
	}

	private SuperAppBoundary toBoundary(SuperAppEntity entity) {
		SuperAppBoundary boundary = new SuperAppBoundary();
		boundary.setObjectId(new ObjectID(entity.getName(),entity.getId()));
		boundary.setAlias(entity.getAlias());
		boundary.setDetails(entity.getDetails());
		return boundary;
	}

	private SuperAppEntity toEntity (SuperAppBoundary boundary) {
		SuperAppEntity entity = new SuperAppEntity();
		
		entity.setId(boundary.getObjectId().getId());
		entity.setName(boundary.getObjectId().getSuperApp());
		entity.setAlias(boundary.getAlias());
		entity.setDetails(boundary.getDetails());
		return entity;
	}
	
	
	
	
	
	

}
