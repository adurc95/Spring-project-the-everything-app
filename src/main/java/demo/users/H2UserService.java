package demo.users;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import javax.swing.Spring;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class H2UserService implements UserService {
	private UserDao userDao;
	private UserConverter userConverter;
	private String superApp;
	

	public H2UserService(UserDao userDao,UserConverter userConverter) {
		this.userDao = userDao;
		this.userConverter=userConverter;
	}
	
	@Value("${spring.application.name:JILL}")
	public void setDefaultSuperAppName(String name) {
		System.err.println("**** reading from configuration default first name IN userrrrrrrrr: " + name);
		this.superApp = name;
	}
	
	
	@Override
	@Transactional(readOnly = true)
	public Optional<UserBoundary> getSpecificUser(String superApp,String email) {
		String id = this.userConverter.convertToEntityId(superApp,email);
		Optional<UserEntity> entityOp = this.userDao.findById(id);
		Optional<UserBoundary> boundaryOp = entityOp.map(this.userConverter::toBoundary);
		
		if (boundaryOp.isEmpty()) {
			System.err.println("* no user to return");
		}else {
			System.err.println("* " + boundaryOp.get());
		}
		
		return boundaryOp;
	}

	@Override
	@Transactional(readOnly = true)
	public List<UserBoundary> getAllUsers() {
		List<UserEntity> entities = this.userDao.findAll();
		List<UserBoundary> boundaries = new ArrayList<>();
		for (UserEntity entity : entities) {
			boundaries.add(this.userConverter.toBoundary(entity));
		}
		return boundaries;
	}

	@Override
	@Transactional(readOnly = false)
	public UserBoundary createUser(NewUserBoundary newUserBoundary) {

		UserBoundary userBoundary = this.userConverter.newUserToUser(newUserBoundary,this.superApp);
		UserEntity entity = this.userConverter.toEntity(userBoundary);
		entity = this.userDao.save(entity);
		
		return this.userConverter.toBoundary(entity);
	}

	@Override
	@Transactional(readOnly = false)
	public void deleteAllUsers() {
		this.userDao.deleteAll();
	}

	@Override
	@Transactional(readOnly = false)
	public void updateUser(String superApp,String email, UserBoundary update) {
		String id = this.userConverter.convertToEntityId(superApp,email);
		
		UserEntity entity = this.userDao
				.findById(id)
				.orElseThrow(()->new RuntimeException(
						"************Could not find demo for update by id: " + id));
		
		//ignore id
		//ignore superApp
		
		if(update.getAvatar() != null) {
			entity.setAvatar(update.getAvatar());
		}
		if(update.getRole() != null) {
			entity.setRole(update.getRole());
		}
		if(update.getUserName() != null) {
			entity.setUserName(update.getUserName());
		}
		entity = this.userDao.save(entity);
	}
	
}
