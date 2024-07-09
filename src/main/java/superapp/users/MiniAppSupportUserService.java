package superapp.users;

public interface MiniAppSupportUserService extends EnhancedUsersService{
	public UserBoundary getSpecificUserForTransactions(String superApp, String email) throws RuntimeException;
}
