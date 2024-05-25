package demo.command;

import java.util.Optional;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = { "/miniapp" })
public class CommandController {
	private CommandService commandService;
	
	public CommandController(CommandService commandService) {
		this.commandService = commandService;
	}

	@PostMapping(
		path = {"/{miniAppName}"},
		consumes = MediaType.APPLICATION_JSON_VALUE, 
		produces = MediaType.APPLICATION_JSON_VALUE)
	public CommandBoundary store(@RequestBody CommandBoundary message, @PathVariable("miniAppName") String miniAppName) {
		return this.commandService
			.createCommand(message,miniAppName);
	}
	
	
	
	//need to check if all put/delete/get queries will be only under the Admin API
/*
	@GetMapping(
		path = { "/{id}" }, 
		produces = MediaType.APPLICATION_JSON_VALUE)
	public CommandBoundary getSpecificCommand(@PathVariable("id") String id) {
		Optional<CommandBoundary> commandOp = this.commandService
			.getSpecificCommand(id);
		
		if (commandOp.isPresent()) {
			return commandOp.get();
		}else {
			throw new RuntimeException("could not find message by id: " + id);
		}
	}
	
	@GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
	public CommandBoundary[] getAllMessages() {
		return this.commandService
			.getAllCommands()
			.toArray(new CommandBoundary[0]);
	}
	
	@DeleteMapping
	public void deleteAll() {
		this.commandService.deleteAllCommands();
	}
	
	@PutMapping(
		path = {"/{id}"},
		consumes = {MediaType.APPLICATION_JSON_VALUE})
	public void update (
			@PathVariable("id") String id, 
			@RequestBody CommandBoundary update) {
		this.commandService
			.updateCommand(id, update);
	}*/
}





