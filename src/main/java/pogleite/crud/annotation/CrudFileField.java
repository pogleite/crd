package pogleite.crud.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface CrudFileField {

    public long maxFileSize() default -1;

    public String fileExtensions() default "";

    public String base64Field() default "";

}
