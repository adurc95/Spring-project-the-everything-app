package superapp.miniapps;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import exception.InputException;
import exception.NotFoundException;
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

	@Override
	@Transactional(readOnly = false)
	public ObjectBoundary addMiniAppObject(MiniAppCommandBoundary input)  throws RuntimeException {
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

	@Override
	@Transactional(readOnly = true)
	public List<ObjectBoundary> getAllMiniAppObjects(MiniAppCommandBoundary input, int size, int page)  throws RuntimeException {
		if (input.getCommandAttributes() == null)
			throw new InputException("No Command attributes provided");

		if (input.getCommandAttributes().get("project name") == null)
			throw new InputException("No project name provided");
		String projectName = input.getCommandAttributes().get("project name").toString();

		UserBoundary user = managementService.getProjectMemberByEmail(input.getInvokedBy().getUserId().getSuperapp(),
				input.getInvokedBy().getUserId().getEmail(), projectName);

		if (user == null)
			throw new NotFoundException(
					"didnt find a  user with following email: " + input.getInvokedBy().getUserId().getEmail());

		if (user.getRole().compareTo(UserRoleEnum.MINIAPP_USER) != 0)
			throw new UnauthorizedException("Only mini app users can execute mini app commands");

		return this.objectService.findAllByTypeAndProjectNameAndActive(type, projectName, true, size, page);

	}

}
