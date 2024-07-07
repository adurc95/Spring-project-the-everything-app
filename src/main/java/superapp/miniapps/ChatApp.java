package superapp.miniapps;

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
import superapp.superappobjects.Location;
import superapp.superappobjects.ObjectBoundary;
import superapp.superappobjects.ObjectConverter;
import superapp.superappobjects.ObjectDao;
import superapp.superappobjects.ObjectService;
import superapp.users.UserBoundary;
import superapp.users.UserRoleEnum;
import superapp.users.UserService;

@Component("Chat App")
public class ChatApp implements MiniAppAbstraction {
	private UserService userService;
	private ObjectService objectService;
	private ObjectDao superAppDao;
	private ObjectConverter objectconverter;
	private ProjectManagementApp managementService;
	static String type = "chat";

	public ChatApp(UserService userservice, ObjectService objectservice, ObjectDao superAppDao,
			ObjectConverter objectconverter, ProjectManagementApp managementService) {
		this.userService = userservice;
		this.objectService = objectservice;
		this.superAppDao = superAppDao;
		this.objectconverter = objectconverter;
		this.managementService = managementService;
	}

	@Override
	@Transactional(readOnly = false)
	public ObjectBoundary addMiniAppObject(MiniAppCommandBoundary input) {
		if (input.getCommandAttributes() == null)
			throw new InputException("No Command attributes provided");

		if (input.getCommandAttributes().get("project name") == null)
			throw new InputException("No project name provided in the command attributes");

		ObjectBoundary newOb = new ObjectBoundary();
		String projectName = input.getCommandAttributes().get("project name").toString();

		UserBoundary user = managementService.getProjectMemberByEmail(input.getInvokedBy().getUserId().getSuperApp(),
				projectName, input.getInvokedBy().getUserId().getEmail());

		newOb.setObjectDetails(new HashMap<>());
		newOb.getObjectDetails().put("project name", input.getCommandAttributes().get("project name"));
		newOb.getObjectDetails().put("sent by", user.getUserName());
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
		return this.objectService.createAnObject(newOb);
	}

	@Override
	@Transactional(readOnly = true)
	public List<ObjectBoundary> getAllMiniAppObjects(MiniAppCommandBoundary input, int size, int page) {
		if (input.getCommandAttributes() == null)
			throw new InputException("No Command attributes provided");

		if (input.getCommandAttributes().get("project name") == null)
			throw new InputException("No project name provided");
		String projectName = input.getCommandAttributes().get("project name").toString();

		Optional<UserBoundary> user = this.userService.getSpecificUser(input.getInvokedBy().getUserId().getSuperApp(),
				input.getInvokedBy().getUserId().getEmail());
		if (user == null)
			throw new NotFoundException(
					"didnt find a  user with following email: " + input.getInvokedBy().getUserId().getEmail());

		if (user.get().getRole().compareTo(UserRoleEnum.MINIAPP_USER) != 0)
			throw new unauthorizedException("Only mini app users can execute mini app commands");

		return this.superAppDao
				.findAllByTypeAndProjectNameAndActive(type, projectName, true,
						PageRequest.of(page, size, Direction.DESC, "createdAt"))
				.stream().map(entity -> this.objectconverter.toBoundary(entity)).toList().reversed();

	}

}
