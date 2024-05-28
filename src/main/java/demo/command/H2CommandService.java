package demo.command;

import java.util.Date;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class H2CommandService implements CommandService {
	private CommandDao commandDao;
	private CommandConverter commandConverter;
	private String superAppName;

	public H2CommandService(CommandDao commandDao, CommandConverter commandConverter) {
		this.commandDao = commandDao;
		this.commandConverter = commandConverter;
	}

	@Value("${spring.application.name}")
	public void setDefaultSuperAppName(String name) {
		System.err.println("**** reading from configuration default first name IN cOMMNA: " + name);
		this.superAppName = name;
	}

	@Override
	@Transactional(readOnly = false)
	public MiniAppCommandBoundary createCommand(MiniAppCommandBoundary commandBoundary, String miniapp) {
		commandBoundary.getCommandId().setId(UUID.randomUUID().toString());
		commandBoundary.getCommandId().setMiniApp(miniapp);
		commandBoundary.getCommandId().setSuperApp(this.superAppName);
		if (commandBoundary.getCommand() == null)
			commandBoundary.setCommand("No command attached");
		commandBoundary.setInvocationTimeStamp(new Date());

		// why make another boundary to print if one already
		// exist????????????????-----------------------------------------------------------------
		CommandEntity entity = this.commandConverter.toEntity(commandBoundary);
		entity = this.commandDao.save(entity);

		MiniAppCommandBoundary rv = this.commandConverter.toBoundary(entity);

		System.err.println("* server stored: " + rv);

		return rv;
	}

}
