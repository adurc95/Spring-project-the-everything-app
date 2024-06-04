package superapp.superappobjects;

public class ObjectId {
	private String superApp;
	private String id;
	
	public ObjectId() {
		
	}
	
	public ObjectId(String superApp,String id) {
		this.id = id;
		this.superApp = superApp;
	}
	public String getSuperApp() {
		return superApp;
	}
	public void setSuperApp(String superApp) {
		this.superApp = superApp;
	}
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	@Override
	public String toString() {
		return "ObjectID [superApp=" + superApp + ", id=" + id + "]";
	}
	
}
