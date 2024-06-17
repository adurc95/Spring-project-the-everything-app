package exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(code = HttpStatus.UNAUTHORIZED)
public class unauthorizedException extends RuntimeException {
 static final long serialVersionUID = 1727463846876787902L;

	public unauthorizedException() {
		super();
	}

	public unauthorizedException(String message) {
		super(message);
		
	}

	public unauthorizedException(Throwable cause) {
		super(cause);
		
	}

	public unauthorizedException(String message, Throwable cause) {
		super(message, cause);
		
	}

	

}
