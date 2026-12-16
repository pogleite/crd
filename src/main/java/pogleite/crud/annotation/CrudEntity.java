package pogleite.crud.annotation;

import pogleite.crud.model.ListViewType;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface CrudEntity {

    public String name() default "";

    public String baseUrl() default "";

    public String label() default "";

    public ListViewType desktopListViewType() default ListViewType.TABLE;

    public ListViewType mobileListViewType() default ListViewType.CARD;

    public boolean addNew() default true;
}
