package superapp;

import java.util.Collections;
import java.util.Map;
import java.util.stream.IntStream;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import superapp.superappobjects.CreatedBy;
import superapp.superappobjects.ExpandedObjectService;
import superapp.superappobjects.ObjectBoundary;
import superapp.superappobjects.ObjectId;
import superapp.users.UserIdBoundary;

@Component
@Profile("test")
public class Initialization implements CommandLineRunner {
	private ExpandedObjectService objectService;
	
	public Initialization(ExpandedObjectService objectService) {
		this.objectService = objectService;
	}

	@Override
	public void run(String... args) throws Exception {
		AddObjects();
		//TODO add startup inputs
		//AddUsers();
		//AddCommaneds();
		
	}

	private void AddObjects() {
		IntStream.range(0, 10)
		.mapToObj(i->{
			ObjectBoundary boundary = new ObjectBoundary();
			boundary.setObjectId(new ObjectId("SuperApp #"+ i++, "1"));
			boundary.setAlias("object #"+i);
			boundary.setType("app");
			boundary.setLocation(Map.of("Latitude",i*10.0,"Longitude",i*5.5));
			boundary.setActive(i %2 ==0);
			boundary.setCreatedBy(new CreatedBy(new UserIdBoundary("myApp", "gmail")));
			boundary.setDetails(Collections.singletonMap("app", "#" +i));
			return this.objectService.createAnObject(boundary);
		}).forEach(boundary->System.err.println("* " + boundary));
		
	}

}
