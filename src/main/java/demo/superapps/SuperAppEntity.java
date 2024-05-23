package demo.superapps;

import java.util.Map;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "SuperAppTable")
public class SuperAppEntity {
@Id	private String id;
	private String name;
	private Map<String,Object> details;
	private String alias;
	
public SuperAppEntity() {}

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

@Override
public String toString() {
	return "SuperAppEntity [id=" + id + ", name=" + name + ", details=" + details + ", alias=" + alias + "]";
}



}
