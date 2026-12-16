package pogleite.crud.model;

import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.JoinColumn;
import javax.persistence.OneToMany;
import javax.persistence.OrderBy;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@javax.persistence.Entity(name = "SelectionField")
@Getter
@Setter
@ToString(callSuper = true)
public class JPASelectionField extends Field {


	@OneToMany(cascade = CascadeType.ALL)
	@JoinColumn(name = "crd_field_id")
	@OrderBy("presentationOrder")
	private List<JPASelectionFieldItem> itens;
	
	@Column(name="load_item_url")
	private String loadItemUrl;
	
	private String valueField;
	
	private String labelField;
	
}
