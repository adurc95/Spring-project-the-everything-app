package demo.superapps;

import java.util.List;
import java.util.Optional;

public interface ObjectService {
	public Optional<ObjectBoundary> RetrieveObject(String id);
	public List<ObjectBoundary> RetrieveAllObject();
	public ObjectBoundary CreateAnObject (ObjectBoundary SuperAppBoundary);
	public void DeleteAllObjects ();
	public void UpdateAnObject (String superApp,String id, ObjectBoundary update);
}
