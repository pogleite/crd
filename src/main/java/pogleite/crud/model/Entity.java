package pogleite.crud.model;

import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToMany;
import javax.persistence.OrderBy;
import javax.persistence.Table;
import javax.persistence.Transient;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
@javax.persistence.Entity
@Table(name="crd_entity")
@JsonIgnoreProperties(ignoreUnknown = true, value = {"hibernateLazyInitializer", "handler"})
public class Entity {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name="id")
	private Long id;
	

	@Column(name="entity_name")
	private String name;

	private String baseUrl;
	
	
	private String label;
	
	@OneToMany(fetch=FetchType.EAGER, cascade={CascadeType.ALL}, orphanRemoval = true)
	@JoinColumn(name = "crd_entity_id")
	@OrderBy("presentationOrder")
	private List<Field> fields;
	

	@Transient
	private List<Field> filters;
	
	
	@Transient
	private List<Action> actions;

	@Transient
	private List<SortOption> sortOptions;

	@Transient
	private ListViewType desktopListViewType = ListViewType.TABLE;

	@Transient
	private ListViewType mobileListViewType = ListViewType.CARD;

	@Transient
	private boolean addNew = true;

}
