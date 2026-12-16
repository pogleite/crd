package pogleite.crud.model;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@javax.persistence.Entity(name = "ImageField")
@Getter
@Setter
@ToString(callSuper = true)
public class ImageField extends FileField {

	private Integer maxWidth;
	
	private Integer maxHeight;
	
	private String base64Field;
	
}
