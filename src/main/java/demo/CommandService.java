package demo;

import java.util.List;
import java.util.Optional;

public interface CommandService {
	public Optional<CommandBoundary> getSpecificDemo(String id);
	public List<CommandBoundary> getAllDemoes();
	public CommandBoundary createDemo (CommandBoundary demoBoundary);
	public void deleteAllDemoes ();
	public void updateDemo (String id, CommandBoundary update);
}
