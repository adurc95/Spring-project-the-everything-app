package demo;

import java.util.Date;
import java.util.Map;

public class CommandBoundary {
	private String id;
	private String message;
	private Date messageTimestamp;
	private Integer counter;
	private Map<String, Object> details;
	
	public CommandBoundary() {
	}

	public CommandBoundary(String message) {
		this.message = message;
	}

	public String getId() {
		return id;
	}
	
	public void setId(String id) {
		this.id = id;
	}
	
	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public Date getMessageTimestamp() {
		return messageTimestamp;
	}

	public void setMessageTimestamp(Date messageTimestamp) {
		this.messageTimestamp = messageTimestamp;
	}

	
	public Integer getCounter() {
		return counter;
	}

	public void setCounter(Integer counter) {
		this.counter = counter;
	}
	public void setDetails(Map<String, Object> details) {
		this.details = details;
	}
	public Map<String, Object> getDetails() {
		return details;
	}

	@Override
	public String toString() {
		return "DemoBoundary [id=" + id + ", message=" + message + ", messageTimestamp=" + messageTimestamp
				+ ", counter=" + counter + ", details=" + details + "]";
	}


	
}
