package superapp.users;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "USER_TBL")
public class UserEntity {
	@Id
	private String userId;
	@Enumerated(EnumType.STRING)
	private UserRoleEnumInDB role;
	private String username;
	private String avatar;

	public UserEntity() {

	}

	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public UserRoleEnumInDB getRole() {
		return role;
	}

	public void setRole(UserRoleEnumInDB userRoleEnum) {
		this.role = userRoleEnum;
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
		return "UserEntity [userId=" + userId + ", role=" + role + ", userName=" + username + ", avatar=" + avatar
				+ "]";
	}
}
