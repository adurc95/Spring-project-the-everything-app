package demo.superapps;

import java.util.List;
import java.util.Optional;

public interface SuperAppService {
	public Optional<SuperAppBoundary> getSpecificSuperApp(String id);
	public List<SuperAppBoundary> getAllSuperApps();
	public SuperAppBoundary createSuperApp (SuperAppBoundary SuperAppBoundary);
	public void deleteAllSuperApp ();
	public void updateSuperApp (String superApp,String id, SuperAppBoundary update);
}
