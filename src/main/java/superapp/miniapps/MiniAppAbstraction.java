package superapp.miniapps;

import java.util.List;



import superapp.command.MiniAppCommandBoundary;
import superapp.superappobjects.ObjectBoundary;

public interface MiniAppAbstraction {
	
	
	public ObjectBoundary addMiniAppObject(MiniAppCommandBoundary input)  throws RuntimeException ;

	
	public List<ObjectBoundary> getAllMiniAppObjects(MiniAppCommandBoundary input,int size, int page) throws RuntimeException;

	

}
