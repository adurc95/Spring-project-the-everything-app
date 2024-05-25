package demo.command;

public class TargetObjectBoundary {
	private ObjectId objectId;
    
	public TargetObjectBoundary() {
		
	}
	 
		public TargetObjectBoundary(String superApp, String id) {
			objectId = new ObjectId(superApp,id);
		}

	public ObjectId getObjectId() {
		return objectId;
	}

	public void setObjectId(ObjectId objectId) {
		this.objectId.setId(objectId.getId());
		this.objectId.setSuperapp(objectId.getSuperapp());
	}

	@Override
	public String toString() {
		return "TargetObjectBoundary [objectId=" + objectId + "]";
	}
	
	

}
