package pogleite.crud.model;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString(callSuper = true)
public class ListOfEntitiesField extends Field {

	private Entity entity;
	private Integer maxElements;
}
