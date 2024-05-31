package demo.command;

public interface CommandService {

	public Object[] invokeCommand(MiniAppCommandBoundary commandBoundary, String miniapp);

}
