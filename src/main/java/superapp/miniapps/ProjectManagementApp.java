package superapp.miniapps;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.stereotype.Component;

import exception.InputException;
import exception.NotFoundException;
import exception.unauthorizedException;
import superapp.command.MiniAppCommandBoundary;
import superapp.superappobjects.CreatedBy;
import superapp.superappobjects.Location;
import superapp.superappobjects.ObjectBoundary;
import superapp.superappobjects.ObjectConverter;
import superapp.superappobjects.ObjectDao;
import superapp.superappobjects.ObjectService;
import superapp.users.EmailValidation;
import superapp.users.UserBoundary;
import superapp.users.UserRoleEnum;
import superapp.users.UserService;

@Component("Admin App")
public class ProjectManagementApp implements MiniAppAbstractionWithUpdateSupport {
	private UserService userService;
	private ObjectService objectService;
	private ObjectDao superAppDao;
	private ObjectConverter objectconverter;
	static String type = "project";

	public ProjectManagementApp(UserService userService, ObjectService objectService, ObjectDao superAppDao,
			ObjectConverter objectconverter) {
		super();
		this.userService = userService;
		this.objectService = objectService;
		this.superAppDao = superAppDao;
		this.objectconverter = objectconverter;
	}

	@Override
	public ObjectBoundary addMiniAppObject(MiniAppCommandBoundary input) {

		if (input.getCommandAttributes() == null)
			throw new InputException("No Command attributes provided");

		if (input.getCommandAttributes().get("project name") == null)
			throw new InputException("No project name provided");

		ObjectBoundary newOb = new ObjectBoundary();
		String projectName = input.getCommandAttributes().get("project name").toString();

		if (doesProjectExist(projectName))
			throw new InputException("There's already a project with the name provided -----> " + projectName);
		UserBoundary user = validateMiniAppUser(input.getInvokedBy().getUserId().getEmail(),
				input.getInvokedBy().getUserId().getSuperApp());

		newOb.setDetails(new HashMap<>());
		newOb.getDetails().put("project name", input.getCommandAttributes().get("project name"));
		newOb.getDetails().put("num of members", 1);
		newOb.getDetails().put("team leader", user.getUserId().getEmail());
		newOb.setAlias("project");
		newOb.setCreatedBy(new CreatedBy(input.getInvokedBy().getUserId()));
		newOb.setLocation(new Location(0, 0));
		newOb.setType(type);
		newOb.setCreatedAt(new Date());
		newOb.setActive(true);

		int numOfMembers = (int) newOb.getDetails().get("num of members");

		addMembersToObject(newOb, input, numOfMembers, projectName);
		return this.objectService.createAnObject(newOb);
	}

	@Override
	public List<ObjectBoundary> getAllMiniAppObjects(MiniAppCommandBoundary input, int size, int page) {
		List<ObjectBoundary> ob = null;
		UserBoundary user = validateMiniAppUser(input.getInvokedBy().getUserId().getEmail(),
				input.getInvokedBy().getUserId().getSuperApp());

		ob = superAppDao.findAllByType(type, PageRequest.of(page, size, Direction.DESC, "createdAt")).stream()
				.filter(entity -> entity.getDetails().containsValue(user.getUserId().getEmail()))
				.map(entity -> this.objectconverter.toBoundary(entity)).toList();
		return ob;

	}

	public boolean doesProjectExist(String projectName) {
		List<ObjectBoundary> ob = null;
		ob = superAppDao.findAllByType(type, PageRequest.of(0, 10, Direction.DESC, "createdAt")).stream()
				.filter(entity -> entity.getDetails().get("project name").toString().compareTo(projectName) == 0)
				.map(entity -> this.objectconverter.toBoundary(entity)).toList();
		if (ob.isEmpty())
			return false;
		return true;
	}

	public UserBoundary validateMiniAppUser(String email, String superAppName) {
		Optional<UserBoundary> user = this.userService.getSpecificUser(superAppName, email);
		if (user == null)
			throw new NotFoundException("No user found with the following email: " + email);

		if (user.get().getRole().compareTo(UserRoleEnum.MINIAPP_USER) != 0)
			throw new unauthorizedException("Only mini app users can execute mini app commands");

		return user.get();
	}

	public UserBoundary getProjectMemberByEmail(String superAppName, String projectName, String email) {
		UserBoundary user = validateMiniAppUser(email, superAppName);

		List<ObjectBoundary> ob = null;
		ob = superAppDao.findAllByType(type, PageRequest.of(0, 10, Direction.DESC, "createdAt")).stream()
				.filter(entity -> entity.getDetails().get("project name").toString().compareTo(projectName) == 0)
				.map(entity -> this.objectconverter.toBoundary(entity)).toList();
		List<ObjectBoundary> newOb = ob.stream().filter(entity -> entity.getDetails().containsValue(email)).toList();
		if (ob.isEmpty())
			throw new NotFoundException("No project found with the name provided");
		if (newOb.isEmpty())
			throw new InputException("User provided isn't a member of the project.\nProject Name: " + projectName
					+ "\nUser Email: " + email);

		return user;
	}

	public void addMembersToObject(ObjectBoundary newOb, MiniAppCommandBoundary input, int numOfMembers,
			String projectName) {
		while (input.getCommandAttributes().get("member " + (numOfMembers + 1)) != null) {
			if (newOb.getDetails().containsValue(input.getCommandAttributes().get("member " + (numOfMembers + 1))))
				throw new InputException("Member " + (numOfMembers + 1)
						+ " already exist, please provide an email of another mini app user");
			else {
				if (validateMiniAppUser(input.getCommandAttributes().get("member " + (numOfMembers + 1)).toString(),
						input.getInvokedBy().getUserId().getSuperApp()) != null) {
					newOb.getDetails().put("num of members", (++numOfMembers));
					newOb.getDetails().put("member " + (numOfMembers),
							input.getCommandAttributes().get("member " + numOfMembers));
				}

			}
		}
	}

	@Override
	public ObjectBoundary updateMiniAppObject(MiniAppCommandBoundary input) {
		// TODO Auto-generated method stub
		return null;
	}

}
