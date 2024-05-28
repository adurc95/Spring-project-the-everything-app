package demo.command;

import org.springframework.stereotype.Component;

@Component
public class CommandConverter {

	public CommandEntity toEntity (CommandBoundary boundary) {
		CommandEntity entity = new CommandEntity();
		
		entity.setCommandId(boundary.getCommandId().getSuperApp()+"@@"+boundary.getCommandId().getMiniApp()+"@@"+boundary.getCommandId().getId());
		entity.setCommand(boundary.getCommand());
		entity.setTargetObject(boundary.getTargetObject().getObjectId().getSuperapp()+"@@"+boundary.getTargetObject().getObjectId().getId());
		entity.setInvocationTimeStamp(boundary.getInvocationTimeStamp());
		entity.setInvokedBy(boundary.getInvokedBy().getUserId().getSuperApp()+"@@"+boundary.getInvokedBy().getUserId().getEmail());
		
		return entity;
	}
	
	public CommandBoundary toBoundary(CommandEntity entity) {
		CommandBoundary boundary = new CommandBoundary();
		String[] commandId = convertFromEntityId(entity.getCommandId());
		String[] targetObject = convertFromEntityId(entity.getTargetObject());
		String[] invokedBy = convertFromEntityId(entity.getInvokedBy());
		boundary.setCommandId(new CommandIdBoundary(commandId[0],commandId[1],commandId[2]));
        boundary.setCommand(entity.getCommand());
        boundary.setTargetObject(new TargetObjectBoundary(targetObject[0],targetObject[1]));
        boundary.setInvocationTimeStamp(entity.getInvocationTimeStamp());
        boundary.setInvokedBy(new InvokedByBoundary(invokedBy[0],invokedBy[1]));
        return boundary;
	}
	
	
	public String[] convertFromEntityId(String entityId) {
		String[] str1 = entityId.split("@@");
		return str1;
	}


}
