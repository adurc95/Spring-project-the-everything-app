package demo.superapps;

import org.springframework.stereotype.Component;

@Component
public class ObjectConverter {
	
	public ObjectBoundary toBoundary(ObjectEntity entity) {
		ObjectBoundary boundary = new ObjectBoundary();
		String objectId[] = entity.getId().split("@@");
		boundary.setObjectId(new ObjectId(objectId[0],objectId[1]));
		if(entity.getAlias() != null)
			boundary.setAlias(entity.getAlias());
		if(entity.getDetails() != null)
			boundary.setDetails(entity.getDetails());
		return boundary;
	}

	public ObjectEntity toEntity (ObjectBoundary boundary) {
		ObjectEntity entity = new ObjectEntity();
		entity.setId(convertToEntityString(boundary.getObjectId().getSuperApp(),boundary.getObjectId().getId()));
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
	
	public String[] convertFromEntityString(String entityId)
	{
		String[] str = entityId.split("@@");
		return str;
	}
	public String convertToEntityString(String start,String end)
	{
		return start +"@@"+end;
	}
}
