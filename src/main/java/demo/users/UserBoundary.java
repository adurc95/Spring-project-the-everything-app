package demo.users;

public class UserBoundary {
	private String superApp;
	private String email;
	private String userId = superApp+"@@"+email;
	private String role;
	private String userName;
	private String avatar;
	
	public UserBoundary() {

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



	public String getUserId() {
		return userId;
	}



	public void setUserId(String userId) {
		this.userId = userId;
	}



	public String getRole() {
		return role;
	}
	
	public void setRole(String role) {
		this.role = role;
	}
	
	public String getUserName() {
		return userName;
	}
	
	public void setUserName(String userName) {
		this.userName = userName;
	}
	
	public String getAvatar() {
		return avatar;
	}
	public void setAvatar(String avatar) {
		this.avatar = avatar;
	}



	@Override
	public String toString() {
		return "UserBoundary [userId=" + userId + ", role=" + role + ", userName=" + userName + ", avatar=" + avatar
				+ "]";
	}
	
	
	
	
	


	
}
