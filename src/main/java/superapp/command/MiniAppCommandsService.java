package superapp.command;

import java.util.List;

import superapp.superappobjects.ObjectBoundary;

public interface MiniAppCommandsService extends EnhancedCommandService {
	public ObjectBoundary addMiniAppObject(MiniAppCommandBoundary input);

	public List<ObjectBoundary> getAllMiniAppObjects(MiniAppCommandBoundary input,
			int size, int page);
	public ObjectBoundary updateMiniAppObject(MiniAppCommandBoundary input);
}
