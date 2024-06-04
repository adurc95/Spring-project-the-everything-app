package superapp.admin;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import superapp.command.CommandService;
import superapp.command.MiniAppCommandBoundary;
import superapp.superappobjects.ObjectService;
import superapp.users.UserBoundary;
import superapp.users.UserService;

@RestController
@RequestMapping(path = { "/superapp/admin" })
public class AdminController {
	private UserService userService;
	private ObjectService objectService;
	private CommandService commandService;
	
	public AdminController(UserService userService,ObjectService objectService,CommandService commandService) {
		this.userService = userService;
		this.objectService = objectService;
		this.commandService = commandService;
		
	}
	
	@DeleteMapping(
			path = {"/users"}
			)
	public void deleteAllUsers() {
		this.userService.deleteAllUsers();
	}
	
	@GetMapping(
			path = {"/users"},
			produces = MediaType.APPLICATION_JSON_VALUE)
	public UserBoundary[] getAllUsers() {
		return this.userService
			.getAllUsers()
			.toArray(new UserBoundary[0]);
	}
	
	@DeleteMapping(
			path = {"/objects"}
			)
	public void deleteAllObjects() {
		this.objectService.deleteAllObjects();
	}

	@DeleteMapping(
			path = {"/miniapp"}
			)
	public void deleteAllCommands() {
		this.commandService.deleteAllMiniAppCommands();
	}
	
	@GetMapping(
			path = {"/miniapp"},
			produces = MediaType.APPLICATION_JSON_VALUE)
	public MiniAppCommandBoundary[] getAllUsersCommands() {
		return this.commandService
			.getAllMiniAppCommands()
			.toArray(new MiniAppCommandBoundary[0]);
	}
	
	@GetMapping(
			path = {"/miniapp/{miniAppName}"},
			produces = {MediaType.APPLICATION_JSON_VALUE})
		public MiniAppCommandBoundary[] searchCommandsByMiniApp(
				@PathVariable("miniAppName") String miniAppName) {
			return this.commandService
				.getAllMiniAppCommandsByMiniAppName(miniAppName)
				.toArray(new MiniAppCommandBoundary[0]);
		}

	
}




