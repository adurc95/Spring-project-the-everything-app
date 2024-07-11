package superapp.miniapps;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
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

		if (input.getCommandAttributes() == null)
			throw new InputException("No Command attributes provided");

		if (input.getCommandAttributes().get("project name") == null)
			throw new InputException("No project name provided");

		ObjectBoundary newOb = new ObjectBoundary();
		String projectName = input.getCommandAttributes().get("project name").toString();

		if (doesProjectExist(projectName))
			throw new InputException("There's already a project with the name provided -----> " + projectName);

		UserBoundary user = validateMiniAppUser(input.getInvokedBy().getUserId().getEmail(),
				input.getInvokedBy().getUserId().getSuperapp());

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
			addMembersToObject(newOb, memberList, projectName, false);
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
	public List<ObjectBoundary> getAllMiniAppObjects(MiniAppCommandBoundary input, int size, int page) {
		List<ObjectBoundary> ob = null;

		validateMiniAppUser(input.getInvokedBy().getUserId().getEmail(),
				input.getInvokedBy().getUserId().getSuperapp());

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

	public UserBoundary validateMiniAppUser(String email, String superAppName) {
		UserBoundary user = this.userService.getSpecificUserForTransactions(superAppName, email);

		if (user.getRole().compareTo(UserRoleEnum.MINIAPP_USER) != 0)
			throw new UnauthorizedException(
					"This email doesn't belongs to a Miniapp user ---> " + user.getUserId().getEmail());
		return user;
	}

	public UserBoundary getProjectMemberByEmail(String superAppName, String projectName, String email)
			throws RuntimeException {
		UserBoundary user = validateMiniAppUser(email, superAppName);

		Optional<ObjectEntity> newOb = objectService.findByTypeAndProjectNameAndActive(type, projectName, true);
		if (newOb.isEmpty())
			throw new NotFoundException("No project found with the name provided");
		else if (newOb.get().getMemberList().contains(email) == false)
			throw new InputException("User provided isn't a member of the project.Project Name: " + projectName
					+ "User Email: " + email);
		return user;
	}

	public void addMembersToObject(ObjectBoundary newOb, List<Object> newMemberList, String projectName,
			boolean forUpdate) throws RuntimeException {
		List<Object> currentMemberList = new ArrayList<>();

		for (Object member : newMemberList) {
			if (currentMemberList.contains(member))
				throw new InputException("Member's email: " + (member.toString())
						+ " already exist, please provide an email of another mini app user");
			else {
				validateMiniAppUser(member.toString(), newOb.getCreatedBy().getUserId().getSuperapp());
				currentMemberList.add(member);
			}

		}
		if (forUpdate == false && currentMemberList.contains(newOb.getObjectDetails().get("team leader")) == false)
			currentMemberList.add(newOb.getObjectDetails().get("team leader"));
		newOb.getObjectDetails().put("member list", currentMemberList.toArray());

	}

	@Override
	public ObjectBoundary updateMiniAppObject(MiniAppCommandBoundary input) throws RuntimeException {
		if (input.getCommandAttributes() == null)
			throw new InputException("No Command attributes provided");

		if (input.getCommandAttributes().containsKey("project name"))
			throw new InputException("project name cannot be changed");

		if (input.getTargetObject() == null || input.getTargetObject().getObjectId() == null)
			throw new InputException("No object provided in Target Object");

		ObjectBoundary targetObject = objectService.retrieveObjectForUpdateForMiniApps(
				input.getTargetObject().getObjectId().getSuperapp(), input.getTargetObject().getObjectId().getId(),
				input.getInvokedBy().getUserId().getSuperapp(), input.getInvokedBy().getUserId().getEmail());

		if (!targetObject.getActive())
			throw new InputException("cannot update an inactive object");

		UserBoundary user = getProjectMemberByEmail(input.getInvokedBy().getUserId().getSuperapp(),
				targetObject.getObjectDetails().get("project name").toString(),
				input.getInvokedBy().getUserId().getEmail());

		if (targetObject.getType().compareTo(type) != 0)
			throw new UnauthorizedException("Cannot update objects of another mini app ");

		if (input.getCommandAttributes().get("team leader") != null) {
			if (targetObject.getObjectDetails().get("team leader").toString()
					.compareTo(user.getUserId().getEmail()) != 0)
				throw new UnauthorizedException("Only the team leader can change the team leader of the project");
			else
				targetObject.getObjectDetails().put("team leader", input.getCommandAttributes().get("team leader"));
		}

		if (input.getCommandAttributes().get("member list") != null) {
			if (targetObject.getObjectDetails().get("team leader").toString()
					.compareTo(user.getUserId().getEmail()) != 0)
				throw new UnauthorizedException("Only the team leader can change the member list of the project");
			else {
				List<Object> memberList = (List) input.getCommandAttributes().get("member list");

				String[] array = (String[]) targetObject.getObjectDetails().get("member list");
				List<String> oldMemberList = Arrays.asList(array);

				addMembersToObject(targetObject, memberList,
						targetObject.getObjectDetails().get("project name").toString(), true);
				updateMembersForRelatedObjects(memberList, oldMemberList,
						targetObject.getObjectDetails().get("project name").toString());

			}

		}

		user.setRole(UserRoleEnum.SUPERAPP_USER);
		userService.updateUser(input.getInvokedBy().getUserId().getSuperapp(),
				input.getInvokedBy().getUserId().getEmail(), user);

		objectService.updateAnObject(input.getTargetObject().getObjectId().getSuperapp(),
				input.getTargetObject().getObjectId().getId(), input.getInvokedBy().getUserId().getSuperapp(),
				input.getInvokedBy().getUserId().getEmail(), targetObject);

		user.setRole(UserRoleEnum.MINIAPP_USER);
		userService.updateUser(input.getInvokedBy().getUserId().getSuperapp(),
				input.getInvokedBy().getUserId().getEmail(), user);

		return targetObject;
	}

	public void updateMembersForRelatedObjects(List<Object> memberList, List<String> oldMemberList, String projectName)
			throws RuntimeException {
		ArrayList<String> memberArrayList = new ArrayList<>();
		ArrayList<String> oldMemberArrayList = new ArrayList<>();

		for (Object member : memberList)
			memberArrayList.add(member.toString());

		for (Object member : oldMemberList)
			oldMemberArrayList.add(member.toString());

		Iterator<String> iterator = oldMemberArrayList.iterator();
		while (iterator.hasNext()) {
			String member = iterator.next();
			if (memberArrayList.contains(member)) {
				iterator.remove(); // Use iterator's remove method to avoid ConcurrentModificationException
			}
		}

		objectService.updateMembers(oldMemberArrayList, projectName);

	}

}
