package superapp.command;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import exception.NoPremissionException;
import superapp.users.EnhancedUsersService;
import superapp.users.UserRoleEnum;

@RestController
@RequestMapping(path = { "superapp/miniapp" })
public class CommandController {
	private CommandService commandService;
	private EnhancedUsersService userService;

	public CommandController(CommandService commandService,EnhancedUsersService userService) {
		this.commandService = commandService;
		this.userService = userService;
	}

	@PostMapping(path = {
			"/{miniAppName}" }, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public Object[] store(@RequestBody MiniAppCommandBoundary command,
			@PathVariable("miniAppName") String miniAppName) {
		if (userService.getSpecificUser(command.getInvokedBy().getUserId().getSuperApp(), command.getInvokedBy().getUserId().getEmail()).get().getRole() != UserRoleEnum.MINIAPP_USER) {
			throw new NoPremissionException("No premissions, only admins have access to this command");
		}
		System.err.println("**** Reached command controller, mini app name:" + miniAppName);
		return this.commandService.invokeCommand(command, miniAppName);
	}

}
