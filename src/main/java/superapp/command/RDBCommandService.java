package superapp.command;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import exception.InputException;
import exception.NotFoundException;
import exception.unauthorizedException;
import superapp.miniapps.MiniAppAbstraction;
import superapp.miniapps.MiniAppAbstractionWithUpdateSupport;
import superapp.superappobjects.ObjectBoundary;
import superapp.superappobjects.ObjectId;
import superapp.users.UserBoundary;
import superapp.users.UserRoleEnum;
import superapp.users.UserService;

@Service
public class RDBCommandService implements MiniAppCommandsService {
	private CommandDao commandDao;
	private CommandConverter commandConverter;
	private String superAppName;
	private ApplicationContext applicationContext;
	private UserService userService;

	public RDBCommandService(CommandDao commandDao, CommandConverter commandConverter, UserService userService,
			ApplicationContext applicationContext) {
		this.commandDao = commandDao;
		this.commandConverter = commandConverter;
		this.applicationContext = applicationContext;
		this.userService = userService;
	}

	@Value("${spring.application.name}")
	public void setDefaultSuperAppName(String name) {
		this.superAppName = name;
	}

	@Override
	@Transactional(readOnly = false)
	public Object[] invokeCommand(MiniAppCommandBoundary commandBoundary, String miniapp) {
		Object array[] = new Object[5];
		if (commandBoundary.getCommandId() == null)
			commandBoundary.setCommandId(new CommandIdBoundary());
		commandBoundary.getCommandId().setId(UUID.randomUUID().toString());
		commandBoundary.getCommandId().setMiniapp(miniapp);
		commandBoundary.getCommandId().setSuperapp(this.superAppName);
		commandBoundary.setInvocationTimestamp(new Date());
		commandBoundary.setMiniAppName(miniapp);

		if (commandBoundary.getCommand() == null || commandBoundary.getCommand().isEmpty())
			throw new InputException("command variable not provided");

		if (commandBoundary.getTargetObject() == null || commandBoundary.getTargetObject().getObjectId() == null
				|| commandBoundary.getTargetObject().getObjectId().getSuperapp() == null
				|| commandBoundary.getTargetObject().getObjectId().getId() == null)
			throw new InputException("Command must contain a TargetObject");

		if (commandBoundary.getInvokedBy() == null || commandBoundary.getInvokedBy().getUserId().getSuperapp() == null
				|| commandBoundary.getInvokedBy().getUserId().getEmail() == null)
			throw new InputException("Command must contain an InvokedBy");

		Optional<UserBoundary> user = this.userService.getSpecificUser(
				commandBoundary.getInvokedBy().getUserId().getSuperapp(),
				commandBoundary.getInvokedBy().getUserId().getEmail());
		if (user == null)
			throw new NotFoundException(
					"didnt find the user: " + commandBoundary.getInvokedBy().getUserId().getEmail());
		if (user.get().getRole().compareTo(UserRoleEnum.MINIAPP_USER) != 0) {
			throw new unauthorizedException("you are unathorized to use this function");
		}

		if (commandBoundary.getMiniAppName() == null)
			throw new InputException("command must contain minAppName");

		CommandEntity entity = this.commandConverter.toEntity(commandBoundary);
		entity = this.commandDao.save(entity);

		MiniAppCommandBoundary rv = this.commandConverter.toBoundary(entity);

		System.err.println("* server stored: " + rv);

		return array;
	}

	@Override
	@Deprecated
	public List<MiniAppCommandBoundary> getAllMiniAppCommands() {
		throw new CommandDeprecationException(
				"You should not invoke this method, use the pagaination supporting method instead");
	}

	@Override
	@Transactional(readOnly = true)
	public List<MiniAppCommandBoundary> getAllMiniAppCommands(int size, int page) {
		List<CommandEntity> entities = this.commandDao
				.findAll(PageRequest.of(page, size, Direction.DESC, "invocationTimeStamp", "commandId")).toList();
		List<MiniAppCommandBoundary> boundaries = new ArrayList<>();
		for (CommandEntity entity : entities) {
			boundaries.add(this.commandConverter.toBoundary(entity));
		}
		System.err.println("* data from database: " + boundaries);
		return boundaries;
	}

	@Override
	@Deprecated
	public List<MiniAppCommandBoundary> getAllMiniAppCommandsByMiniAppName(String miniAppName) {
		throw new CommandDeprecationException(
				"You should not invoke this method, use the pagaination supporting method instead");
	}

	@Override
	@Transactional(readOnly = true)
	public List<MiniAppCommandBoundary> getAllMiniAppCommandsByMiniAppName(String miniAppName, int size, int page) {
		List<MiniAppCommandBoundary> boundaries = this.commandDao
				.findAllByMiniAppName(miniAppName, PageRequest.of(page, size, Direction.ASC, "miniAppName")).stream()
				.map(entity -> this.commandConverter.toBoundary(entity)).toList();
		return boundaries;
	}

	@Override
	@Transactional(readOnly = false)
	public void deleteAllMiniAppCommands() {
		System.err.println("* deleting table for commands");
		this.commandDao.deleteAll();

	}

	@Override
	@Transactional(readOnly = false)
	public ObjectBoundary addMiniAppObject(MiniAppCommandBoundary input) {

		MiniAppAbstraction miniapp = null;
		System.err.print("Miniapp command: " + input + "\n");
		try {
			miniapp = this.applicationContext.getBean(input.getMiniAppName(), MiniAppAbstraction.class);

		} catch (Exception e) {
			throw new InputException("Couldn't find any miniapps with the provided name");
		}
		input.setCommand("add_Mini_App_Object");
		setGeneralCommandFields(input);

		ObjectBoundary newOb = miniapp.addMiniAppObject(input);
		input.getTargetObject().getObjectId().setId(newOb.getObjectId().getId());
		invokeCommand(input, input.getMiniAppName());
		return newOb;

	}

	@Override
	@Transactional(readOnly = false)
	public List<ObjectBoundary> getAllMiniAppObjects(MiniAppCommandBoundary input, int size, int page) {

		MiniAppAbstraction miniapp = null;
		System.err.print("Miniapp command: " + input + "\n");
		try {
			miniapp = this.applicationContext.getBean(input.getMiniAppName(), MiniAppAbstraction.class);

		} catch (Exception e) {
			throw new InputException("Couldn't find any miniapps with the provided name");
		}
		input.setCommand("get_All_Mini_App_Objects");
		setGeneralCommandFields(input);
		invokeCommand(input, input.getMiniAppName());
		return miniapp.getAllMiniAppObjects(input, size, page);
	}

	@Override
	@Transactional(readOnly = false)
	public ObjectBoundary updateMiniAppObject(MiniAppCommandBoundary input) {

		MiniAppAbstractionWithUpdateSupport miniapp = null;
		System.err.print("Miniapp command: " + input + "\n");
		try {
			miniapp = this.applicationContext.getBean(input.getMiniAppName(),
					MiniAppAbstractionWithUpdateSupport.class);

		} catch (Exception e) {
			throw new InputException("Couldn't find any miniapps with the provided name");
		}
		input.setCommand("update_Mini_App_Object");
		if (input.getCommandId() == null)
			input.setCommandId(new CommandIdBoundary());
		if (input.getInvokedBy() == null || input.getInvokedBy().getUserId() == null)
			throw new InputException("Missing Inoked by field");
		input.getCommandId().setMiniapp(input.getMiniAppName());
		invokeCommand(input, input.getMiniAppName());
		return miniapp.updateMiniAppObject(input);
	}

	public void setGeneralCommandFields(MiniAppCommandBoundary input) {
		if (input.getCommandId() == null)
			input.setCommandId(new CommandIdBoundary());
		if (input.getInvokedBy() == null || input.getInvokedBy().getUserId() == null)
			throw new InputException("All commands must be invoked by a valid mini app user");
		String superAppName = input.getInvokedBy().getUserId().getSuperapp();
		String objectId = "All " + input.getMiniAppName() + " objects";
		input.getCommandId().setMiniapp(input.getMiniAppName());
		if (input.getTargetObject() == null)
			input.setTargetObject(new TargetObjectBoundary(superAppName, objectId));
		else if (input.getTargetObject().getObjectId() == null)
			input.getTargetObject().setObjectId(new ObjectId(superAppName, objectId));
		else {
			input.getTargetObject().getObjectId().setSuperapp(superAppName);
			input.getTargetObject().getObjectId().setId(objectId);
		}

	}

}
