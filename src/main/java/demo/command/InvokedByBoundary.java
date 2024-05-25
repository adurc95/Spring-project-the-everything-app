package demo.command;

public class InvokedByBoundary {
	private UserIDBoundary userId;

	public InvokedByBoundary() {
		super();
	}
	public InvokedByBoundary(String superApp, String email) {
		this.userId = new UserId(superApp,email);
	}

	public UserIDBoundary getUserId() {
		return userId;
	}

	public void setUserId(UserIDBoundary userId) {
		this.userId.setSuperApp(userId.getSuperApp());
		this.userId.setEmail(userId.getEmail());
	}
	
}
