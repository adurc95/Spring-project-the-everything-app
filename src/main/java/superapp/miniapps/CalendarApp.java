
package superapp.miniapps;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import exception.InputException;
import exception.UnauthorizedException;
import superapp.command.MiniAppCommandBoundary;
import superapp.superappobjects.CreatedBy;
import superapp.superappobjects.Location;
import superapp.superappobjects.MiniAppSupportObjectService;
import superapp.superappobjects.ObjectBoundary;
import superapp.users.UserBoundary;
import superapp.users.UserRoleEnum;
import superapp.users.UserService;

@Component("Calendar App")
public class CalendarApp implements MiniAppAbstractionWithUpdateSupport {

	private MiniAppSupportObjectService objectService;
	private UserService userService;
	private ProjectManagementApp managementService;
	static String type = "calendar";

	public CalendarApp(MiniAppSupportObjectService objectService, ProjectManagementApp managementService,
			UserService userService) {
		this.objectService = objectService;
		this.managementService = managementService;
		this.userService = userService;
	}

	@Override
	@Transactional(readOnly = false)
	public ObjectBoundary addMiniAppObject(MiniAppCommandBoundary input) throws RuntimeException {
		double startTime, endTime;
		String date;
		if (input.getCommandAttributes() == null)
			throw new InputException("No Command attributes provided");
		if (input.getCommandAttributes().get("project name") == null)
			throw new InputException("No project name provided in command attributes");
		String projectName = input.getCommandAttributes().get("project name").toString();
		UserBoundary user = managementService.getProjectMemberByEmail(input.getInvokedBy().getUserId().getSuperapp(),
				projectName, input.getInvokedBy().getUserId().getEmail());

		ObjectBoundary newOb = new ObjectBoundary();

		newOb.setObjectDetails(new HashMap<>());
		newOb.getObjectDetails().put("project name", input.getCommandAttributes().get("project name"));

		if (input.getCommandAttributes().get("title") != null)
			newOb.getObjectDetails().put("title", input.getCommandAttributes().get("title"));
		else
			newOb.getObjectDetails().put("title", "");

		if (input.getCommandAttributes().get("event date") != null) {
			newOb.getObjectDetails().put("event date", input.getCommandAttributes().get("event date"));
			date = input.getCommandAttributes().get("event date").toString();
		} else
			throw new InputException("No event date provided in command attributes");

		if (input.getCommandAttributes().get("start time") != null) {
			startTime = (double) input.getCommandAttributes().get("start time");
			if (startTime % 0.5 != 0 || startTime > 23.5 || startTime < 0)
				throw new InputException(
						"start time provided needs to be a number that is able to be divided by 0.5 and should be between 0 and 23.5");
			if (input.getCommandAttributes().get("end time") != null) {
				endTime = (double) input.getCommandAttributes().get("end time");
				if (endTime % 0.5 != 0 || endTime > 23.5 || endTime < 0 || endTime <= startTime)
					throw new InputException(
							"end time provided needs to be a number that is able to be divided by 0.5 and should be between 0 and 23.5 and should be larger than start time");

			} else
				throw new InputException("No end time provided in command attributes");

			newOb.getObjectDetails().put("start time", input.getCommandAttributes().get("start time"));
			newOb.getObjectDetails().put("end time", input.getCommandAttributes().get("end time"));

		}

		else
			throw new InputException("No start time provided in command attributes");

		Date finalDate = null;
		try {
			finalDate = parseDateFromString(newOb.getObjectDetails().get("event date").toString());
			System.err.println("The date is ...........: " + finalDate);
		} catch (RuntimeException e) {
			throw new InputException(
					"Coulnd't parse the date given in event date, plz make sure it is in the following format: dd/MM/yyyy");
		}

		List<ObjectBoundary> conflicts = objectService.checkEventConflics(finalDate, startTime, endTime);
		if (!conflicts.isEmpty())
			throw new InputException("The event time and day is conflicting with other events");

		newOb.setAlias("calendar event");
		newOb.setCreatedBy(new CreatedBy(input.getInvokedBy().getUserId()));
		newOb.setLocation(new Location(0, 0));
		newOb.setType(type);
		newOb.setCreationTimestamp(new Date());
		newOb.setActive(true);

		if (input.getCommandAttributes().get("member list") != null) {
			List<Object> memberList = (List) input.getCommandAttributes().get("member list");
			addMembersToObject(newOb, memberList, projectName);
		} else
			newOb.getObjectDetails().put("member list", "");

		user.setRole(UserRoleEnum.SUPERAPP_USER);
		userService.updateUser(input.getInvokedBy().getUserId().getSuperapp(),
				input.getInvokedBy().getUserId().getEmail(), user);

		newOb = this.objectService.createAnObject(newOb);

		user.setRole(UserRoleEnum.MINIAPP_USER);
		userService.updateUser(input.getInvokedBy().getUserId().getSuperapp(),
				input.getInvokedBy().getUserId().getEmail(), user);
		return newOb;
	}

	@Override
	@Transactional(readOnly = true)
	public List<ObjectBoundary> getAllMiniAppObjects(MiniAppCommandBoundary input, int size, int page)
			throws RuntimeException {
		if (input.getCommandAttributes() == null)
			throw new InputException("No Command attributes provided");

		if (input.getCommandAttributes().get("project name") == null)
			throw new InputException("No project name provided in command attributes");
		if (input.getCommandAttributes().get("current date") == null)
			throw new InputException("No current date provided in command attributes");

		String projectName = input.getCommandAttributes().get("project name").toString();

		managementService.getProjectMemberByEmail(input.getInvokedBy().getUserId().getSuperapp(), projectName,
				input.getInvokedBy().getUserId().getEmail());

		return objectService.findAllByTypeAndProjectNameAndActive(type, projectName, true, size, page);

	}

	@Transactional(readOnly = false)
	public ObjectBoundary updateMiniAppObject(MiniAppCommandBoundary input) {

		if (input.getCommandAttributes() == null)
			throw new InputException("No Command attributes provided");

		if (input.getCommandAttributes().containsKey("project name"))
			throw new InputException("project name cannot be changed");

		if (input.getTargetObject() == null || input.getTargetObject().getObjectId() == null)
			throw new InputException("No object provided in Target Object");
		ObjectBoundary targetObject = objectService.retrieveObject(input.getTargetObject().getObjectId().getSuperapp(),
				input.getTargetObject().getObjectId().getId(), input.getInvokedBy().getUserId().getSuperapp(),
				input.getInvokedBy().getUserId().getEmail()).get();

		if (!targetObject.getActive())
			throw new InputException("cannot update a inactive object");

		UserBoundary user = managementService.getProjectMemberByEmail(input.getInvokedBy().getUserId().getSuperapp(),
				targetObject.getObjectDetails().get("project name").toString(),
				input.getInvokedBy().getUserId().getEmail());

		if (targetObject.getType().compareTo(type) != 0)
			throw new UnauthorizedException("Cannot update objects of another mini app ");

		if (input.getCommandAttributes().get("description") != null)
			targetObject.getObjectDetails().put("description", input.getCommandAttributes().get("description"));
		if (input.getCommandAttributes().get("title") != null)
			targetObject.getObjectDetails().put("title", input.getCommandAttributes().get("title"));
		if (input.getCommandAttributes().get("status") != null)
			targetObject.getObjectDetails().put("status", input.getCommandAttributes().get("status"));

		if (input.getCommandAttributes().get("member list") != null) {
			List<Object> memberList = (List) input.getCommandAttributes().get("member list");
			addMembersToObject(targetObject, memberList,
					targetObject.getObjectDetails().get("project name").toString());
		}
		user.setRole(UserRoleEnum.SUPERAPP_USER);
		userService.updateUser(input.getInvokedBy().getUserId().getSuperapp(),
				input.getInvokedBy().getUserId().getEmail(), user);

		objectService.updateAnObject(input.getTargetObject().getObjectId().getSuperapp(),
				input.getTargetObject().getObjectId().getId(), input.getInvokedBy().getUserId().getSuperapp(),
				input.getInvokedBy().getUserId().getEmail(), targetObject);

		user.setRole(UserRoleEnum.MINIAPP_USER);
		userService.updateUser(input.getInvokedBy().getUserId().getSuperapp(),
				input.getInvokedBy().getUserId().getEmail(), user);

		return targetObject;
	}

	public void addMembersToObject(ObjectBoundary newOb, List<Object> newMemberList, String projectName) {

		List<Object> currentMemberList = new ArrayList<>();

		for (Object member : newMemberList) {
			if (currentMemberList.contains(member))
				throw new InputException("Member's email: " + (member.toString())
						+ " already exist, please provide an email of another mini app user");
			else if (managementService.getProjectMemberByEmail(newOb.getCreatedBy().getUserId().getSuperapp(),
					projectName, member.toString()) != null)
				currentMemberList.add(member);
			else
				throw new InputException("Email provided in one of the members does not belong to any project member");

		}
		newOb.getObjectDetails().put("member list", currentMemberList.toArray());

	}

	public Date parseDateFromString(String dateString) throws RuntimeException {
		SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
		try {
			Date date = sdf.parse(dateString);
			return date;
		} catch (ParseException e) {
			throw new InputException("The date provided isn't in the correct format: dd/MM/yyyy");
		}

	}
}
