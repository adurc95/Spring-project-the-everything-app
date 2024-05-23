package demo.superapps;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.transaction.annotation.Transactional;
public class  H2SuperAppService implements SuperAppService {

	private SuperAppDao superAppDao;
	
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
		demoBoundary.setId(UUID.randomUUID().toString());		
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
		// TODO implement this operation later
		System.err.println("*** not implemented yet***");
		throw new RuntimeException("not implemented yet");
	}

	private SuperAppBoundary toBoundary(SuperAppEntity entity) {
		SuperAppBoundary boundary = new SuperAppBoundary();
		
		boundary.setId(entity.getId());
		boundary.setName(entity.getName());
		boundary.setAlias(entity.getAlias());
		boundary.setDetails(entity.getDetails());
		return boundary;
	}

	private SuperAppEntity toEntity (SuperAppBoundary boundary) {
		SuperAppEntity entity = new SuperAppEntity();
		
		entity.setId(boundary.getId());
		entity.setName(boundary.getName());
		entity.setAlias(boundary.getAlias());
		entity.setDetails(boundary.getDetails());
		return entity;
	}
	
	
	
	
	
	

}
