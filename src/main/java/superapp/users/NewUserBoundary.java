package superapp.users;

public class NewUserBoundary {
	private String email;
	private UserRoleEnum role;
	private String userName;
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
		return "UserBoundary [userEmail=" + email + ", role=" + role + ", userName=" + userName + ", avatar=" + avatar
				+ "]";
	}
}
