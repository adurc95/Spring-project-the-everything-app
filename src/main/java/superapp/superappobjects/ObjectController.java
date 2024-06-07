package superapp.superappobjects;


import java.util.Optional;


import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import exception.NotFoundException;



@RestController
@RequestMapping(path = { "/superapp" })
public class ObjectController {
	private ExpandedObjectService superAppService;
	
	public ObjectController(ExpandedObjectService superAppService) {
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
		path = { "Object/{superApp}/{ID}" }, 
		produces = MediaType.APPLICATION_JSON_VALUE)
	public ObjectBoundary getSpecificObject(@PathVariable("superApp") String superApp, @PathVariable("ID") String id) {
		Optional<ObjectBoundary> demoOp = this.superAppService
			.retrieveObject(superApp,id);
		
		if (demoOp.isPresent()) {
			return demoOp.get();
		}else {
			throw new NotFoundException("could not find object by id: " + id);
		}
	}
	@PutMapping(
			path = {"/{superapp}/{ID}"},
			consumes = {MediaType.APPLICATION_JSON_VALUE})
		public void update (
				@PathVariable("superapp") String superApp,
				@PathVariable("ID") String id,
				@RequestBody ObjectBoundary update) {
			this.superAppService
				.updateAnObject(superApp, id, update);
		}
	
	
	@GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
	public ObjectBoundary[] getAllMessages(
			@RequestParam(name = "size", required = false, defaultValue = "10") int size,
			@RequestParam(name = "page", required = false, defaultValue = "0") int page) {
		return this.superAppService
			.getAllObjects(size,page)
			.toArray(new ObjectBoundary[0]);
	}
	
	/*@DeleteMapping
	public void deleteAll() {
		this.superAppService.deleteAllObjects();
	}*/
}





