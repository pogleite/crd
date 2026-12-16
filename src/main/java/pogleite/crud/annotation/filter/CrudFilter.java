package pogleite.crud.annotation.filter;

import pogleite.crud.model.FieldType;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface CrudFilter {

    public static final String DEFAULT_STRING_VALUE = "%%DEFAULT_STRING_VALUE%%";

    public String label() default DEFAULT_STRING_VALUE;

    public String mask() default DEFAULT_STRING_VALUE;

    public String placeHolder() default "";

    public boolean editable() default true;

    public boolean mandatoryAsFilter() default false;

    public boolean mandatory() default false;

    public int presentationOrder() default -1;

    public boolean readOnly() default false;

    public int maxLength() default -1;

    public FieldType type() default FieldType.UNDEFINED;

}
