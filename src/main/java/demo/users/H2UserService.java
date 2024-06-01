package demo.users;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import exception.InputException;
import exception.NotFoundException;

@Service
public class H2UserService implements UserService {
	private UserDao userDao;
	private UserConverter userConverter;
	private String superApp;

	public H2UserService(UserDao userDao, UserConverter userConverter) {
		this.userDao = userDao;
		this.userConverter = userConverter;
	}

	@Value("${spring.application.name:JILL}")
	public void setDefaultSuperAppName(String name) {
		System.err.println("* reading from configuration default SUPERAPP name IN user service: " + name);
		this.superApp = name;
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<UserBoundary> getSpecificUser(String superApp, String email) {
		String id = this.userConverter.convertToEntityId(superApp, email);
		Optional<UserEntity> entityOp = this.userDao.findById(id);
		Optional<UserBoundary> boundaryOp = entityOp.map(this.userConverter::toBoundary);

		if (boundaryOp.isEmpty()) {
			System.err.println("* user not found ");
			throw new NotFoundException("could not find User by id: " + email);
		} else {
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
		System.err.println("* client requested to store newUser: " + newUserBoundary);
		
		if (newUserBoundary.getUserEmail() == null)
			throw new InputException(" Unable to create new user ,no email was filled ");
		if (newUserBoundary.getUserName() == null)
			throw new InputException(" Unable to create new user ,no userName was filled ");
		if (newUserBoundary.getRole() == null)
			throw new InputException(" No role was filled ");
		String id = this.userConverter.convertToEntityId(superApp, newUserBoundary.getUserEmail());
		if(this.userDao.findById(id).isPresent())
			throw new RuntimeException(" This email is already beeing used ");
		UserBoundary userBoundary = new UserBoundary();
		if(newUserBoundary.getAvatar()==null)
			userBoundary.setAvatar("NO_AVATAR");
		else
			userBoundary.setAvatar(newUserBoundary.getAvatar());
		userBoundary.setRole(newUserBoundary.getRole());
		userBoundary.setUserName(newUserBoundary.getUserName());
		userBoundary.setUserId(new UserIdBoundary(superApp, newUserBoundary.getUserEmail()));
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
	public void updateUser(String superApp, String email, UserBoundary update) {
		String id = this.userConverter.convertToEntityId(superApp, email);
		System.out.println(id);
		UserEntity entity = this.userDao.findById(id)
				.orElseThrow(() -> new NotFoundException("*Could not find user for update by id: " + id));

		// ignore id
		// ignore superApp

		if (update.getAvatar() != null) {
			entity.setAvatar(update.getAvatar());
		}
		if (update.getRole() != null) {
			entity.setRole(userConverter.toEntity(update.getRole()));
		}
		if (update.getUserName() != null) {
			entity.setUserName(update.getUserName());
		}
		entity = this.userDao.save(entity);
	}

}
