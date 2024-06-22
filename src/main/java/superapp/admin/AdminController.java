package superapp.admin;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import exception.NoPremissionException;
import superapp.command.EnhancedCommandService;
import superapp.command.MiniAppCommandBoundary;
import superapp.superappobjects.ObjectService;
import superapp.users.EnhancedUsersService;
import superapp.users.UserBoundary;
import superapp.users.UserController;
import superapp.users.UserRoleEnum;

@RestController
@RequestMapping(path = { "/superapp/admin" })
public class AdminController {
	private EnhancedUsersService userService;
	private ObjectService objectService;
	private EnhancedCommandService commandService;
	private UserController userController;

	public AdminController(EnhancedUsersService userService, ObjectService objectService,
			EnhancedCommandService commandService, UserController userController) {
		this.userService = userService;
		this.objectService = objectService;
		this.commandService = commandService;
		this.userController = userController;
	}

	@DeleteMapping(path = { "/users" })
	public void deleteAllUsers(@RequestParam(name = "userSuperApp", required = true) String userSuperApp,
			@RequestParam(name = "userEmail", required = true) String email) {
		if (checkPremission(userSuperApp, email) != UserRoleEnum.ADMIN) {
			throw new NoPremissionException("No premissions, only admins have access to this command");
		}
		this.userService.deleteAllUsers();
	}

	@GetMapping(path = { "/users" }, produces = MediaType.APPLICATION_JSON_VALUE)
	public UserBoundary[] getAllUsers(@RequestParam(name = "userSuperApp", required = true) String userSuperApp,
			@RequestParam(name = "userEmail", required = true) String email,
			@RequestParam(name = "size", required = false, defaultValue = "10") int size,
			@RequestParam(name = "page", required = false, defaultValue = "0") int page) {
		if (checkPremission(userSuperApp, email) != UserRoleEnum.ADMIN) {
			throw new NoPremissionException("No premissions, only admins have access to this command");
		}
		return this.userService.getAllUsers(size, page).toArray(new UserBoundary[0]);
	}

	@DeleteMapping(path = { "/objects" })
	public void deleteAllObjects(@RequestParam(name = "userSuperApp", required = true) String userSuperApp,
			@RequestParam(name = "userEmail", required = true) String email) {
		if (checkPremission(userSuperApp, email) != UserRoleEnum.ADMIN) {
			throw new NoPremissionException("No premissions, only admins have access to this command");
		}
		this.objectService.deleteAllObjects();
	}

	@DeleteMapping(path = { "/miniapp" })
	public void deleteAllCommands(@RequestParam(name = "userSuperApp", required = true) String userSuperApp,
			@RequestParam(name = "userEmail", required = true) String email) {
		if (checkPremission(userSuperApp, email) != UserRoleEnum.ADMIN) {
			throw new NoPremissionException("No premissions, only admins have access to this command");
		}
		this.commandService.deleteAllMiniAppCommands();
	}

	@GetMapping(path = { "/miniapp" }, produces = MediaType.APPLICATION_JSON_VALUE)
	public MiniAppCommandBoundary[] getAllMiniAppCommands(
			@RequestParam(name = "userSuperApp", required = true) String userSuperApp,
			@RequestParam(name = "userEmail", required = true) String email,
			@RequestParam(name = "size", required = false, defaultValue = "10") int size,
			@RequestParam(name = "page", required = false, defaultValue = "0") int page) {
		if (checkPremission(userSuperApp, email) != UserRoleEnum.ADMIN) {
			throw new NoPremissionException("No premissions, only admins have access to this command");
		}
		return this.commandService.getAllMiniAppCommands(size, page).toArray(new MiniAppCommandBoundary[0]);
	}

	@GetMapping(path = { "/miniapp/{miniAppName}" }, produces = { MediaType.APPLICATION_JSON_VALUE })
	public MiniAppCommandBoundary[] searchCommandsByMiniApp(@PathVariable("miniAppName") String miniAppName,
			@RequestParam(name = "userSuperApp", required = true) String userSuperApp,
			@RequestParam(name = "userEmail", required = true) String email,
			@RequestParam(name = "size", required = false, defaultValue = "10") int size,
			@RequestParam(name = "page", required = false, defaultValue = "0") int page) {
		if (checkPremission(userSuperApp, email) != UserRoleEnum.ADMIN) {
			throw new NoPremissionException("No premissions, only admins have access to this command");
		}
		return this.commandService.getAllMiniAppCommandsByMiniAppName(miniAppName, size, page)
				.toArray(new MiniAppCommandBoundary[0]);
	}

	private UserRoleEnum checkPremission(String userSuperApp, String email) {
		return userController.getSpecificUser(userSuperApp, email).getRole();
	}
}
