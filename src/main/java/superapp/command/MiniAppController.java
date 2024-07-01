package superapp.command;

import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import superapp.superappobjects.ObjectBoundary;

@RestController
@RequestMapping(path = { "/superapp/miniappcommand" })
public class MiniAppController {
	private MiniAppCommandsService service;

	public MiniAppController(MiniAppCommandsService service) {
		this.service = service;
	}

	@PostMapping(path = { "/addminiappobject" }, consumes = { MediaType.APPLICATION_JSON_VALUE }, produces = {
			MediaType.APPLICATION_JSON_VALUE })
	public ObjectBoundary addMiniAppObject(@RequestBody MiniAppCommandBoundary input) {
		return this.service.addMiniAppObject(input);
	}

	@PostMapping(path = { "/getallminiappobjects" }, consumes = { MediaType.APPLICATION_JSON_VALUE }, produces = {
			MediaType.APPLICATION_JSON_VALUE })
	public List<ObjectBoundary> getAllMiniAppObjects(@RequestBody MiniAppCommandBoundary input,
			@RequestParam(name = "size", required = false, defaultValue = "10") int size,
			@RequestParam(name = "page", required = false, defaultValue = "0") int page) {
		System.err.print("command: " + input);
		return this.service.getAllMiniAppObjects(input, size, page);
	}

	@PostMapping(path = { "/updateminiappobject" }, consumes = { MediaType.APPLICATION_JSON_VALUE }, produces = {
			MediaType.APPLICATION_JSON_VALUE })
	public ObjectBoundary getAllMiniAppObjects(@RequestBody MiniAppCommandBoundary input) {
		System.err.print("command: " + input);
		return this.service.updateMiniAppObject(input);
	}
}
