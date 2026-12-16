package pogleite.crud.model;

import lombok.*;

import javax.persistence.MappedSuperclass;
import javax.persistence.Transient;

@javax.persistence.Entity(name = "FileField")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(callSuper = true)
public class FileField extends Field {

	private Long maxFileSize;
	
	private String fileExtensions;

	private String base64Field;
}
