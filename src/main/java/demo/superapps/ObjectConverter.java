package demo.superapps;

import org.springframework.stereotype.Component;

import demo.users.UserIdBoundary;

@Component
public class ObjectConverter {

	public ObjectBoundary toBoundary(ObjectEntity entity) {
		ObjectBoundary boundary = new ObjectBoundary();
		String objectId[] = entity.getId().split("@@");
		boundary.setObjectId(new ObjectId(objectId[0], objectId[1]));
		boundary.setAlias(entity.getAlias());
		// boundary.setDetails(entity.getDetails());
		boundary.setActive(entity.getActive());
		boundary.setCreatedAt(entity.getCreatedAt());
		String created[] = entity.getCreatedBy().split("@@");
		boundary.setCreatedBy(new CreatedBy(new UserIdBoundary(created[0], created[1])));

		return boundary;
	}

	public ObjectEntity toEntity(ObjectBoundary boundary) {
		ObjectEntity entity = new ObjectEntity();
		entity.setId(convertToEntityString(boundary.getObjectId().getSuperApp(), boundary.getObjectId().getId()));
		if (boundary.getAlias() != null) {
			entity.setAlias(boundary.getAlias());
		} else {
			entity.setAlias("default alias: " + boundary.getObjectId().getSuperApp());
		}
		//TODO add the details and location maps
		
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
			entity.setCreatedBy(convertToEntityString(boundary.getCreatedBy().getUserid().getSuperApp(), boundary.getCreatedBy().getUserid().getEmail()));
		
		return entity;
	}

	public String[] convertFromEntityString(String entityId) {
		String[] str = entityId.split("@@");
		return str;
	}

	public String convertToEntityString(String start, String end) {
		return start + "@@" + end;
	}
}
