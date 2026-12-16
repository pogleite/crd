package pogleite.crud.exception;

import java.util.ArrayList;
import java.util.List;

public class CrudErrorResponse {

	private String message;
	
	private List<CrudError> errors = new ArrayList<>();

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public List<CrudError> getErrors() {
		return errors;
	}

	public void setErrors(List<CrudError> errors) {
		this.errors = errors;
	}

	public void addError(CrudError error) {
		errors.add(error);
	}
	
	
}
