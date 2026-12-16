package pogleite.crud;

import pogleite.crud.annotation.*;
import pogleite.crud.model.*;
import pogleite.crud.util.SelectionFieldHelper;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.lang.reflect.ParameterizedType;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class CrudFactory {

    public static pogleite.crud.model.Entity createEntity(Class<?> clazzFields, Class<?> clazzFilters) {
        return createEntity(clazzFields, clazzFilters, null);
    }

    public static pogleite.crud.model.Entity createEntity(Class<?> clazzFields, Class<?> clazzFilters, ResourceBundle bundle) {
        pogleite.crud.model.Entity result = null;
        if (clazzFields.isAnnotationPresent(CrudEntity.class)) {
            result = new pogleite.crud.model.Entity();

            CrudEntity annotation = clazzFields.getAnnotation(CrudEntity.class);
            result.setName(getEntityName(clazzFields, annotation));
            result.setLabel(getEntityLabel(clazzFields, annotation, bundle));
            result.setBaseUrl(annotation.baseUrl());
            result.setDesktopListViewType(annotation.desktopListViewType());
            result.setMobileListViewType(annotation.mobileListViewType());
            result.setAddNew(annotation.addNew());

            result.setFields(createFields(clazzFields, bundle));

            if (clazzFilters != null) {
                result.setFilters(createFields(clazzFilters, bundle));
            } else {
                result.setFilters(new ArrayList<>());
            }
            
            result.setSortOptions(createSortOptions(clazzFields));


        }

        return result;
    }



    private static List<SortOption> createSortOptions(Class<?> clazz) {
        List<SortOption> result = null;

        if (clazz.isAnnotationPresent(CrudSortOptions.class)) {
            result = new ArrayList<>();
            CrudSortOptions annotation = clazz.getAnnotation(CrudSortOptions.class);
            for (int i = 0; i < annotation.labels().length; i++) {
                SortOption sortOption = new SortOption();
                sortOption.setLabel(annotation.labels()[i]);
                sortOption.setParam(annotation.params()[i]);
                result.add(sortOption);
            }
        }
        return result;
    }

    public static List<Field> createFields(Class<?> clazz, ResourceBundle bundle) {
        List<Field> fields = new ArrayList<>();

        Class[] ignoreClasses = new Class[0];
        if (clazz.isAnnotationPresent(CrudIgnoreClasses.class)) {
            ignoreClasses= clazz.getAnnotation(CrudIgnoreClasses.class).classes();
        }


        for (java.lang.reflect.Field f : getAllFields(clazz, ignoreClasses)) {
            if(f.isAnnotationPresent(pogleite.crud.annotation.CrudIgnore.class)) {
                continue;
            }
            CrudField annotation = f.getAnnotation(CrudField.class);

            FieldType type = getType(f);
            Field field = createFieldByType(type);

            field.setName(f.getName());
            field.setLabel(getFieldLabel(f, annotation, bundle));
            field.setPlaceHolder(annotation!=null?annotation.placeHolder():"");
            field.setMask(annotation!=null?(annotation.mask().equals(CrudField.DEFAULT_STRING_VALUE)?null:annotation.mask()):"");
            field.setEditable(annotation!=null?annotation.editable():true);
            field.setHideOnMobile(annotation!=null?annotation.hideOnMobile():false);
            field.setMandatory(annotation!=null?annotation.mandatory():false);
            field.setMandatoryAsFilter(annotation!=null?annotation.mandatoryAsFilter():false);
            field.setMaxLength(annotation!=null?(annotation.maxLength()==-1?null:annotation.maxLength()):null);
            field.setPresentationOrder(annotation!=null?(annotation.presentationOrder()==-1?null:annotation.presentationOrder()):null);
            field.setReadOnly(annotation!=null?annotation.readOnly():false);
            field.setShowOnResult(annotation!=null?annotation.showOnResult():false);
            field.setTemplate(annotation!=null?(annotation.template()==""?null:(annotation.template().equals(CrudField.DEFAULT_STRING_VALUE)?null:annotation.template())):null);

            fillDefaultValue(field, annotation);


            if(field instanceof SelectionField) {

//                System.out.println("OwnerType : " + ((ParameterizedType)f.getGenericType()).getOwnerType());
//                System.out.println("RawType : " + ((ParameterizedType)f.getGenericType()).getRawType());
//                System.out.println("ActualTypeArguments : " + ((Class)((ParameterizedType)f.getGenericType()).getActualTypeArguments()[0]).isEnum());
//                System.out.println("f.getGenericType().getClass() : " + f.getGenericType().);
//                System.out.println("f.getGenericType().getClass().isEnum() : " + f.getGenericType().getClass().isEnum());

                SelectionField selectionField = (SelectionField) field;


                if (f.isAnnotationPresent(CrudSelectionField.class)) {
                    CrudSelectionField itensAnnotation = f.getAnnotation(CrudSelectionField.class);

                    if (itensAnnotation.labels().length >0) {
                        // A anotação definiu uma lista de opções "hardcoded"
                        List items = SelectionFieldHelper.selectionFieldItemsFromAnnotation(itensAnnotation);
                        selectionField.setItens(items);
                    } else if (itensAnnotation.loadByIdUrl() != null && !itensAnnotation.loadByIdUrl().equals("")) {
                        // A anotação definiu uma URL para carregar as opções
                        selectionField.setLoadByIdUrl(itensAnnotation.loadByIdUrl());
                        selectionField.setLabelField(itensAnnotation.labelField());
                        selectionField.setValueField(itensAnnotation.valueField());
                        selectionField.setSearchUrl(itensAnnotation.searchUrl());
                        selectionField.setSearchContentField(itensAnnotation.searchContentField());


                    }

                } else if(f.getType().isEnum()) {
                    List items  = SelectionFieldHelper.enumToSelectionFieldItemList(f.getType(), bundle);
                    selectionField.setItens(items);
                } else if (f.getType().equals(Boolean.class)) {
                    List items = SelectionFieldHelper.booleanToSelectionFieldItemList(bundle);
                    selectionField.setItens(items);
                } else if(f.getGenericType() != null ) {

                    if (((Class)((ParameterizedType)f.getGenericType()).getActualTypeArguments()[0]).isEnum()) {
                        List items  = SelectionFieldHelper.enumToSelectionFieldItemList(((Class)((ParameterizedType)f.getGenericType()).getActualTypeArguments()[0]), bundle);
                        selectionField.setItens(items);
                    }

                }
            }

            if (field instanceof AutocompleteField) {
                	AutocompleteField autocompleteField = (AutocompleteField) field;
                	if (f.isAnnotationPresent(CrudAutoCompleteField.class)) {
                		CrudAutoCompleteField autocompleteAnnotation = f.getAnnotation(CrudAutoCompleteField.class);
                		autocompleteField.setSearchUrl(autocompleteAnnotation.searchUrl());
                        autocompleteField.setLoadByIdUrl(autocompleteAnnotation.loadByIdUrl());
                		autocompleteField.setValueField(autocompleteAnnotation.valueField());
                		autocompleteField.setLabelField(autocompleteAnnotation.labelField());
                        autocompleteField.setSearchContentField(autocompleteAnnotation.searchContentField());
                	}
            }

            if (field instanceof ComplexField) {
                if (f.isAnnotationPresent(CrudComplexField.class)) {
                    ComplexField complexField = (ComplexField) field;
                    complexField.setFields(createFields(f.getType(), bundle));
                }
            }


            if (field instanceof FileField) {
            	if (f.isAnnotationPresent(CrudFileField.class)) {
            		CrudFileField fileAnnotation = f.getAnnotation(CrudFileField.class);
            		FileField fileField = (FileField) field;
            		fileField.setBase64Field(fileAnnotation.base64Field());
            		fileField.setMaxFileSize(fileAnnotation.maxFileSize()==-1?null:fileAnnotation.maxFileSize());
            		fileField.setFileExtensions(fileAnnotation.fileExtensions());
            	}
            }

            if (field instanceof ImageField) {
            	if (f.isAnnotationPresent(CrudImageField.class)) {
            		CrudImageField imageAnnotation = f.getAnnotation(CrudImageField.class);
            		ImageField imageField = (ImageField) field;
            		imageField.setBase64Field(imageAnnotation.base64Field());
            		imageField.setMaxFileSize(imageAnnotation.maxFileSize()==-1?null:imageAnnotation.maxFileSize());
            		imageField.setFileExtensions(imageAnnotation.fileExtensions());
                    imageField.setMaxHeight(imageAnnotation.maxHeight()==-1?null:imageAnnotation.maxHeight());
                    imageField.setMaxWidth(imageAnnotation.maxWidth()==-1?null:imageAnnotation.maxWidth());
            	}
            }

            if (field instanceof ListOfEntitiesField) {
                if (f.isAnnotationPresent(CrudListOfEntitities.class)) {

                    CrudListOfEntitities listoOfEntityAnnotation = f.getAnnotation(CrudListOfEntitities.class);
                    Class c = ((Class)((ParameterizedType)f.getGenericType()).getActualTypeArguments()[0]);
                    ListOfEntitiesField listOfEntitiesField = (ListOfEntitiesField) field;
                    listOfEntitiesField.setEntity(createEntity(c, null, bundle));

                    listOfEntitiesField.setMaxElements(listoOfEntityAnnotation.maxElements()==-1?null:listoOfEntityAnnotation.maxElements());

                }
            }


            fields.add(field);
        }
        return fields;
    }

    private static String getEntityName(Class clazz, CrudEntity annotation) {
        String name = annotation.name();
        return (name != null && !name.isEmpty()) ? name : clazz.getSimpleName();
    }

    private static String getEntityLabel(Class clazz, CrudEntity annotation, ResourceBundle bundle) {
        // Tenta buscar um label no ResourceBundle usando a convenção "EntityName.fieldName"
        String resourceKey = "crud."+clazz.getSimpleName();

        if (bundle.containsKey(resourceKey)) {
            return bundle.getString(resourceKey);
        } else {
            return annotation.label();
        }


    }

    private static String getFieldLabel(java.lang.reflect.Field f, CrudField annotation, ResourceBundle bundle) {

        // Tenta buscar um label no ResourceBundle usando a convenção "EntityName.fieldName"
        String resourceKey = "crud."+f.getDeclaringClass().getSimpleName() + "." + f.getName();

        if (bundle.containsKey(resourceKey)) {
            return bundle.getString(resourceKey);
        } else {
            return annotation != null ? (annotation.label().equals(CrudField.DEFAULT_STRING_VALUE) ? f.getName() : annotation.label()) : f.getName();
        }
    }

    private static void fillDefaultValue(Field field, CrudField annotation) {
        if (annotation==null || annotation.defaultValue().equals(CrudField.DEFAULT_STRING_VALUE)) {
            return;
        }
        FieldType type = field.getType();
        switch (type) {
            case STRING:
            case TEXT:
            case MARKDOWN:
                field.setDefaultValue(annotation.defaultValue());
                break;

            case INTEGER:
                field.setDefaultValue(Integer.valueOf(annotation.defaultValue()));
                break;
            case FLOAT:
                field.setDefaultValue(Float.valueOf(annotation.defaultValue()));
                break;

            case DATE:
                LocalDate d = LocalDate.parse(annotation.defaultValue(), DateTimeFormatter.ISO_DATE);
                field.setDefaultValue(d);
                break;
            case DATE_TIME:
                Date dt = Date.from(ZonedDateTime.parse(annotation.defaultValue(), DateTimeFormatter.ISO_DATE_TIME).toInstant());
                field.setDefaultValue(dt);
                break;

            case TIME:
                LocalTime t = LocalTime.parse(annotation.defaultValue(), DateTimeFormatter.ISO_TIME);
                field.setDefaultValue(t);
                break;

            default:
                throw new IllegalArgumentException("Tipo de campo não suportado para valor padrão: " + type);
        }



    }


    private static Field createFieldByType(FieldType type) {
        Field f = null;
        switch (type) {
            case STRING:
            case TEXT:
            case MARKDOWN:
            case INTEGER:
            case FLOAT:
            case DATE:
            case DATE_TIME:
            case TIME:
                f = new Field();
                break;
            case SIMPLE_SELECTION:
                f = new SelectionField<>();
                break;
            case MULTIPLE_SELECTION:
                f = new SelectionField<>();
                break;
            case AUTOCOMPLETE:
                f = new AutocompleteField();
                break;
            case COMPLEX:
                f = new ComplexField();
                break;
            case FILE:
                f = new FileField();
                break;
            case IMAGE:
                f = new ImageField();
                break;

            case LIST_OF_ENTITIES:
                f = new ListOfEntitiesField();
                break;
            default:
                f = new Field();
        }
        f.setType(type);
        return f;
    }

    private static FieldType getType(java.lang.reflect.Field f) {


        FieldType type = getAnnotationType(f);

        if (type == null) {
            if (f.isAnnotationPresent(CrudImageField.class)) {
                type = (FieldType.IMAGE);
            } else if (f.isAnnotationPresent(CrudFileField.class)) {
                type = (FieldType.FILE);
            } else if (f.isAnnotationPresent(CrudComplexField.class)) {
                type = (FieldType.COMPLEX);
            } else if (f.isAnnotationPresent(CrudListOfEntitities.class)) {
                type = (FieldType.LIST_OF_ENTITIES);
            } else if (f.isAnnotationPresent(CrudAutoCompleteField.class)) {
                type = (FieldType.AUTOCOMPLETE);
            } else if (f.isAnnotationPresent(CrudSelectionField.class)) {
                type = (FieldType.SIMPLE_SELECTION);
            } else if (f.getType() != null && f.getType().equals(String.class)) {
                type = (FieldType.STRING);
            } else if (f.getType() != null && f.getType().equals(Integer.class)) {
                type = (FieldType.INTEGER);
            } else if (f.getType() != null && f.getType().equals(Long.class)) {
                type = (FieldType.INTEGER);
            } else if (f.getType() != null && f.getType().equals(Float.class)) {
                type = (FieldType.FLOAT);
            } else if (f.getType() != null && f.getType().equals(Double.class)) {
                type = (FieldType.FLOAT);
            } else if (f.getType() != null && f.getType().equals(Date.class)) {
                type = (FieldType.DATE_TIME);
            } else if (f.getType() != null && f.getType().equals(LocalTime.class)) {
                type = (FieldType.TIME);
            } else if (f.getType() != null && f.getType().equals(LocalDate.class)) {
                type = (FieldType.DATE);
            } else if (f.getType() != null && f.getType().equals(Boolean.class)) {
                type = (FieldType.SIMPLE_SELECTION);
            } else if (f.getType() != null && f.getType().isEnum()) {
                type = (FieldType.SIMPLE_SELECTION);
            } else if (f.getType() != null && f.getType().isAssignableFrom(List.class)) {
                type = (FieldType.MULTIPLE_SELECTION);
            } else {
                type = (FieldType.UNDEFINED);
            }
        }
        return type;
    }

    private static FieldType getAnnotationType(java.lang.reflect.Field f) {
        FieldType type = null;
//        if (clazz.equals(CrudField.class)) {
            CrudField annotation = f.getAnnotation(CrudField.class);
            if (annotation !=null && ! annotation.type().equals(FieldType.UNDEFINED)) {
                type = annotation.type();
            }
//        } else if (clazz.equals(CrudFilter.class)) {
//            CrudFilter annotation = f.getAnnotation(CrudFilter.class);
//            if (annotation !=null && ! annotation.type().equals(FieldType.UNDEFINED)) {
//                type =  annotation.type();
//            }
//        }
        return type;
    }

    private static List<java.lang.reflect.Field> getAllFields(Class clazz, Class[] ignoreClasses) {
        if (clazz == null || Arrays.asList(ignoreClasses).contains(clazz)) {
            return Collections.emptyList();
        }

        List<java.lang.reflect.Field> result = new ArrayList<>(getAllFields(clazz.getSuperclass(), ignoreClasses));
        List<java.lang.reflect.Field> fields = Arrays.asList(clazz.getDeclaredFields());

        result.addAll(fields);
        return result;
    }



    static class Person {

//        @CrudComplexField
//        private Address address;
//
//        @CrudIgnore
//        private String aux;
//
//        @CrudSelectionField(
//                labels = {"Brasil", "Argentina", "Uruguai"},
//                valuesStr = {"BR", "AR", "UR"}
//        )
//        private String pais;
//
//        @CrudField(label = "Nome", placeHolder = "Informe o nome")
//        private String name;

        private List<Gender> genders;


    }

    static enum Gender {
        MALE, FEMALE;
    }

    @CrudEntity(label = "Usuario", baseUrl = "/user")
    @Getter
    @Setter
    @CrudSortOptions(labels = {"Nome", "Login"}, params = {"sortField=name&order=ASC", "sortField=login&order=ASC"})
    @CrudIgnoreClasses(classes = {Person.class})
    static class User extends Person {

//        @CrudField(label = "login", placeHolder = "Informe o login", mask = ".*@.*")
//    	private String login;
//
//        private Date birthDate;


        @CrudField(label="Endereços")
        @CrudListOfEntitities(maxElements = 5)
        private List<Address> addresses;

    }

    @Getter
    @Setter
    @CrudEntity(label = "Endereço", baseUrl = "/address")
    static class Address {
        private String street;

        private String city;
    }

    @Getter
    @Setter
    static class PersonFilter {
        private String term;
    }

    public static void main(String[] args) {

        CrudFactory crudFactory = new CrudFactory();
        pogleite.crud.model.Entity entity = crudFactory.createEntity(User.class, PersonFilter.class);

        System.out.println(entity);
    }
}
