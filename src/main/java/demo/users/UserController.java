package demo.users;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

//import demo.DemoBoundary;

@RestController
@RequestMapping(path = { "/superapp/users" })
public class UserController {
	private UserService userService;
	
	public UserController(UserService userService) {
		this.userService = userService;
	}

	@PostMapping(
		consumes = MediaType.APPLICATION_JSON_VALUE, 
		produces = MediaType.APPLICATION_JSON_VALUE)
	public UserBoundary storeUser(@RequestBody NewUserBoundary newUser) {
		return this.userService
			.createUser(newUser);
	}

	@GetMapping(
		path = { "/login/{superapp}/{email}" }, 
		produces = MediaType.APPLICATION_JSON_VALUE)
	public UserBoundary getSpecificUser(@PathVariable("superapp") String superApp,@PathVariable("email") String email) {
		Optional<UserBoundary> userOp = this.userService
			.getSpecificUser(superApp,email);
		
		if (userOp.isPresent()) {
			return userOp.get();
		}else {
			throw new RuntimeException("could not find message by id: " + email);
		}
	}
	
	@GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
	public UserBoundary[] getAllUsers() {
		return this.userService
			.getAllUsers()
			.toArray(new UserBoundary[0]);
	}
	/*
	@DeleteMapping
	public void deleteAllUsers() {
		this.userService.deleteAllUsers();
	}
	*/
	@PutMapping(
			path = {"/{superapp}/{userEmail}"},
			consumes = {MediaType.APPLICATION_JSON_VALUE})
		public void update (
				@PathVariable("superapp") String superApp,
				@PathVariable("userEmail") String userEmail,
				@RequestBody UserBoundary update) {
			this.userService
				.updateUser(superApp, userEmail, update);
		}
}




