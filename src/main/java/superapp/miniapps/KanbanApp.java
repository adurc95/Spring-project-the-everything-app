package superapp.miniapps;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import exception.InputException;
import exception.UnauthorizedException;
import superapp.command.MiniAppCommandBoundary;
import superapp.superappobjects.CreatedBy;
import superapp.superappobjects.ExpandedObjectService;
import superapp.superappobjects.Location;
import superapp.superappobjects.MiniAppSupportObjectService;
import superapp.superappobjects.ObjectBoundary;
import superapp.superappobjects.ObjectConverter;
import superapp.superappobjects.ObjectDao;
import superapp.users.UserBoundary;
import superapp.users.UserRoleEnum;
import superapp.users.UserService;

@Component("Kanban App")
public class KanbanApp implements MiniAppAbstractionWithUpdateSupport {

	private List<String> category = Arrays.asList("backlog", "to do", "in progress", "done", "archive");

	private MiniAppSupportObjectService objectService;
	private UserService userService;
	private ProjectManagementApp managementService;
	static String type = "kanban";

	public KanbanApp(MiniAppSupportObjectService objectService, ProjectManagementApp managementService,
			UserService userService) {
		this.objectService = objectService;
		this.managementService = managementService;
		this.userService = userService;
	}

	public ObjectBoundary addMiniAppObject(MiniAppCommandBoundary input) {
		if (input.getCommandAttributes() == null)
			throw new InputException("No Command attributes provided");
		if (input.getCommandAttributes().get("project name") == null)
			throw new InputException("No project name provided in command attributes");
		String projectName = input.getCommandAttributes().get("project name").toString();
		UserBoundary user = managementService.getProjectMemberByEmail(input.getInvokedBy().getUserId().getSuperapp(),
				projectName, input.getInvokedBy().getUserId().getEmail());

		if (input.getCommandAttributes().get("status") == null)
			throw new InputException("status not provided in command attributes");

		if (category.contains(input.getCommandAttributes().get("status").toString()) == false)
			throw new InputException(
					"status is case sensitive, these are the options: backlog,to do,in progress,done,archive\n");
		ObjectBoundary newOb = new ObjectBoundary();

		newOb.setObjectDetails(new HashMap<>());
		newOb.getObjectDetails().put("project name", input.getCommandAttributes().get("project name"));
		newOb.getObjectDetails().put("status", input.getCommandAttributes().get("status"));

		if (input.getCommandAttributes().get("description") != null)
			newOb.getObjectDetails().put("description", input.getCommandAttributes().get("description"));
		else
			newOb.getObjectDetails().put("description", "");

		if (input.getCommandAttributes().get("title") != null)
			newOb.getObjectDetails().put("title", input.getCommandAttributes().get("title"));
		else
			newOb.getObjectDetails().put("title", "");

		newOb.setAlias("kanban task");
		newOb.setCreatedBy(new CreatedBy(input.getInvokedBy().getUserId()));
		newOb.setLocation(new Location(0, 0));
		newOb.setType(type);
		newOb.setCreationTimestamp(new Date());
		newOb.setActive(true);

		if (input.getCommandAttributes().get("member list") != null) {
			List<Object> memberList = (List) input.getCommandAttributes().get("member list");
			addMembersToObject(newOb, memberList, projectName);

		} else
			newOb.getObjectDetails().put("member list", "");

		user.setRole(UserRoleEnum.SUPERAPP_USER);
		userService.updateUser(input.getInvokedBy().getUserId().getSuperapp(),
				input.getInvokedBy().getUserId().getEmail(), user);

		newOb = this.objectService.createAnObject(newOb);

		user.setRole(UserRoleEnum.MINIAPP_USER);
		userService.updateUser(input.getInvokedBy().getUserId().getSuperapp(),
				input.getInvokedBy().getUserId().getEmail(), user);
		return newOb;
	}

	public List<ObjectBoundary> getAllMiniAppObjects(MiniAppCommandBoundary input, int size, int page) {
		if (input.getCommandAttributes() == null)
			throw new InputException("No Command attributes provided");

		if (input.getCommandAttributes().get("project name") == null)
			throw new InputException("No project name provided in command attributes");
		String projectName = input.getCommandAttributes().get("project name").toString();

		managementService.getProjectMemberByEmail(input.getInvokedBy().getUserId().getSuperapp(), projectName,
				input.getInvokedBy().getUserId().getEmail());

		return objectService.findAllByTypeAndProjectNameAndActive(type, projectName, true, size, page);

	}

	public ObjectBoundary updateMiniAppObject(MiniAppCommandBoundary input) throws RuntimeException {

		if (input.getCommandAttributes() == null)
			throw new InputException("No Command attributes provided");

		if (input.getCommandAttributes().containsKey("project name"))
			throw new InputException("project name cannot be changed");

		if (input.getCommandAttributes().get("status") != null
				&& category.contains(input.getCommandAttributes().get("status").toString()) == false)
			throw new InputException(
					"status is case sensitive, these are the options: backlog,to do,in progress,done,archive\n");

		if (input.getTargetObject() == null || input.getTargetObject().getObjectId() == null)
			throw new InputException("No object provided in Target Object");

		ObjectBoundary targetObject = null;
		targetObject = objectService.retrieveObjectForUpdateForMiniApps(
				input.getTargetObject().getObjectId().getSuperapp(), input.getTargetObject().getObjectId().getId(),
				input.getInvokedBy().getUserId().getSuperapp(), input.getInvokedBy().getUserId().getEmail());

		if (!targetObject.getActive())
			throw new InputException("cannot update a inactive object");

		UserBoundary user = managementService.getProjectMemberByEmail(input.getInvokedBy().getUserId().getSuperapp(),
				targetObject.getObjectDetails().get("project name").toString(),
				input.getInvokedBy().getUserId().getEmail());

		if (targetObject.getType().compareTo(type) != 0)
			throw new UnauthorizedException("Cannot update objects of another mini app ");

		if (input.getCommandAttributes().get("description") != null)
			targetObject.getObjectDetails().put("description", input.getCommandAttributes().get("description"));
		if (input.getCommandAttributes().get("title") != null)
			targetObject.getObjectDetails().put("title", input.getCommandAttributes().get("title"));
		if (input.getCommandAttributes().get("status") != null)
			targetObject.getObjectDetails().put("status", input.getCommandAttributes().get("status"));

		if (input.getCommandAttributes().get("member list") != null) {

			List<Object> memberList = (List) input.getCommandAttributes().get("member list");

			addMembersToObject(targetObject, memberList,
					targetObject.getObjectDetails().get("project name").toString());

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

	public void addMembersToObject(ObjectBoundary newOb, List<Object> newMemberList, String projectName) {

		List<Object> currentMemberList = new ArrayList<>();

		for (Object member : newMemberList) {
			if (currentMemberList.contains(member))
				throw new InputException("Member's email: " + (member.toString())
						+ " already exist, please provide an email of another mini app user");
			else if (managementService.getProjectMemberByEmail(newOb.getCreatedBy().getUserId().getSuperapp(),
					projectName, member.toString()) != null)
				currentMemberList.add(member);
			else
				throw new InputException("Email provided in one of the members does not belong to any project member");

		}
		for (Object mem : currentMemberList)
			System.err.println(mem.toString());
		newOb.getObjectDetails().put("member list", currentMemberList.toArray());
		List<Object> test = new ArrayList<>(Arrays.asList(newOb.getObjectDetails().get("member list")));
		for (Object mem : test)
			System.err.println(mem.toString());

	}

}
