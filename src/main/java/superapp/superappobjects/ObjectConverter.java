package superapp.superappobjects;

import org.springframework.stereotype.Component;

import superapp.users.UserConverter;
import superapp.users.UserIdBoundary;

@Component
public class ObjectConverter {
	private UserConverter userConverter;
	

	public ObjectConverter(UserConverter userConverter) {
		this.userConverter = userConverter;
	}

	public ObjectBoundary toBoundary(ObjectEntity entity) {
		ObjectBoundary boundary = new ObjectBoundary();
		String objectId[] = entity.getId().split("@@");
		boundary.setObjectId(new ObjectId(objectId[0], objectId[1]));
		boundary.setAlias(entity.getAlias());
		boundary.setType(entity.getType());
		boundary.setDetails(entity.getDetails());
		boundary.setLocation(new Location(entity.getLatitude(),entity.getLongitude()));
		boundary.setActive(entity.getActive());
		boundary.setCreatedAt(entity.getCreatedAt());
		String created[] = entity.getCreatedBy().split("@@");
		boundary.setCreatedBy(new CreatedBy(new UserIdBoundary(created[0], created[1])));

		return boundary;
	}

	public ObjectEntity toEntity(ObjectBoundary boundary) {
		ObjectEntity entity = new ObjectEntity();
		entity.setId(this.userConverter.convertToEntityId(boundary.getObjectId().getSuperApp(), boundary.getObjectId().getId()));
		if (boundary.getAlias() != null) {
			entity.setAlias(boundary.getAlias());
		} else {
			entity.setAlias("defaultAlias:" + boundary.getObjectId().getSuperApp());
		}		
		entity.setCreatedAt(boundary.getCreatedAt());
		if(boundary.getActive() != null)
			entity.setActive(boundary.getActive());
		else
			entity.setActive(false);
		if(boundary.getType() != null)
			entity.setType(boundary.getType());
		else
			entity.setType("dummy");
		if(boundary.getCreatedBy() != null)
			entity.setCreatedBy(this.userConverter.convertToEntityId(boundary.getCreatedBy().getUserid().getSuperApp(), boundary.getCreatedBy().getUserid().getEmail()));
		entity.setLatitude(boundary.getLocation().getLatitude());
		entity.setLongitude(boundary.getLocation().getLongitude());
		entity.setDetails(boundary.getDetails());
		entity.setType(boundary.getType());	
		return entity;
	}
}
