package demo.superapps;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SuperAppDao extends JpaRepository<SuperAppEntity, String> {

	
}
