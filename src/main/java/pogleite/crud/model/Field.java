package pogleite.crud.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonSubTypes.Type;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import lombok.*;
import org.hibernate.annotations.DiscriminatorFormula;

import javax.persistence.*;

@Getter
@Setter
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
@javax.persistence.Entity(name = "Field")
@Table(name="crd_field")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
//@DiscriminatorColumn(name ="type")
@DiscriminatorFormula("case "
						+ " when type in ('STRING', 'TEXT', 'INTEGER', 'FLOAT', 'DATE', 'DATE_TIME', 'DESCRIPTION') then 'Field' "
						+ " when type in ('SIMPLE_SELECTION', 'MULTIPLE_SELECTION') then 'SelectionField' "
						+ " when type in ('AUTOCOMPLETE') then 'AutocompleteField' "
						+ " when type in ('FILE') then 'FileField' "
						+ " when type in ('IMAGE') then 'ImageField' "
						+ " end")

@JsonTypeInfo(
		  use = JsonTypeInfo.Id.NAME, 
		  include = JsonTypeInfo.As.EXISTING_PROPERTY, 
		  property = "type",
		  visible = true)

@JsonSubTypes({ 
    @Type(value = Field.class, name = "STRING"),
    @Type(value = Field.class, name = "TEXT"),
    @Type(value = Field.class, name = "INTEGER"),
    @Type(value = Field.class, name = "FLOAT"),
    @Type(value = Field.class, name = "DATE"),
    @Type(value = Field.class, name = "DATE_TIME"),
	@Type(value = Field.class, name = "DESCRIPTION"),

  
    @Type(value = JPASelectionField.class, name = "SIMPLE_SELECTION") ,
    @Type(value = JPASelectionField.class, name = "MULTIPLE_SELECTION") ,
    @Type(value = AutocompleteField.class, name = "AUTOCOMPLETE") ,
	@Type(value = FileField.class, name = "FILE") ,
	@Type(value = ImageField.class, name = "IMAGE") ,
})
@JsonIgnoreProperties(ignoreUnknown = true, value = {"hibernateLazyInitializer", "handler"})
public class Field {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name="id")
	private Long id;
	
	private String name;
	
	private String label;
	
	private String placeHolder;
	
	@Transient
	private String mask;
	
	@Enumerated(EnumType.STRING)
	private FieldType type;
	
	@Transient
	private boolean showOnResult;

	private boolean editable;
	
	@Transient
	private boolean hideOnMobile;
	
	@Transient
	private Integer maxLength;
	
	@Transient
	private boolean mandatoryAsFilter;
	
	private boolean mandatory;
	
	private Integer presentationOrder;
	
	private Boolean readOnly;
	
	private String template;

	@Transient
	private Object defaultValue;

}
