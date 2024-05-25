package demo.users;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class UserConverter {
	public UserBoundary newUserToUser(NewUserBoundary newUser , String superApp) {
		UserBoundary user = new UserBoundary();
		user.setAvatar(newUser.getAvatar());
		user.setRole(newUser.getRole());
		user.setUserName(newUser.getUserName());
		user.setUserId(new UserIdBoundary(superApp,newUser.getUserEmail()));
		return user;
	}
	
	public UserBoundary toBoundary(UserEntity entity) {
		UserBoundary boundary = new UserBoundary();
		
		boundary.setUserId(new UserIdBoundary(entity.getSuperApp(),entity.getEmail()));
		boundary.setRole(entity.getRole());
		boundary.setUserName(entity.getUserName());
		boundary.setAvatar(entity.getAvatar());

		return boundary;
	}
	
	public UserEntity toEntity(UserBoundary boundary) {
		UserEntity entity = new UserEntity();
		
		entity.setSuperApp(boundary.getUserId().getSuperApp());
		entity.setEmail(boundary.getUserId().getEmail());
		entity.setUserName(boundary.getUserName());
		entity.setAvatar(boundary.getAvatar());
		entity.setRole(boundary.getRole());
		
		return entity;
	}

}
