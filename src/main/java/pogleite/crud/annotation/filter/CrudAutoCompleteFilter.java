package pogleite.crud.annotation.filter;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface CrudAutoCompleteFilter {

    public String searchUrl() default "";

    public String loadByIdUrl() default "";

    public String searchContentField() default "";

    public String valueField() default "";

    public String labelField() default "";

}
