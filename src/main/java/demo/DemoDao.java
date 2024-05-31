package demo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;

public interface DemoDao extends JpaRepository<DemoEntity, String>{
	public List<DemoEntity> findAllByMessage(
		@Param("message") String message);
}
