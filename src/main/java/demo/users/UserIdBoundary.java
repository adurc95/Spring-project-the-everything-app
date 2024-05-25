package demo.users;

public class UserIdBoundary {
	private String superApp;
	private String email;
	
	public UserIdBoundary() {
	}
	
	public UserIdBoundary(String superApp, String email) {
		this.superApp = superApp;
		this.email = email;
	}

	public String getSuperApp() {
		return superApp;
	}
	
	public void setSuperApp(String superApp) {
		this.superApp = superApp;
	}
	
	public String getEmail() {
		return email;
	}
	
	public void setEmail(String email) {
		this.email = email;
	}
	
	@Override
	public String toString() {
		return "UserIdBoundary [superApp=" + superApp + ", email=" + email + "]";
	}
	
}
