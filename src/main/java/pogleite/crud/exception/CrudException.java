package pogleite.crud.exception;

public class CrudException extends Exception {
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	private CrudErrorResponse errorResponse;

	public CrudException() {
		super();
	}

	public CrudException(String message, Throwable cause) {
		super(message, cause);
	}

	public CrudException(String message) {
		super(message);
	}

	public CrudException(Throwable cause) {
		super(cause);
	}
	
	public CrudException(CrudError error) {
		this(error, null);
		
	}
	
	public CrudException(CrudError error, Throwable cause) {
		super(error.getCode(), cause);
		errorResponse = new CrudErrorResponse();
		errorResponse.addError(error);
		
	}
	
	public CrudException(CrudErrorResponse errorResponse) {
		super();
		this.errorResponse = errorResponse;
	}

	public CrudException(CrudErrorResponse errorResponse, String message, Throwable cause) {
		super(message, cause);
		this.errorResponse = errorResponse;
	}

	public CrudException(CrudErrorResponse errorResponse, String message) {
		super(message);
		this.errorResponse = errorResponse;
	}

	public CrudException(CrudErrorResponse errorResponse, Throwable cause) {
		super(cause);
		this.errorResponse = errorResponse;
	}

	public CrudErrorResponse getErrorResponse() {
		return errorResponse;
	}

	public void setErrorResponse(CrudErrorResponse errorResponse) {
		this.errorResponse = errorResponse;
	}

}
