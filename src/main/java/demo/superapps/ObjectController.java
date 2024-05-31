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
public class ObjectController {
	private ObjectService superAppService;
	
	public ObjectController(ObjectService superAppService) {
		this.superAppService = superAppService;
	}
	@PostMapping(
		consumes = MediaType.APPLICATION_JSON_VALUE, 
		produces = MediaType.APPLICATION_JSON_VALUE)
	public ObjectBoundary store(@RequestBody ObjectBoundary newSuperApp) {
		return this.superAppService
			.createAnObject(newSuperApp);
	}
	
	@GetMapping(
		path = { "Object/{superapp}/{superappID}" }, 
		produces = MediaType.APPLICATION_JSON_VALUE)
	public ObjectBoundary getSpecificObject(@PathVariable("superapp") String superApp,@PathVariable("id") String id) {
		Optional<ObjectBoundary> demoOp = this.superAppService
			.retrieveObject(superApp,id);
		
		if (demoOp.isPresent()) {
			return demoOp.get();
		}else {
			throw new RuntimeException("could not find object by id: " + id);
		}
	}
	@PutMapping(
			path = {"/{superapp}/{superappID}"},
			consumes = {MediaType.APPLICATION_JSON_VALUE})
		public void update (
				@PathVariable("superapp") String superApp,
				@PathVariable("superappID") String id,
				@RequestBody ObjectBoundary update) {
			this.superAppService
				.updateAnObject(superApp, id, update);
		}
	
	
	@GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
	public ObjectBoundary[] getAllMessages() {
		return this.superAppService
			.retrieveAllObject()
			.toArray(new ObjectBoundary[0]);
	}
	
	@DeleteMapping
	public void deleteAll() {
		this.superAppService.deleteAllObjects();
	}
}





