package pogleite.crud;

import java.util.ListResourceBundle;
import java.util.Map;
import java.util.ResourceBundle;

/**
 * ResourceBundles em memória para os testes.
 */
public final class TestBundles {

    private TestBundles() {
    }

    public static ResourceBundle of(Map<String, String> entries) {
        Object[][] contents = entries.entrySet().stream()
                .map(e -> new Object[]{e.getKey(), e.getValue()})
                .toArray(Object[][]::new);
        return new ListResourceBundle() {
            @Override
            protected Object[][] getContents() {
                return contents;
            }
        };
    }

    public static ResourceBundle empty() {
        return of(Map.of());
    }

    /** Bundle com as chaves exigidas para campos Boolean. */
    public static ResourceBundle withBooleans() {
        return of(Map.of("true", "Sim", "false", "Não"));
    }
}
