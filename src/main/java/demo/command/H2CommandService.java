package demo.command;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.transaction.annotation.Transactional;

public class H2CommandService implements CommandService {
	private CommandDao commandDao;
	private CommandConverter commandConverter;
    private String superAppName;
	
	

	public H2CommandService(CommandDao commandDao, CommandConverter commandConverter) {
		this.commandDao = commandDao;
		this.commandConverter = commandConverter;
	}
	
	@Value("${spring.application.name}")
	public void setDefaultFirstName(String name) {
		System.err.println("**** reading from configuration default first name: " + name);
		this.superAppName = name;
	}
	
	
	@Transactional(readOnly = false)
	
	public CommandBoundary createCommand(CommandBoundary commandBoundary, String miniapp) {
		System.err.println("* client requested to store: " + commandBoundary);
		commandBoundary.getCommandId().setId(UUID.randomUUID().toString());
		commandBoundary.getCommandId().setMiniApp(miniapp);
		commandBoundary.getCommandId().setSuperApp(this.superAppName);
		if(commandBoundary.getCommand()==null)
			commandBoundary.setCommand("No command attached");
        commandBoundary.setInvocationTimeStamp(new Date());
       commandBoundary.setInvokedBy(commandBoundary.getInvokedBy());
        
        //why make another boundary to print if one already exist????????????????-----------------------------------------------------------------
        CommandEntity entity = this.commandConverter.toEntity(commandBoundary);
		entity = this.commandDao.save(entity);
		
		CommandBoundary rv =  this.commandConverter.toBoundary(entity);
		
		System.err.println("* server stored: " + rv);

		return rv;
	}

	
	
	
  



/*
	@Override
	@Transactional(readOnly = true)
	public Optional<CommandBoundary> getSpecificCommand(String id) {
		Optional<CommandEntity> entityOp = this.commandDao.findById(id); //Optional<DemoEntity>
		Optional<CommandBoundary> boundaryOp = entityOp
				.map(this.commandConverter::toBoundary); //Optional<DemoBoundary>
		
		if (boundaryOp.isEmpty()) {
			System.err.println("* no demo to return");
		}else {
			System.err.println("* " + boundaryOp.get());
		}
		return boundaryOp;
	}

	@Override
	@Transactional(readOnly = true)
	public List<CommandBoundary> getAllDemoes() {
		List<CommandEntity> entities = this.commandDao.findAll();
		List<CommandBoundary> boundaries = new ArrayList<>();
		for (CommandEntity entity : entities) {
			boundaries.add(this.commandConverter.toBoundary(entity));
		}
		
		System.err.println("* data from database: " + boundaries);
		return boundaries;
	}

	
	@Override
	@Transactional(readOnly = false)
	public void deleteAllDemoes() {
		System.err.println("* deleting table for demoes");
		this.commandDao.deleteAll();
		
	}
*/

}
