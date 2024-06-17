package superapp.users;

public class NewUserBoundary {
	private String email;
	private UserRoleEnum role;
	private String username;
	private String avatar;

	public NewUserBoundary() {

	}

	public String getUserEmail() {
		return email;
	}

	public void setUserEmail(String email) {
		this.email = email;
	}

	public UserRoleEnum getRole() {
		return role;
	}

	public void setRole(UserRoleEnum role) {
		this.role = role;
	}

	public String getUserName() {
		return username;
	}

	public void setUserName(String userName) {
		this.username = userName;
	}

	public String getAvatar() {
		return avatar;
	}

	public void setAvatar(String avatar) {
		this.avatar = avatar;
	}

	@Override
	public String toString() {
		return "UserBoundary [userEmail=" + email + ", role=" + role + ", userName=" + username + ", avatar=" + avatar
				+ "]";
	}
}
