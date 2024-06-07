package superapp.superappobjects;

import java.util.List;

public interface ExpandedObjectService extends ObjectService {
	public List<ObjectBoundary> getAllObjects(int size, int page);

	public List<ObjectBoundary> searchByType(
		String type, 
		int size, int page);
}
