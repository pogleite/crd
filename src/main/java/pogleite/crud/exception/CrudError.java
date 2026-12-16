package pogleite.crud.exception;

public class CrudError {
	
	private String code;
	
	private String message;

	private Object[] params;

	public CrudError(String code) {
		this.code = code;
	}
	
	public CrudError(String code, String message) {
		this.code = code;
		this.message = message;
	}

	public CrudError(String code, String message, Object... params) {
		this.code = code;
		this.message = message;
		this.params = params;
	}

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public Object[] getParams() {
		return params;
	}

	public void setParams(Object[] params) {
		this.params = params;
	}

}
