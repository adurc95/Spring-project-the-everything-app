package superapp.command;

import java.util.Date;
import java.util.Map;

public class MiniAppCommandBoundary {
	private CommandIdBoundary commandId;
	private String command;
	private TargetObjectBoundary targetObject;
	private Date invocationTimeStamp;
	private InvokedByBoundary invokedBy;
	private Map<String, Map<String, Object>> commandAttributes;
	private String miniAppName;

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

	public Map<String, Map<String, Object>> getCommandAttributes() {
		return commandAttributes;
	}

	public void setCommandAttributes(Map<String, Map<String, Object>> commandAttributes) {
		this.commandAttributes = commandAttributes;
	}

	public String getMiniAppName() {
		return miniAppName;
	}

	public void setMiniAppName(String miniAppName) {
		this.miniAppName = miniAppName;
	}

	@Override
	public String toString() {
		return "MiniAppCommandBoundary [commandId=" + commandId + ", command=" + command + ", targetObject="
				+ targetObject + ", invocationTimeStamp=" + invocationTimeStamp + ", invokedBy=" + invokedBy
				+ ", commandAttributes=" + commandAttributes + "]";
	}

}
