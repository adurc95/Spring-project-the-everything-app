package superapp.superappobjects;

import java.util.Date;
import java.util.Map;


import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;


@Entity
@Table(name = "ObjectTable")
public class ObjectEntity {
	@Id	private String id;
	@Lob
	@Convert(converter = ConverterMapDetailsAndString.class)
	private Map<String, Object> details;
	private String alias;
	private Date createdAt;
	/*@Lob
	@Convert(converter = ConverterMaplocationAndString.class)
	private Double[] location;*/
	private double latitude;
	private double longitude;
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


	public double getLatitude() {
		return latitude;
	}

	public void setLatitude(double latitude) {
		this.latitude = latitude;
	}

	public double getLongitude() {
		return longitude;
	}

	public void setLongitude(double longitude) {
		this.longitude = longitude;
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
				+ ", latitude=" + latitude + ", longitude=" + longitude + ", active=" + active + ", createdBy="
				+ createdBy + ", type=" + type + "]";
	}








	
	
	
	

}
