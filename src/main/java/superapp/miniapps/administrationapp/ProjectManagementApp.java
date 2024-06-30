package superapp.miniapps.administrationapp;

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
import superapp.command.MiniAppCommandBoundary;
import superapp.miniapps.MiniAppAbstraction;
import superapp.superappobjects.CreatedBy;
import superapp.superappobjects.Location;
import superapp.superappobjects.ObjectBoundary;
import superapp.superappobjects.ObjectConverter;
import superapp.superappobjects.ObjectDao;
import superapp.superappobjects.ObjectService;
import superapp.users.UserBoundary;
import superapp.users.UserRoleEnum;
import superapp.users.UserService;

@Component("Admin App")
public class ProjectManagementApp implements MiniAppAbstraction {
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
		if (input.getCommandAttributes().get("project name") == null)
			throw new InputException("No project name provided");
		
		ObjectBoundary newOb = new ObjectBoundary();
		String projectName = input.getCommandAttributes().get("project name").toString();
		
		Optional<UserBoundary> user = this.userService.getSpecificUser(input.getInvokedBy().getUserId().getSuperApp(),
				input.getInvokedBy().getUserId().getEmail());

		if (user == null)
			throw new NotFoundException("didnt find a  user with following email: " + input.getInvokedBy().getUserId().getEmail());
		
		List<ObjectBoundary> project = getAllMiniAppObjects(input, 10, 0);
		if (project.isEmpty()==false)
			throw new InputException("There's already a project with the name provided -----> "+projectName);

		newOb.setDetails(new HashMap<>());
		newOb.getDetails().put("project name", input.getCommandAttributes().get("project name"));
		newOb.getDetails().put("number of members", 5);
		newOb.getDetails().put("team leader", user.get().getUserId().getEmail());
		newOb.setAlias("project");
		newOb.setCreatedBy(new CreatedBy(input.getInvokedBy().getUserId()));
		newOb.setLocation(new Location(0, 0));
		newOb.setType(type);
		newOb.setCreatedAt(new Date());
		newOb.setActive(true);
		return this.objectService.createAnObject(newOb);
	}

	@Override
	public List<ObjectBoundary> getAllMiniAppObjects(MiniAppCommandBoundary input, int size, int page) {
		String projectName = null;
		if(input.getCommandAttributes().get("project name")!=null)
			projectName = input.getCommandAttributes().get("project name").toString();
		
		List<ObjectBoundary> ob = null;
		Optional<UserBoundary> user = this.userService.getSpecificUser(input.getInvokedBy().getUserId().getSuperApp(),
				input.getInvokedBy().getUserId().getEmail());
		if (user == null)
			throw new NotFoundException(
					"didnt find a  user with following email: " + input.getInvokedBy().getUserId().getEmail());

		if (projectName == null) {
			if (user.get().getRole().compareTo(UserRoleEnum.ADMIN) == 0) {
				ob = superAppDao.findAllByType(type, PageRequest.of(page, size, Direction.DESC, "createdAt")).stream()
						.map(entity -> this.objectconverter.toBoundary(entity)).toList();
				return ob;
			}
			ob = superAppDao.findAllByType(type, PageRequest.of(page, size, Direction.DESC, "createdAt")).stream()
					.filter(entity -> entity.getDetails().containsValue(user.get().getUserId().getEmail()))
					.map(entity -> this.objectconverter.toBoundary(entity)).toList();
			return ob;

		}
		String finalName = projectName;
		if (user.get().getRole().compareTo(UserRoleEnum.MINIAPP_USER) == 0)
			return superAppDao.findAllByType(type, PageRequest.of(0, 10, Direction.DESC, "createdAt")).stream()
					.filter(entity -> entity.getDetails().get("project name") != null)
					.filter(entity -> entity.getDetails().get("project name").toString().compareTo(finalName.toString()) == 0)
					.map(entity -> this.objectconverter.toBoundary(entity)).toList();
		ob = superAppDao.findAllByType(type, PageRequest.of(0, 10, Direction.DESC, "createdAt")).stream()
				.filter(entity -> entity.getDetails().get("project name") != null)
				.filter(entity -> entity.getDetails().get("project name").toString().compareTo(finalName.toString()) == 0)
				.map(entity -> this.objectconverter.toBoundary(entity)).toList();
		return ob;
	}

}
