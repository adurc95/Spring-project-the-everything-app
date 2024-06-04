package superapp.superappobjects;


import java.util.Date;
import java.util.Map;



public class ObjectBoundary {
	private ObjectId objectId;
	private String alias;
	private String type;
	private Map<String,Double> location;
	private Boolean active;
	private Date createdAt;
	private CreatedBy createdBy;
	private Map<String,Object> details;
	
	public ObjectBoundary() {}
	

	public ObjectId getObjectId() {
		return objectId;
	}

	public void setObjectId(ObjectId objectId) {
		this.objectId = objectId;
	}

	public String getAlias() {
		return alias;
	}

	public void setAlias(String alias) {
		this.alias = alias;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}
	
	public Map<String, Double> getLocation() {
		return location;
	}


	public void setLocation(Map<String, Double> location) {
		this.location = location;
	}


	public CreatedBy getCreatedBy() {
		return createdBy;
	}


	public void setCreatedBy(CreatedBy createdBy) {
		this.createdBy = createdBy;
	}


	public Boolean getActive() {
		return active;
	}

	public void setActive(Boolean active) {
		this.active = active;
	}

	public Date getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(Date createdAt) {
		this.createdAt = createdAt;
	}




	public Map<String, Object> getDetails() {
		return details;
	}

	public void setDetails(Map<String, Object> details) {
		this.details = details;
	}


	@Override
	public String toString() {
		return "ObjectBoundary [objectId=" + objectId + ", alias=" + alias + ", type=" + type + ", location=" + location
				+ ", active=" + active + ", createdAt=" + createdAt + ", createdBy=" + createdBy + ", details="
				+ details + "]";
	}

}






	


	

