package pogleite.crud.model;

import java.util.List;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString(callSuper = true)
public class SelectionField<T> extends Field {


	private List<SelectionFieldItem<T>> itens;
	
	private String loadByIdUrl;
	
	private String valueField;
	
	private String labelField;
	
	private String searchUrl;
	
	private String searchContentField;
	
	private Boolean autocomplete;


	public String getLoadItemUrl() {
		return searchUrl;
	}
}
