package superapp.users;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import exception.DeprecationException;
import exception.InputException;
import exception.NotFoundException;

@Service
public class RDBUserService implements MiniAppSupportUserService {
	private UserDao userDao;
	private UserConverter userConverter;
	private String superApp;

	public RDBUserService(UserDao userDao, UserConverter userConverter) {
		this.userDao = userDao;
		this.userConverter = userConverter;
	}

	@Value("${spring.application.name:JILL}")
	public void setDefaultSuperAppName(String name) {
		this.superApp = name;
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<UserBoundary> getSpecificUser(String superApp, String email) throws RuntimeException {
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
	@Deprecated
	public List<UserBoundary> getAllUsers() {
		throw new DeprecationException("You should not invoke this method");
	}

	@Override
	@Transactional(readOnly = true)
	public List<UserBoundary> getAllUsers(int size, int page) {
		return this.userDao.findAll(PageRequest.of(page, size, Direction.DESC, "userId")).stream()
				.map(this.userConverter::toBoundary).peek(System.err::println).toList();
	}

	@Override
	@Transactional(readOnly = false)
	public UserBoundary createUser(NewUserBoundary newUserBoundary) {
		System.err.println("* client requested to store newUser: " + newUserBoundary);

		if (newUserBoundary.getEmail() == null)
			throw new InputException(" Unable to create new user ,no email was filled ");
		if (!newUserBoundary.getEmail().equals("admin")) {
			if (EmailValidation.isValidEmail(newUserBoundary.getEmail()) == false) {
				throw new InputException("Incorrect email syntax");
			}
		}

		if (newUserBoundary.getUsername().isEmpty() || newUserBoundary.getUsername() == null)
			throw new InputException(" Unable to create new user ,no userName was filled ");
		if (newUserBoundary.getRole() == null)
			throw new InputException(" No role was filled ");
		if (newUserBoundary.getAvatar().isEmpty() || newUserBoundary.getAvatar() == null)
			throw new InputException(" No avatar was filled ");

		String id = this.userConverter.convertToEntityId(superApp, newUserBoundary.getEmail());
		if (this.userDao.findById(id).isPresent())
			throw new RuntimeException(" This email is already beeing used ");
		UserBoundary userBoundary = new UserBoundary();

		userBoundary.setAvatar(newUserBoundary.getAvatar());
		userBoundary.setRole(newUserBoundary.getRole());
		userBoundary.setUsername(newUserBoundary.getUsername());
		userBoundary.setUserId(new UserIdBoundary(superApp, newUserBoundary.getEmail()));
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
		if (update.getUsername() != null) {
			entity.setUsername(update.getUsername());
		}
		entity = this.userDao.save(entity);
	}

	public UserBoundary getSpecificUserForTransactions(String superApp, String email) throws RuntimeException {
		String id = this.userConverter.convertToEntityId(superApp, email);
		UserEntity entityOp = this.userDao.findById(id)
				.orElseThrow(() -> new NotFoundException("*Could not find user for update by id: " + id));
		UserBoundary boundaryOp = userConverter.toBoundary(entityOp);

		return boundaryOp;
	}

}
