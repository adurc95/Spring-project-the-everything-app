package demo.superapps;

import java.util.Date;
import java.util.Map;


import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
//TODO add the rest of attributes from boundary

@Entity
@Table(name = "SuperAppTable")
public class ObjectEntity {
	@Id	private String id;
	@Lob
	@Convert(converter = ConverterMapDetailsAndString.class)
	private Map<String, Object> details;
	private String alias;
	private Date createdAt;
	@Lob
	@Convert(converter = ConverterMaplocationAndString.class)
	private Map<String,Double> location;
	private boolean active;
	private String createdBy;
	private String type;
	public ObjectEntity() {
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}


	public Map<String, Object> getDetails() {
		return details;
	}

	public void setDetails(Map<String, Object> details) {
		this.details = details;
	}

	public String getAlias() {
		return alias;
	}

	public void setAlias(String alias) {
		this.alias = alias;
	}

	public Map<String, Double> getLocation() {
		return location;
	}

	public void setLocation(Map<String, Double> location) {
		this.location = location;
	}

	public String getCreatedBy() {
		return createdBy;
	}

	public void setCreatedBy(String createdBy) {
		this.createdBy = createdBy;
	}

	public Date getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(Date createdAt) {
		this.createdAt = createdAt;
	}

	public boolean getActive() {
		return active;
	}

	public void setActive(boolean active) {
		this.active = active;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	@Override
	public String toString() {
		return "ObjectEntity [id=" + id + ", details=" + details + ", alias=" + alias + ", createdAt=" + createdAt
				+ ", location=" + location + ", active=" + active + ", createdBy=" + createdBy + ", type=" + type + "]";
	}






	
	
	
	

}
