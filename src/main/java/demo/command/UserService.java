package demo.command;

import java.util.List;
import java.util.Optional;

public interface UserService {
	public Optional<UserBoundary> getSpecificUser(String id);
	public List<UserBoundary> getAllUsers();
	public UserBoundary createUser (UserBoundary userBoundary);
	public void deleteAllUsers ();
	public void updateUser (String id, UserBoundary update);
}
