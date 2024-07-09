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
import exception.UnauthorizedException;
import superapp.command.MiniAppCommandBoundary;
import superapp.superappobjects.CreatedBy;
import superapp.superappobjects.ExpandedObjectService;
import superapp.superappobjects.Location;
import superapp.superappobjects.MiniAppSupportObjectService;
import superapp.superappobjects.ObjectBoundary;
import superapp.superappobjects.ObjectConverter;
import superapp.superappobjects.ObjectDao;
import superapp.superappobjects.ObjectEntity;
import superapp.superappobjects.ObjectService;
import superapp.users.EmailValidation;
import superapp.users.MiniAppSupportUserService;
import superapp.users.UserBoundary;
import superapp.users.UserRoleEnum;
import superapp.users.UserService;

@Component("Admin App")
public class ProjectManagementApp implements MiniAppAbstractionWithUpdateSupport {
	private MiniAppSupportUserService userService;
	private MiniAppSupportObjectService objectService;
	static String type = "project";

	public ProjectManagementApp(MiniAppSupportUserService userService, MiniAppSupportObjectService objectService) {
		super();
		this.userService = userService;
		this.objectService = objectService;
	}

	@Override
	public ObjectBoundary addMiniAppObject(MiniAppCommandBoundary input) throws RuntimeException {

		UserBoundary user;
		if (input.getCommandAttributes() == null)
			throw new InputException("No Command attributes provided");

		if (input.getCommandAttributes().get("project name") == null)
			throw new InputException("No project name provided");

		ObjectBoundary newOb = new ObjectBoundary();
		String projectName = input.getCommandAttributes().get("project name").toString();

		if (doesProjectExist(projectName))
			throw new InputException("There's already a project with the name provided -----> " + projectName);

		try {
			user = validateMiniAppUser(input.getInvokedBy().getUserId().getEmail(),
					input.getInvokedBy().getUserId().getSuperapp());
		} catch (RuntimeException e) {
			throw e;
		}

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
			try {
				addMembersToObject(newOb, memberList, projectName);
			} catch (RuntimeException e) {
				throw e;
			}

			memberList.add(newOb.getObjectDetails().get("team leader"));
		} else {
			List<Object> newMemList = new ArrayList<>();
			newMemList.add(newOb.getObjectDetails().get("team leader"));
			newOb.getObjectDetails().put("member list", newMemList.toArray());
		}

		user.setRole(UserRoleEnum.SUPERAPP_USER);
		userService.updateUser(input.getInvokedBy().getUserId().getSuperapp(),
				input.getInvokedBy().getUserId().getEmail(), user);

		newOb = this.objectService.createAnObject(newOb);

		user.setRole(UserRoleEnum.MINIAPP_USER);
		userService.updateUser(input.getInvokedBy().getUserId().getSuperapp(),
				input.getInvokedBy().getUserId().getEmail(), user);
		return newOb;
	}

	@Override
	public List<ObjectBoundary> getAllMiniAppObjects(MiniAppCommandBoundary input, int size, int page)
			throws RuntimeException {
		List<ObjectBoundary> ob = null;
		validateMiniAppUser(input.getInvokedBy().getUserId().getEmail(),
				input.getInvokedBy().getUserId().getSuperapp());

		// check if trim is needed
		String member = "%" + input.getInvokedBy().getUserId().getEmail().trim() + "%";
		ob = objectService.findByTypeAndActiveAndByMemberListContaining(type, true, member);

		return ob;

	}

	public boolean doesProjectExist(String projectName) {
		Optional<ObjectEntity> project = objectService.findByTypeAndProjectNameAndActive(type, projectName, true);

		if (project.isEmpty())
			return false;
		return true;

	}

	public UserBoundary validateMiniAppUser(String email, String superAppName) throws RuntimeException {
		UserBoundary user = null;
		try {
			user = this.userService.getSpecificUserForTransactions(superAppName, email);
		} catch (RuntimeException e) {
			throw new NotFoundException("No user found with the following email ---> " + email);
		}
		/*
		 * if (user == null || user.isEmpty()) throw new
		 * NotFoundException("No user found with the following email: " + email);
		 */

		if (user.getRole().compareTo(UserRoleEnum.MINIAPP_USER) != 0)
			throw new UnauthorizedException(
					"This email doesn't belongs to a Miniapp user ---> " + user.getUserId().getEmail());

		return user;
	}

	public UserBoundary getProjectMemberByEmail(String superAppName, String projectName, String email)
			throws RuntimeException {
		UserBoundary user = null;
		try {
			user = validateMiniAppUser(email, superAppName);
		} catch (RuntimeException e) {
			throw e;
		}

		Optional<ObjectEntity> newOb = objectService.findByTypeAndProjectNameAndActive(type, projectName, true);
		if (newOb.isEmpty())
			throw new NotFoundException("No project found with the name provided");
		else if (newOb.get().getMemberList().contains(email) == false)
			throw new InputException("User provided isn't a member of the project.\nProject Name: " + projectName
					+ "\nUser Email: " + email);
		return user;
	}

	public void addMembersToObject(ObjectBoundary newOb, List<Object> newMemberList, String projectName)
			throws RuntimeException {
		List<Object> currentMemberList = new ArrayList<>();

		for (Object member : newMemberList) {
			if (currentMemberList.contains(member))
				throw new InputException("Member's email: " + (member.toString())
						+ " already exist, please provide an email of another mini app user");
			else
				try {
					validateMiniAppUser(member.toString(), newOb.getCreatedBy().getUserId().getSuperapp());
					currentMemberList.add(member);
				} catch (RuntimeException e) {
					throw e;
				}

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
