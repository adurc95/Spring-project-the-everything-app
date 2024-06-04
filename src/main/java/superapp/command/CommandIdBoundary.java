package superapp.command;

public class CommandIdBoundary {
	private String superApp;
	private String miniApp;
	private String id;

	public CommandIdBoundary() {

	}

	public CommandIdBoundary(String superApp,String miniApp,String id) {
		this.setSuperApp(superApp);
		this.setMiniApp(miniApp);
		this.setId(id);

	}

	public String getSuperApp() {
		return superApp;
	}

	public void setSuperApp(String superApp) {
		this.superApp = superApp;
	}

	public String getMiniApp() {
		return miniApp;
	}

	public void setMiniApp(String miniApp) {
		this.miniApp = miniApp;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	@Override
	public String toString() {
		return "CommandIdBoundary [superApp=" + superApp + ", miniApp=" + miniApp + ", id=" + id + "]";
	}

}
