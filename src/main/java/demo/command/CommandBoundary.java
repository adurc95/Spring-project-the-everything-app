package demo.command;


import java.util.Date;
import java.util.Map;

/*
{
  "id":"abc",
  "message":"hello",
  "messageTimestamp":"2024-05-23T14:34:00+0200",
  "details":{"key":5, "otherKey":"hello"},
  "status":"OK|NOT_OK|UNDETERMINED",
  "version":0.1,
  "name":{
    "firstName":"Jane",
    "lastName":"Smith"
  }
}
 */
public class CommandBoundary {
	private CommandIdBoundary commandId;
	private String command;
	private TargetObjectBoundary targetObject;
	private Date invocationTimeStamp;
	private InvokedByBoundary invokedBy;
	//TODO add commandAttributes 
	
	
	public CommandBoundary() {
	}


	public CommandIdBoundary getCommandId() {
		return commandId;
	}


	public void setCommandId(CommandIdBoundary commandId) {
		this.commandId.setSuperApp(commandId.getSuperApp()); 
		this.commandId.setMiniApp(commandId.getMiniApp());
		this.commandId.setId(commandId.getId());
	}


	public String getCommand() {
		return command;
	}


	public void setCommand(String command) {
		this.command = command;
	}


	public TargetObjectBoundary getTargetObject() {
		return targetObject;
	}


	public void setTargetObject(TargetObjectBoundary targetObject) {
		this.targetObject.setObjectId(targetObject.getObjectId()); 
	}


	public Date getInvocationTimeStamp() {
		return invocationTimeStamp;
	}


	public void setInvocationTimeStamp(Date invocationTimeStamp) {
		this.invocationTimeStamp = invocationTimeStamp;
	}


	@Override
	public String toString() {
		return "CommandBoundary [commandId=" + commandId + ", command=" + command + ", targetObject=" + targetObject
				+ ", invocationTimeStamp=" + invocationTimeStamp + "]";
	}


	public InvokedByBoundary getInvokedBy() {
		return invokedBy;
	}


	public void setInvokedBy(InvokedByBoundary invokedBy) {
		this.invokedBy.setUserId(invokedBy.getUserId()); 
	}



	

}



