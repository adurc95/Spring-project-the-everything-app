package superapp.miniapps;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import org.springframework.stereotype.Component;
import exception.InputException;
import exception.UnauthorizedException;
import superapp.command.MiniAppCommandBoundary;
import superapp.superappobjects.CreatedBy;
import superapp.superappobjects.Location;
import superapp.superappobjects.MiniAppSupportObjectService;
import superapp.superappobjects.ObjectBoundary;
import superapp.users.UserBoundary;
import superapp.users.UserRoleEnum;
import superapp.users.UserService;

@Component("Chat App")
public class ChatApp implements MiniAppAbstraction {
	private UserService userService;
	private MiniAppSupportObjectService objectService;
	private ProjectManagementApp managementService;
	static String type = "chat";

	public ChatApp(UserService userservice, MiniAppSupportObjectService objectservice,
			ProjectManagementApp managementService) {
		this.userService = userservice;
		this.objectService = objectservice;
		this.managementService = managementService;
	}

	
	
	
	
	
	/**
	 * Creates a new chat message object based on the provided command attributes.
	 * Validates input, sets necessary details, and creates the object in the system.
	 * 
	 * @param input The MiniAppCommandBoundary containing command and attributes for creating the object.
	 *              Must not be null; commandAttributes must include "project name".
	 * @return The newly created ObjectBoundary representing the chat message object.
	 * @throws InputException If commandAttributes are null or missing "project name", or if other required attributes are not provided.
	 * @throws NotFoundException If the project specified by "project name" does not exist.
	 * @throws NoPermissionException If the user does not have permission to perform the operation.
	 */
	public ObjectBoundary addMiniAppObject(MiniAppCommandBoundary input) throws RuntimeException {
		if (input.getCommandAttributes() == null)
			throw new InputException("No Command attributes provided");

		if (input.getCommandAttributes().get("project name") == null)
			throw new InputException("No project name provided in the command attributes");

		ObjectBoundary newOb = new ObjectBoundary();
		String projectName = input.getCommandAttributes().get("project name").toString();

		UserBoundary user = managementService.getProjectMemberByEmail(input.getInvokedBy().getUserId().getSuperapp(),
				projectName, input.getInvokedBy().getUserId().getEmail());

		newOb.setObjectDetails(new HashMap<>());
		newOb.getObjectDetails().put("project name", input.getCommandAttributes().get("project name"));
		newOb.getObjectDetails().put("sent by", user.getUsername());

		if (input.getCommandAttributes().get("message") != null)
			newOb.getObjectDetails().put("message", input.getCommandAttributes().get("message"));
		else
			newOb.getObjectDetails().put("message", "");
		newOb.setAlias("chat");
		newOb.setCreatedBy(new CreatedBy(input.getInvokedBy().getUserId()));
		newOb.setLocation(new Location(0, 0));
		newOb.setType(type);
		newOb.setCreationTimestamp(new Date());
		newOb.setActive(true);

		user.setRole(UserRoleEnum.SUPERAPP_USER);
		userService.updateUser(input.getInvokedBy().getUserId().getSuperapp(),
				input.getInvokedBy().getUserId().getEmail(), user);

		newOb = this.objectService.createAnObject(newOb);

		user.setRole(UserRoleEnum.MINIAPP_USER);
		userService.updateUser(input.getInvokedBy().getUserId().getSuperapp(),
				input.getInvokedBy().getUserId().getEmail(), user);

		return newOb;
	}

	
	
	
	
	
	/**
	 * Retrieves a paginated list of active chat message objects related to a specific project
	 * based on the provided command attributes, size, and page.
	 * 
	 * @param input The MiniAppCommandBoundary containing command and attributes for retrieving objects.
	 *              Must not be null; commandAttributes must include "project name".
	 * @param size The maximum number of objects to retrieve per page.
	 * @param page The page number of the results to retrieve.
	 * @return A list of ObjectBoundary representing the active objects related to the specified project.
	 * @throws InputException If commandAttributes are null or missing "project name".
	 * @throws NotFoundException If the project specified by "project name" does not exist.
	 * @throws UnauthorizedException If the user does not have permission to access the project.
	 */
	public List<ObjectBoundary> getAllMiniAppObjects(MiniAppCommandBoundary input, int size, int page)
			throws RuntimeException {
		if (input.getCommandAttributes() == null)
			throw new InputException("No Command attributes provided");

		if (input.getCommandAttributes().get("project name") == null)
			throw new InputException("No project name provided");
		String projectName = input.getCommandAttributes().get("project name").toString();

		managementService.getProjectMemberByEmail(input.getInvokedBy().getUserId().getSuperapp(), projectName,
				input.getInvokedBy().getUserId().getEmail());

		return this.objectService.findAllByTypeAndProjectNameAndActive(type, projectName, true, size, page);

	}

	@Override
	public ObjectBoundary updateMiniAppObject(MiniAppCommandBoundary input) {
		if (input.getCommandAttributes() == null)
			throw new InputException("No Command attributes provided");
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

		if (input.getCommandAttributes().get("active") != null) {
			input.getTargetObject().setObjectId(targetObject.getObjectId());
			targetObject.setActive((boolean) input.getCommandAttributes().get("active"));
		} else {
			if (input.getCommandAttributes().get("message") != null) {
				targetObject.getObjectDetails().put("message", input.getCommandAttributes().get("message"));
			}

		}
		user.setRole(UserRoleEnum.SUPERAPP_USER);
		userService.updateUser(input.getInvokedBy().getUserId().getSuperapp(),
				input.getInvokedBy().getUserId().getEmail(), user);

		targetObject = objectService.updateAnObject(targetObject.getObjectId().getSuperapp(),
				targetObject.getObjectId().getId(), input.getInvokedBy().getUserId().getSuperapp(),
				input.getInvokedBy().getUserId().getEmail(), targetObject);

		user.setRole(UserRoleEnum.MINIAPP_USER);
		userService.updateUser(input.getInvokedBy().getUserId().getSuperapp(),
				input.getInvokedBy().getUserId().getEmail(), user);

		return targetObject;

	}

}
