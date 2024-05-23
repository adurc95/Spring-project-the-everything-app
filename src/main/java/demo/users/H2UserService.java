package demo.users;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import javax.swing.Spring;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class H2UserService implements UserService {
	private UserDao userDao;
	private int forCommite;

	public H2UserService(UserDao userDao) {
		this.userDao = userDao;
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<UserBoundary> getSpecificUser(String id) {
		Optional<UserEntity> entityOp = this.userDao.findById(id);
		Optional<UserBoundary> boundaryOp = entityOp.map(this::toBoundary);
		
		return boundaryOp;
	}

	@Override
	@Transactional(readOnly = true)
	public List<UserBoundary> getAllUsers() {
		List<UserEntity> entities = this.userDao.findAll();
		List<UserBoundary> boundaries = new ArrayList<>();
		for (UserEntity entity : entities) {
			boundaries.add(this.toBoundary(entity));
		}
		return boundaries;
	}

	@Override
	@Transactional(readOnly = false)
	public UserBoundary createUser(UserBoundary userBoundary) {
		userBoundary.setUserId(userBoundary.getUserId());
		
		
		//TODO check how to edit user id
		
		
		UserEntity entity = this.toEntity(userBoundary);
		entity = this.userDao.save(entity);
		
		return this.toBoundary(entity);
	}

	@Override
	@Transactional(readOnly = false)
	public void deleteAllUsers() {
		this.userDao.deleteAll();
	}

	@Override
	@Transactional(readOnly = false)
	public void updateUser(String id, UserBoundary update) {
		// TODO implement this operation later
				System.err.println("*** not implemented yet");
				throw new RuntimeException("not implemented yet");
		
	}

	private UserBoundary toBoundary(UserEntity entity) {
		UserBoundary boundary = new UserBoundary();
		
		boundary.setEmail(entity.getEmail());
		boundary.setSuperApp(entity.getSuperApp());
		
		boundary.setUserName(entity.getUserName());
		boundary.setAvatar(entity.getAvatar());
		boundary.setRole(entity.getRole());
		
		return boundary;
	}

	private UserEntity toEntity(UserBoundary boundary) {
		UserEntity entity = new UserEntity();
		
		entity.setEmail(boundary.getEmail());
		entity.setSuperApp(boundary.getSuperApp());
		entity.setUserName(boundary.getUserName());
		entity.setAvatar(boundary.getAvatar());
		entity.setRole(boundary.getRole());
		
		return entity;
	}
	
}
