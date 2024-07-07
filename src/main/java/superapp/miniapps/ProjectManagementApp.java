package superapp.miniapps;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

import org.h2.util.json.JSONArray;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.stereotype.Component;

import exception.InputException;
import exception.NotFoundException;
import exception.unauthorizedException;
import superapp.command.MiniAppCommandBoundary;
import superapp.superappobjects.CreatedBy;
import superapp.superappobjects.ExpandedObjectService;
import superapp.superappobjects.Location;
import superapp.superappobjects.ObjectBoundary;
import superapp.superappobjects.ObjectConverter;
import superapp.superappobjects.ObjectDao;
import superapp.superappobjects.ObjectEntity;
import superapp.superappobjects.ObjectService;
import superapp.users.EmailValidation;
import superapp.users.UserBoundary;
import superapp.users.UserRoleEnum;
import superapp.users.UserService;

@Component("Admin App")
public class ProjectManagementApp implements MiniAppAbstractionWithUpdateSupport {
	private UserService userService;
	private ExpandedObjectService objectService;
	private ObjectDao superAppDao;
	private ObjectConverter objectconverter;
	static String type = "project";

	public ProjectManagementApp(UserService userService, ExpandedObjectService objectService, ObjectDao superAppDao,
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

		newOb.setObjectDetails(new HashMap<>());
		newOb.getObjectDetails().put("project name", input.getCommandAttributes().get("project name"));

		newOb.getObjectDetails().put("team leader", user.getUserId().getEmail());
		newOb.setAlias("project");
		newOb.setCreatedBy(new CreatedBy(input.getInvokedBy().getUserId()));
		newOb.setLocation(new Location(0, 0));
		newOb.setType(type);
		newOb.setCreationTimestamp(new Date());
		newOb.setActive(true);

		if (input.getCommandAttributes().get("member list") != null) {
			List<Object> memberList = (List) input.getCommandAttributes().get("member list");
			addMembersToObject(newOb, memberList, projectName);
			memberList.add(newOb.getObjectDetails().get("team leader"));
		} else {
			List<Object> newMemList = new ArrayList<>();
			newMemList.add(newOb.getObjectDetails().get("team leader"));
			newOb.getObjectDetails().put("member list", newMemList.toArray());
		}

		return this.objectService.createAnObject(newOb);
	}

	@Override
	public List<ObjectBoundary> getAllMiniAppObjects(MiniAppCommandBoundary input, int size, int page) {
		List<ObjectBoundary> ob = null;
		UserBoundary user = validateMiniAppUser(input.getInvokedBy().getUserId().getEmail(),
				input.getInvokedBy().getUserId().getSuperApp());
		
		
		/*
		 * ob = objectService.searchByType(type, size,
		 * user.getUserId().getSuperApp(),user.getUserId().getEmail(),page);
		 */
		String member = "%"+input.getInvokedBy().getUserId().getEmail().trim()+"%";
		ob = superAppDao.findByTypeAndByMemberListContaining(type,member).stream()
				.map(entity -> this.objectconverter.toBoundary(entity)).toList();
		/*
		 * ob = superAppDao.findAllByType(type, PageRequest.of(page, size,
		 * Direction.DESC, "createdAt")).stream() .filter(entity ->
		 * entity.getDetails().containsValue(user.getUserId().getEmail())) .map(entity
		 * -> this.objectconverter.toBoundary(entity)).toList();
		 */
		return ob;

	}

	public boolean doesProjectExist(String projectName) {
		Optional<ObjectEntity> project = superAppDao.findByTypeAndProjectNameAndActive(type, projectName, true);

		if (project.isEmpty())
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

		Optional<ObjectEntity> newOb = superAppDao.findByTypeAndProjectNameAndActive(type, projectName, true);
		if (newOb.isEmpty())
			throw new NotFoundException("No project found with the name provided");
		else if (newOb.get().getMemberList().contains(email) == false)
			throw new InputException("User provided isn't a member of the project.\nProject Name: " + projectName
					+ "\nUser Email: " + email);
		return user;
	}

	public void addMembersToObject(ObjectBoundary newOb, List<Object> newMemberList, String projectName)
			throws InputException {
		List<Object> currentMemberList = new ArrayList<>();

		for (Object member : newMemberList) {
			if (currentMemberList.contains(member))
				throw new InputException("Member's email: " + (member.toString())
						+ " already exist, please provide an email of another mini app user");
			else if (validateMiniAppUser(member.toString(), newOb.getCreatedBy().getUserid().getSuperApp()) != null)
				currentMemberList.add(member);

		}
		if (currentMemberList.contains(newOb.getObjectDetails().get("team leader")) == false)
			currentMemberList.add(newOb.getObjectDetails().get("team leader"));
		newOb.getObjectDetails().put("member list", currentMemberList.toArray());

	}

	@Override
	public ObjectBoundary updateMiniAppObject(MiniAppCommandBoundary input) {
		// TODO Auto-generated method stub
		return null;
	}

}
