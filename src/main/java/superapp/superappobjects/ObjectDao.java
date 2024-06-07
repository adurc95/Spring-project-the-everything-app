package superapp.superappobjects;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;



public interface ObjectDao extends JpaRepository<ObjectEntity, String> {
	public List<ObjectEntity> findAllByType(
			@Param("type") String type, Pageable pageable);

	
}
