package superapp.superappobjects;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


public class ObjectSearchController {
	@RestController
	@RequestMapping(path = { "/superapp/search" })
	public class SearchController {
		private ObjectService objectService;
		
		public SearchController (ObjectService objectService) {
			this.objectService = objectService;
		}
		
		@GetMapping(
			path = {"/byMessage/{message}"},
			produces = {MediaType.APPLICATION_JSON_VALUE})
		public ObjectBoundary[] searchByMessage(
				@PathVariable("message") String message) {
			return this.objectService
				.searchByType(message)
				.toArray(new ObjectBoundary[0]);
		}
		
	}
}
