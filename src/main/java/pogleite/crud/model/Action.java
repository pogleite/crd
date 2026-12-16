package pogleite.crud.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Action {
	
	private String label;
	
	private String icon;

	private Boolean defaultAction;
	
	private ActionType type;
	
	private String parameter;
	
	private String httpMethod;
	
	private String confirmationMessage;
	
	private String resultMessageField;

    // Define se a ação é geral para a página ou específica para cada item
    private ActionScope scope = ActionScope.ITEM;

    private String condition;

}
