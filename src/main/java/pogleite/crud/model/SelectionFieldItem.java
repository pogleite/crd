package pogleite.crud.model;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(callSuper = true)
public class SelectionFieldItem<T> {

	
	private String label;
	
	private T value;
	
}
