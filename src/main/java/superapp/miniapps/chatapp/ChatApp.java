package superapp.miniapps.chatapp;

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
import superapp.miniapps.MiniAppAbstraction;
import superapp.miniapps.administrationapp.ProjectManagementApp;
import superapp.superappobjects.CreatedBy;
import superapp.superappobjects.Location;
import superapp.superappobjects.ObjectBoundary;
import superapp.superappobjects.ObjectConverter;
import superapp.superappobjects.ObjectDao;
import superapp.superappobjects.ObjectService;
import superapp.users.UserBoundary;
import superapp.users.UserRoleEnum;
import superapp.users.UserService;

@Component("chat")
public class ChatApp implements MiniAppAbstraction {
	private UserService userService;
	private ObjectService objectService;
	private ObjectDao superAppDao;
	private ObjectConverter objectconverter;
	private ProjectManagementApp managementService;
	static String type = "chat message";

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

		if (input.getCommandAttributes().get("project name") == null)
			throw new InputException("No project name provided");

		ObjectBoundary newOb = new ObjectBoundary();
		String projectName = input.getCommandAttributes().get("project name").toString();

		Optional<UserBoundary> user = this.userService.getSpecificUser(input.getInvokedBy().getUserId().getSuperApp(),
				input.getInvokedBy().getUserId().getEmail());

		if (user == null)
			throw new NotFoundException("didnt find the user: " + input.getInvokedBy().getUserId().getEmail());
		
		if(user.get().getRole().compareTo(UserRoleEnum.MINIAPP_USER)!=0)
        	throw new unauthorizedException("Only mini app users can execute mini app commands");

		List<ObjectBoundary> project = managementService.getAllMiniAppObjects(input, 10, 0);
		if (project.isEmpty())
			throw new InputException("No project found with the name provided -----> " + projectName);
		if (project.getFirst().getDetails().containsValue(user.get().getUserId().getEmail()) == false)
			throw new InputException("User provided isn't a member of the project.\nProject Name: " + projectName
					+ "\nUser Email: " + user.get().getUserId().getEmail());
		newOb.setDetails(new HashMap<>());
		newOb.getDetails().put("project name", input.getCommandAttributes().get("project name"));
		newOb.getDetails().put("sent by", user.get().getUserName());
		newOb.getDetails().put("message", input.getCommandAttributes().get("message"));
		newOb.setAlias("chat");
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
		if (input.getCommandAttributes().get("project name") == null)
			throw new InputException("No project name provided");
		String projectName = input.getCommandAttributes().get("project name").toString();

		Optional<UserBoundary> user = this.userService.getSpecificUser(input.getInvokedBy().getUserId().getSuperApp(),
				input.getInvokedBy().getUserId().getEmail());
		if (user == null)
			throw new NotFoundException(
					"didnt find a  user with following email: " + input.getInvokedBy().getUserId().getEmail());

		if(user.get().getRole().compareTo(UserRoleEnum.MINIAPP_USER)!=0)
        	throw new unauthorizedException("Only mini app users can execute mini app commands");
	
		List<ObjectBoundary> project = managementService.getAllMiniAppObjects(input, size, page);
		if (project == null || project.isEmpty())
			throw new InputException("No project found with the name provided -----> " + projectName);

		if (user.get().getRole().compareTo(UserRoleEnum.MINIAPP_USER) == 0)
			return this.superAppDao
					.findAllByType(type, PageRequest.of(page, size, Direction.DESC, "createdAt")).stream()
					.filter(entity -> entity.getActive() == true)
					.filter(entity -> entity.getDetails().get("id") != null)
					.filter(entity -> entity.getDetails().get("id").toString().compareTo(projectName) == 0)
					.map(entity -> this.objectconverter.toBoundary(entity)).toList();

		return this.superAppDao.findAllByType(type, PageRequest.of(page, size, Direction.DESC, "createdAt"))
				.stream().filter(entity -> entity.getDetails().get("project name").toString().compareTo(projectName) == 0)
				.map(entity -> this.objectconverter.toBoundary(entity)).toList().reversed();
	}

}
