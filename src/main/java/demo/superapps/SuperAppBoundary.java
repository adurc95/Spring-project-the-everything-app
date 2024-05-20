package demo.superapps;

import java.sql.Date;
import java.util.Map;

public class SuperAppBoundary {
	private String id;
	private String name;
	private String alias;
	private String type;
	private String loc;
	private Boolean active;
	private Date createdAt;
	private String createdBy;
	private Map<String,Object> details;
	
	public SuperAppBoundary() {}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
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

	public String getLoc() {
		return loc;
	}

	public void setLoc(String loc) {
		this.loc = loc;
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

	public String getCreatedBy() {
		return createdBy;
	}

	public void setCreatedBy(String createdBy) {
		this.createdBy = createdBy;
	}

	public Map<String, Object> getDetails() {
		return details;
	}

	public void setDetails(Map<String, Object> details) {
		this.details = details;
	}

	@Override
	public String toString() {
		return "SuperAppBoundary [id=" + id + ", name=" + name + ", alias=" + alias + ", type=" + type + ", loc=" + loc
				+ ", active=" + active + ", createdAt=" + createdAt + ", createdBy=" + createdBy + ", details="
				+ details + "]";
	}

	


	
}
