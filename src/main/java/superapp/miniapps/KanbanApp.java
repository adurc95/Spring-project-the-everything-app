package superapp.miniapps;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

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
import superapp.users.EmailValidation;
import superapp.users.UserBoundary;
import superapp.users.UserRoleEnum;
import superapp.users.UserService;

@Component("Kanban App")
public class KanbanApp implements MiniAppAbstractionWithUpdateSupport {

	private List<String> category = Arrays.asList("backlog", "to do", "in progress", "done", "archive");

	private UserService userService;
	private ExpandedObjectService objectService;
	private ObjectDao superAppDao;
	private ObjectConverter objectconverter;
	private ProjectManagementApp managementService;
	static String type = "kanban";

	public KanbanApp(UserService userService, ExpandedObjectService objectService, ObjectDao superAppDao,
			ObjectConverter objectconverter, ProjectManagementApp managementService) {
		this.userService = userService;
		this.objectService = objectService;
		this.superAppDao = superAppDao;
		this.objectconverter = objectconverter;
		this.managementService = managementService;
	}

	@Override
	@Transactional(readOnly = false)
	public ObjectBoundary addMiniAppObject(MiniAppCommandBoundary input) {
		UserBoundary user = managementService.validateMiniAppUser(input.getInvokedBy().getUserId().getEmail(),
				input.getInvokedBy().getUserId().getSuperApp());

		if (input.getCommandAttributes().get("project name") == null)
			throw new InputException("No project name provided");

		if (input.getCommandAttributes().get("status") == null)
			throw new InputException("Status not provided");

		if (category.contains(input.getCommandAttributes().get("status").toString()) == false)
			throw new InputException(
					"status is case sensitive, these are the options: backlog,to do,in progress,done,archive\n");
		ObjectBoundary newOb = new ObjectBoundary();
		String projectName = input.getCommandAttributes().get("project name").toString();

		List<ObjectBoundary> project = managementService.getAllMiniAppObjects(input, 10, 0);
		if (project.isEmpty())
			throw new InputException("No project found with the name provided -----> " + projectName);
		if (project.getFirst().getDetails().containsValue(user.getUserId().getEmail()) == false)
			throw new InputException("User provided isn't a member of the project.\nProject Name: " + projectName
					+ "\nUser Email: " + user.getUserId().getEmail());

		newOb.setDetails(new HashMap<>());
		newOb.getDetails().put("project name", input.getCommandAttributes().get("project name"));
		newOb.getDetails().put("status", input.getCommandAttributes().get("status"));

		if (input.getCommandAttributes().get("description") != null)
			newOb.getDetails().put("description", input.getCommandAttributes().get("description"));
		else
			newOb.getDetails().put("description", "");

		if (input.getCommandAttributes().get("title") != null)
			newOb.getDetails().put("description", input.getCommandAttributes().get("title"));
		else
			newOb.getDetails().put("title", "");

		newOb.getDetails().put("num of members", 1);
		int numOfMembers = (int) newOb.getDetails().get("num of members");

		newOb.getDetails().put("member " + numOfMembers, user.getUserId().getEmail());

		addMembersToObject(newOb, input, numOfMembers, projectName);

		newOb.setAlias("kanban task");
		newOb.setCreatedBy(new CreatedBy(input.getInvokedBy().getUserId()));
		newOb.setLocation(new Location(0, 0));
		newOb.setType(type);
		newOb.setCreatedAt(new Date());
		newOb.setActive(true);
		return this.objectService.createAnObject(newOb);
	}

	@Override
	@Transactional(readOnly = true)
	public List<ObjectBoundary> getAllMiniAppObjects(MiniAppCommandBoundary input, int size, int page) {
		UserBoundary user = managementService.validateMiniAppUser(input.getInvokedBy().getUserId().getEmail(),
				input.getInvokedBy().getUserId().getSuperApp());

		if (input.getCommandAttributes().get("project name") == null)
			throw new InputException("No project name provided");
		String projectName = input.getCommandAttributes().get("project name").toString();

		List<ObjectBoundary> project = managementService.getAllMiniAppObjects(input, size, page);
		if (project == null || project.isEmpty())
			throw new InputException("No project found with the name provided -----> " + projectName);
		
		if(validateUserEmail(projectName, input.getInvokedBy().getUserId().getEmail()) ==false)
			throw new unauthorizedException("Cannot Update tasks of a project you're not a part of");


		if (user.getRole().compareTo(UserRoleEnum.MINIAPP_USER) == 0)
			return this.superAppDao
					.findAllByType(type, PageRequest.of(page, Integer.MAX_VALUE, Direction.DESC, "createdAt")).stream()
					.filter(entity -> entity.getActive() == true)
					.filter(entity -> entity.getDetails().get("project name") != null)
					.filter(entity -> entity.getDetails().get("project name").toString().compareTo(projectName) == 0)
					.map(entity -> this.objectconverter.toBoundary(entity)).toList();

		return this.superAppDao
				.findAllByType(type, PageRequest.of(page, Integer.MAX_VALUE, Direction.DESC, "createdAt")).stream()
				.filter(entity -> entity.getDetails().get("project name").toString().compareTo(projectName) == 0)
				.map(entity -> this.objectconverter.toBoundary(entity)).toList().reversed();
	}

	@Transactional(readOnly = false)
	public ObjectBoundary updateMiniAppObject(MiniAppCommandBoundary input) {
		managementService.validateMiniAppUser(input.getInvokedBy().getUserId().getEmail(),
				input.getInvokedBy().getUserId().getSuperApp());
		
		

		if (input.getCommandAttributes().containsKey("project name"))
			throw new InputException("project name cannot be changed");

		if (input.getCommandAttributes().get("status") != null
				&& category.contains(input.getCommandAttributes().get("status").toString()) == false)
			throw new InputException(
					"status is case sensitive, these are the options: backlog,to do,in progress,done,archive\n");

		if (input.getTargetObject() == null || input.getTargetObject().getObjectId() == null)
			throw new InputException("No object provided in Target Object");
		ObjectBoundary targetObject = objectService.retrieveObject(input.getTargetObject().getObjectId().getSuperApp(),
				input.getTargetObject().getObjectId().getId(), input.getInvokedBy().getUserId().getSuperApp(),
				input.getInvokedBy().getUserId().getEmail()).get();
		
		if(validateUserEmail(targetObject.getDetails().get("project name").toString(), input.getInvokedBy().getUserId().getEmail()) ==false)
			throw new unauthorizedException("Cannot Update tasks of a project you're not a part of");

		if (targetObject.getType().compareTo(type) != 0)
			throw new unauthorizedException("Cannot update objects of another mini app ");

		if (targetObject.getDetails().containsValue(input.getInvokedBy().getUserId().getEmail()) == false)
			throw new unauthorizedException("Cannot update a task of a project you're not part of");

		int numOfmembers = (int) targetObject.getDetails().get("num of members");

		if (input.getCommandAttributes().get("description") != null)
			targetObject.getDetails().put("description", input.getCommandAttributes().get("description"));
		if (input.getCommandAttributes().get("title") != null)
			targetObject.getDetails().put("title", input.getCommandAttributes().get("title"));
		if (input.getCommandAttributes().get("status") != null)
			targetObject.getDetails().put("status", input.getCommandAttributes().get("status"));
		if (input.getCommandAttributes().containsKey("num of members")) {
			targetObject.getDetails().put("num of members", input.getCommandAttributes().get("num of members"));

			for (int i = 1; i <= numOfmembers; i++)
				targetObject.getDetails().remove("member " + i);
			addMembersToObject(targetObject, input, 0, targetObject.getDetails().get("project name").toString());

		}
		objectService.updateAnObject(input.getTargetObject().getObjectId().getSuperApp(),
				input.getTargetObject().getObjectId().getId(), input.getInvokedBy().getUserId().getSuperApp(),
				input.getInvokedBy().getUserId().getEmail(), targetObject);
		return targetObject;
	}


	public boolean validateUserEmail( String projectName,String email) {
		if (EmailValidation.isValidEmail(email) == false)
			return false;
		List<ObjectBoundary> ob = null;

		ob = superAppDao.findAllByType("project", PageRequest.of(0, 1, Direction.DESC, "createdAt")).stream()
				.filter(entity -> entity.getDetails().get("project name").toString().compareTo(projectName) == 0)
				.filter(entity -> entity.getDetails().containsValue(email))
				.map(entity -> this.objectconverter.toBoundary(entity)).toList();
		if (ob.isEmpty())
			return false;

		return true;
	}


	public void addMembersToObject(ObjectBoundary newOb, MiniAppCommandBoundary input, int numOfCurrentMembers,
			String projectName) {

		while (input.getCommandAttributes().get("member " + (numOfCurrentMembers + 1)) != null) {
			if (newOb.getDetails()
					.containsValue(input.getCommandAttributes().get("member " + (numOfCurrentMembers + 1))))
				throw new InputException("Member already exist, please provide an email of another project member");
			else {
				if (validateUserEmail(projectName,
						input.getCommandAttributes().get("member " + (numOfCurrentMembers + 1)).toString())) {
					newOb.getDetails().put("num of members", (++numOfCurrentMembers));
					newOb.getDetails().put("member " + (numOfCurrentMembers),
							input.getCommandAttributes().get("member " + numOfCurrentMembers));
				} else
					throw new InputException(
							"Email provided in one of the members does not belong to any project member");
			}

		}
	}

}
