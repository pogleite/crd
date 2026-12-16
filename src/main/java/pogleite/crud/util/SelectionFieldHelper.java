package pogleite.crud.util;

import pogleite.crud.annotation.CrudSelectionField;
import pogleite.crud.annotation.filter.CrudSelectionFilter;
import pogleite.crud.model.SelectionFieldItem;

import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

public class SelectionFieldHelper {

	public static <T> List<SelectionFieldItem<T>> enumToSelectionFieldItemList(Class<T> clazz, ResourceBundle bundle) {
	
		if (!clazz.isEnum()) {
			throw new IllegalArgumentException();
		}
		T[] values = clazz.getEnumConstants();
		
		List<SelectionFieldItem<T>> result = new ArrayList<SelectionFieldItem<T>>();
		
		for(T v : values) {
			SelectionFieldItem<T> item = new SelectionFieldItem<>();
			String labelKey=clazz.getSimpleName()+"."+v.toString();
			if (bundle != null) {
				try {
					item.setLabel(bundle.getString(labelKey));
				} catch (Exception e) {
					item.setLabel(v.toString());
				}
			} else {
				item.setLabel(v.toString());
			}
			item.setValue(v);
			result.add(item);
		}
		return result;
	}

	public static List<SelectionFieldItem> selectionFieldItemsFromAnnotation(CrudSelectionField annotation) {
		List<SelectionFieldItem> result = new ArrayList<>();

		for (int i=0; i < annotation.labels().length; i++) {
			String label = annotation.labels()[i];
			Object value = null;
			if (annotation.valuesStr().length > 0) {
				value = annotation.valuesStr()[i];
			} else if (annotation.valuesInt().length > 0) {
				value = annotation.valuesInt()[i];
			} else if (annotation.valuesLong().length > 0) {
				value = annotation.valuesLong()[i];
			} else if (annotation.valuesDouble().length > 0) {
				value = annotation.valuesDouble()[i];
			} else if (annotation.valuesFloat().length > 0) {
				value = annotation.valuesFloat()[i];
			} else if (annotation.valuesBoolean().length > 0) {
				value = annotation.valuesBoolean()[i];
			}
			SelectionFieldItem item = new SelectionFieldItem();
			item.setLabel(label);
			item.setValue(value);
			result.add(item);

		}
		return result;
	}

    public static List<SelectionFieldItem<Boolean>> booleanToSelectionFieldItemList(ResourceBundle bundle) {
		List<SelectionFieldItem<Boolean>> result = new ArrayList<SelectionFieldItem<Boolean>>();

		SelectionFieldItem<Boolean> trueItem = new SelectionFieldItem<>();
		trueItem.setLabel(bundle.getString("true"));
		trueItem.setValue(true);
		result.add(trueItem);

		SelectionFieldItem<Boolean> falseItem = new SelectionFieldItem<>();
		falseItem.setLabel(bundle.getString("false"));
		falseItem.setValue(false);
		result.add(falseItem);

		return result;
    }


//	public static List selectionFieldItemsFromAnnotationFilter(CrudSelectionFilter annotation) {
//		List<SelectionFieldItem> result = new ArrayList<>();
//
//		for (int i=0; i < annotation.labels().length; i++) {
//			String label = annotation.labels()[i];
//			Object value = null;
//			if (annotation.valuesStr().length > 0) {
//				value = annotation.valuesStr()[i];
//			} else if (annotation.valuesInt().length > 0) {
//				value = annotation.valuesInt()[i];
//			} else if (annotation.valuesLong().length > 0) {
//				value = annotation.valuesLong()[i];
//			} else if (annotation.valuesDouble().length > 0) {
//				value = annotation.valuesDouble()[i];
//			} else if (annotation.valuesFloat().length > 0) {
//				value = annotation.valuesFloat()[i];
//			} else if (annotation.valuesBoolean().length > 0) {
//				value = annotation.valuesBoolean()[i];
//			}
//			SelectionFieldItem item = new SelectionFieldItem();
//			item.setLabel(label);
//			item.setValue(value);
//			result.add(item);
//		}
//		return result;
//	}
}
