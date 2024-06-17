package superapp.command;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import exception.InputException;
import exception.NotFoundException;

@Service
public class RDBCommandService implements EnhancedCommandService {
	private CommandDao commandDao;
	private CommandConverter commandConverter;
	private String superAppName;

	public RDBCommandService(CommandDao commandDao, CommandConverter commandConverter) {
		this.commandDao = commandDao;
		this.commandConverter = commandConverter;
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

		if (commandBoundary.getCommand() == null)
			throw new InputException("Wrong input in command");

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
		throw new CommandDeprecationException("You should not invoke this method, use the pagaination supporting method instead");
	}
	@Override
	@Transactional(readOnly = true)
	public List<MiniAppCommandBoundary> getAllMiniAppCommands(int size, int page) {
		List<CommandEntity> entities = this.commandDao.findAll(PageRequest.of(page, size, Direction.DESC, "invocationTimeStamp","commandId")).toList();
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
		throw new CommandDeprecationException("You should not invoke this method, use the pagaination supporting method instead");
	}
	@Override
	@Transactional(readOnly = true)
	public List<MiniAppCommandBoundary> getAllMiniAppCommandsByMiniAppName(String miniAppName,int size, int page) {
		List<MiniAppCommandBoundary> boundaries = this.commandDao.findAllByMiniAppName(miniAppName,PageRequest.of(page, size, Direction.ASC,"miniAppName")).stream()
				.map(entity -> this.commandConverter.toBoundary(entity)).toList();
		if (boundaries.isEmpty())
			throw new NotFoundException("Could not find commands coming from miniapp: " + miniAppName);
		return boundaries;
	}

	@Override
	@Transactional(readOnly = false)
	public void deleteAllMiniAppCommands() {
		System.err.println("* deleting table for commands");
		this.commandDao.deleteAll();

	}

}
