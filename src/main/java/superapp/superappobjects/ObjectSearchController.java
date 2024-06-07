package superapp.superappobjects;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


public class ObjectSearchController {
	@RestController
	@RequestMapping(path = { "/superapp/search" })
	public class SearchController {
		private ExpandedObjectService objectService;
		
		public SearchController (ExpandedObjectService objectService) {
			this.objectService = objectService;
		}
		
		@GetMapping(
			path = {"/byMessage/{message}"},
			produces = {MediaType.APPLICATION_JSON_VALUE})
		public ObjectBoundary[] searchByType(
				@PathVariable("type") String type,
				@RequestParam(name = "size", required = false, defaultValue = "10") int size,
				@RequestParam(name = "page", required = false, defaultValue = "0") int page) {
			return this.objectService
				.searchByType(type,size,page)
				.toArray(new ObjectBoundary[0]);
		}
		
	}
}
