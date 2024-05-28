package demo.command;

import java.util.Date;


public class MiniAppCommandBoundary {
	private CommandIdBoundary commandId;
	private String command;
	private TargetObjectBoundary targetObject;
	private Date invocationTimeStamp;
	private InvokedByBoundary invokedBy;
	// TODO add commandAttributes

	public MiniAppCommandBoundary() {
	}

	public CommandIdBoundary getCommandId() {
		return commandId;
	}

	public void setCommandId(CommandIdBoundary commandId) {
		this.commandId = commandId;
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
		this.targetObject = targetObject;
	}

	public Date getInvocationTimeStamp() {
		return invocationTimeStamp;
	}

	public void setInvocationTimeStamp(Date invocationTimeStamp) {
		this.invocationTimeStamp = invocationTimeStamp;
	}

	public InvokedByBoundary getInvokedBy() {
		return invokedBy;
	}

	public void setInvokedBy(InvokedByBoundary invokedBy) {
		this.invokedBy = invokedBy;
	}

	@Override
	public String toString() {
		return "CommandBoundary [commandId=" + commandId + ", command=" + command + ", targetObject=" + targetObject
				+ ", invocationTimeStamp=" + invocationTimeStamp + "]";
	}

}
