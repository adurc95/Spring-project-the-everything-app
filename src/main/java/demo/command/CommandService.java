package demo.command;

import java.util.List;
import java.util.Optional;


public interface CommandService {
	
	
	public CommandBoundary createCommand(CommandBoundary commandBoundary, String miniapp);
	
	
}
