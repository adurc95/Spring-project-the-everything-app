package superapp.command;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import exception.InputException;
import superapp.miniapps.MiniAppAbstraction;
import superapp.miniapps.MiniAppAbstractionWithUpdateSupport;
import superapp.superappobjects.ObjectBoundary;
import superapp.superappobjects.ObjectId;

@Service
public class RDBCommandService implements MiniAppCommandsService {
	private CommandDao commandDao;
	private CommandConverter commandConverter;
	private String superAppName;
	private ApplicationContext applicationContext;

	public RDBCommandService(CommandDao commandDao, CommandConverter commandConverter,
			ApplicationContext applicationContext) {
		this.commandDao = commandDao;
		this.commandConverter = commandConverter;
		this.applicationContext = applicationContext;
	}

	@Value("${spring.application.name}")
	public void setDefaultSuperAppName(String name) {
		this.superAppName = name;
	}

	@Override
	@Transactional(readOnly = false)
	public Object[] invokeCommand(MiniAppCommandBoundary commandBoundary, String miniapp) {
		Object array[] = null;
		if (commandBoundary.getCommandId() == null)
			commandBoundary.setCommandId(new CommandIdBoundary());
		commandBoundary.getCommandId().setId(UUID.randomUUID().toString());
		commandBoundary.getCommandId().setMiniApp(miniapp);
		commandBoundary.getCommandId().setSuperApp(this.superAppName);
		commandBoundary.setInvocationTimeStamp(new Date());
		commandBoundary.setMiniAppName(miniapp);

		if (commandBoundary.getCommand() == null || commandBoundary.getCommand().isEmpty())
			throw new InputException("command variable not provided");

		if (commandBoundary.getTargetObject() == null || commandBoundary.getTargetObject().getObjectId() == null
				|| commandBoundary.getTargetObject().getObjectId().getSuperApp() == null
				|| commandBoundary.getTargetObject().getObjectId().getId() == null)
			throw new InputException("Command must contain a TargetObject");

		if (commandBoundary.getInvokedBy() == null || commandBoundary.getInvokedBy().getUserId().getSuperApp() == null
				|| commandBoundary.getInvokedBy().getUserId().getEmail() == null)
			throw new InputException("Command must contain an InvokedBy");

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
		if(input.getCommandId()==null)
			input.setCommandId(new CommandIdBoundary());
		if(input.getInvokedBy() == null || input.getInvokedBy().getUserId()==null)
			throw new InputException("Missing Inoked by field");
		input.getCommandId().setMiniApp(input.getMiniAppName());
		invokeCommand(input, input.getMiniAppName());
		return miniapp.updateMiniAppObject(input);
	}

	public void setGeneralCommandFields(MiniAppCommandBoundary input) {
		if(input.getCommandId()==null)
			input.setCommandId(new CommandIdBoundary());
		if( input.getInvokedBy() ==null || input.getInvokedBy().getUserId()== null)
			throw new InputException("All commands must be invoked by a valid mini app user");
		String superAppName = input.getInvokedBy().getUserId().getSuperApp();
		String objectId = "All " + input.getMiniAppName() + " objects";
		input.getCommandId().setMiniApp(input.getMiniAppName());
		if (input.getTargetObject() == null)
			input.setTargetObject(new TargetObjectBoundary(superAppName, objectId));
		else if (input.getTargetObject().getObjectId() == null)
			input.getTargetObject().setObjectId(new ObjectId(superAppName, objectId));
		else {
			input.getTargetObject().getObjectId().setSuperApp(superAppName);
			input.getTargetObject().getObjectId().setId(objectId);
		}

	}

}
