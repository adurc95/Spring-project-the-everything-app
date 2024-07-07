package superapp.superappobjects;

import java.util.List;
import java.util.Optional;

public interface MiniAppSupportObjectService extends ExpandedObjectService{
	
	public Optional<ObjectEntity> findByTypeAndProjectNameAndActive(String type, String projectName, boolean active);
	public List<ObjectBoundary> findAllByTypeAndProjectNameAndActive(String type, String projectName, boolean active,int size, int page) ;
	public List<ObjectBoundary> findByTypeAndByMemberListContaining(String type, String member);

}
