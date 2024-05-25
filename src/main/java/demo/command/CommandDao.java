package demo.command;

import org.springframework.data.jpa.repository.JpaRepository;



public interface CommandDao extends JpaRepository<CommandEntity, String>{

}