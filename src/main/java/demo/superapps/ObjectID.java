package demo.superapps;

public class ObjectID {
	private String superApp;
	private String id;
	public ObjectID() {}
	
	public ObjectID(String superApp,String id) {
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
