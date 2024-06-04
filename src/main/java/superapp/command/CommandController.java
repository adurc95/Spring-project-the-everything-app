package superapp.command;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = { "superapp/miniapp" })
public class CommandController {
	private CommandService commandService;

	public CommandController(CommandService commandService) {
		this.commandService = commandService;
	}

	@PostMapping(path = {
			"/{miniAppName}" }, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public Object[] store(@RequestBody MiniAppCommandBoundary command,
			@PathVariable("miniAppName") String miniAppName) {
		System.err.println("**** Reached command controller, mini app name:" + miniAppName);
		return this.commandService.invokeCommand(command, miniAppName);
	}

}
