package superapp.miniapps.chatapp;

public class ChatMessageBoundary {
	private int projectId;
	private String message;
	private String sentBy;
	
	
	public ChatMessageBoundary() {
		super();
	}

	public ChatMessageBoundary(int projectId, String message) {
		super();
		this.projectId = projectId;
		this.message = message;
	}

	public int getProjectId() {
		return projectId;
	}

	public void setProjectId(int projectId) {
		this.projectId = projectId;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	@Override
	public String toString() {
		return "ChatMessageBoundary [projectId=" + projectId + ", message=" + message + "]";
	}
	
	
	
	
	
	

}
