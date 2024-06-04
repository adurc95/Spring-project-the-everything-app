package superapp.command;

import java.util.List;

public interface CommandService {

	public Object[] invokeCommand(MiniAppCommandBoundary commandBoundary, String miniapp);

	
	public List<MiniAppCommandBoundary> getAllMiniAppCommands();

	public List<MiniAppCommandBoundary> getAllMiniAppCommandsByMiniAppName(String miniAppName);

	public void deleteAllMiniAppCommands();

}