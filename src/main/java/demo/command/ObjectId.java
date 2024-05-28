package demo.command;

public class ObjectId {
	private String superapp;
	private String id;

	public ObjectId() {

	}

	public ObjectId(String superapp, String id) {
		this.setSuperApp(superapp);
		this.setId(id);

	}

	public String getSuperApp() {
		return superapp;
	}

	public void setSuperApp(String superapp) {
		this.superapp = superapp;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	@Override
	public String toString() {
		return "ObjectId [superapp=" + superapp + ", id=" + id + "]";
	}

}
