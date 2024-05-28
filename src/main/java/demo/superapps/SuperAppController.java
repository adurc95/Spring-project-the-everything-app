package demo.superapps;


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
@RequestMapping(path = { "/superapp" })
public class SuperAppController {
	private SuperAppService superAppService;
	
	public SuperAppController(SuperAppService superAppService) {
		this.superAppService = superAppService;
	}
	@PostMapping(
		consumes = MediaType.APPLICATION_JSON_VALUE, 
		produces = MediaType.APPLICATION_JSON_VALUE)
	public SuperAppBoundary store(@RequestBody SuperAppBoundary newSuperApp) {
		return this.superAppService
			.createSuperApp(newSuperApp);
	}

	@GetMapping(
		path = { "/{id}" }, 
		produces = MediaType.APPLICATION_JSON_VALUE)
	public SuperAppBoundary getSpecificMessage(@PathVariable("id") String id) {
		Optional<SuperAppBoundary> demoOp = this.superAppService
			.getSpecificSuperApp(id);
		
		if (demoOp.isPresent()) {
			return demoOp.get();
		}else {
			throw new RuntimeException("could not find message by id: " + id);
		}
	}
	@PutMapping(
			path = {"/{superapp}/{userEmail}"},
			consumes = {MediaType.APPLICATION_JSON_VALUE})
		public void update (
				@PathVariable("superapp") String superApp,
				@PathVariable("superappid") String id,
				@RequestBody SuperAppBoundary update) {
			this.superAppService
				.updateSuperApp(superApp,id, update);
		}
	
	
	@GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
	public SuperAppBoundary[] getAllMessages() {
		return this.superAppService
			.getAllSuperApps()
			.toArray(new SuperAppBoundary[0]);
	}
	
	@DeleteMapping
	public void deleteAll() {
		this.superAppService.deleteAllSuperApp();
	}
}





