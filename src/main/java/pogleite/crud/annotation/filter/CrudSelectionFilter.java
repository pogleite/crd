package pogleite.crud.annotation.filter;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface CrudSelectionFilter {

    public String[] labels() default {};
    public String[] valuesStr() default {};
    public int[] valuesInt() default {};
    public long[] valuesLong() default {};
    public double[] valuesDouble() default {};
    public float[] valuesFloat() default {};
    public boolean[] valuesBoolean() default {};

}
