package superapp.superappobjects;

import superapp.users.UserIdBoundary;

public class CreatedBy {
	private UserIdBoundary userid;
	public CreatedBy() {};
	public CreatedBy(UserIdBoundary userid) {
		this.userid = userid;
	}

	public UserIdBoundary getUserid() {
		return userid;
	}

	public void setUserid(UserIdBoundary userid) {
		this.userid = userid;
	}

	@Override
	public String toString() {
		return "CreatedBy [userid=" + userid + "]";
	}
	
}
