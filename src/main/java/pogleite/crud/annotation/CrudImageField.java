package pogleite.crud.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface CrudImageField {

    public int maxWidth() default -1;

    public int maxHeight() default -1;

    public String base64Field() default "";

    public long maxFileSize() default -1;

    public String fileExtensions() default "";
}
