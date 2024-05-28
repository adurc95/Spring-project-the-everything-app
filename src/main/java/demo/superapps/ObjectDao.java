package demo.superapps;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ObjectDao extends JpaRepository<ObjectEntity, String> {

	
}
