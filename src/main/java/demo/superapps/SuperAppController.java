package demo.superapps;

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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = { "/demo" })
public class SuperAppController {
	private SuperAppService SuperAppService;
	
	public SuperAppController(H2SuperAppService SuperAppService) {
		this.SuperAppService = SuperAppService;
	}

	@PostMapping(
		consumes = MediaType.APPLICATION_JSON_VALUE, 
		produces = MediaType.APPLICATION_JSON_VALUE)
	public SuperAppBoundary store(@RequestBody SuperAppBoundary message) {
		return this.SuperAppService
			.createSuperApp(message);
	}

	@GetMapping(
		path = { "/{id}" }, 
		produces = MediaType.APPLICATION_JSON_VALUE)
	public SuperAppBoundary getSpecificMessage(@PathVariable("id") String id) {
		Optional<SuperAppBoundary> demoOp = this.SuperAppService
			.getSpecificSuperApp(id);
		
		if (demoOp.isPresent()) {
			return demoOp.get();
		}else {
			throw new RuntimeException("could not find message by id: " + id);
		}
	}
	
	@GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
	public SuperAppBoundary[] getAllMessages() {
		return this.SuperAppService
			.getAllSuperApps()
			.toArray(new SuperAppBoundary[0]);
	}
	
	@DeleteMapping
	public void deleteAll() {
		this.SuperAppService.deleteAllSuperApp();
	}
}





