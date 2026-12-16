package pogleite.crud.model;

import javax.persistence.Column;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@javax.persistence.Entity(name = "AutocompleteField")
@Getter
@Setter
@ToString
public class AutocompleteField extends Field {


	@Column(name="load_item_url")
	private String searchUrl;
	
	private String loadByIdUrl;
	
	private String searchContentField;
	
	private String valueField;
	
	private String labelField;
	


//	public String getIdField() {
//		return valueField;
//	}
//
//	public void setIdField(String idField) {
//		this.valueField = idField;
//	}
//
//	public String getPresentationField() {
//		return labelField;
//	}
//
//	public void setPresentationField(String presentationField) {
//		this.labelField = presentationField;
//	}
	
	
	
	
	
}
