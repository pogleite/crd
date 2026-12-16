package pogleite.crud.model;

import java.util.List;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString(callSuper = true)
public class ComplexField extends Field {

	private List<Field> fields;
	
}
