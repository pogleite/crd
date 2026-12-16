package pogleite.crud.util;

import pogleite.crud.TestBundles;
import pogleite.crud.annotation.CrudSelectionField;
import pogleite.crud.model.SelectionFieldItem;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class SelectionFieldHelperTest {

    enum Status {ATIVO, INATIVO}

    @SuppressWarnings("unused")
    static class Fixture {
        @CrudSelectionField(labels = {"Um", "Dois"}, valuesInt = {1, 2})
        Integer ints;

        // valuesStr tem precedência sobre os demais arrays de valores
        @CrudSelectionField(labels = {"A"}, valuesStr = {"a"}, valuesInt = {9})
        String strAndInt;

        @CrudSelectionField(labels = {"Sem valor"})
        String labelsOnly;
    }

    private static CrudSelectionField annotation(String fieldName) throws NoSuchFieldException {
        return Fixture.class.getDeclaredField(fieldName).getAnnotation(CrudSelectionField.class);
    }

    @Test
    void enumItemsUseBundleLabelAndFallBackToConstantName() {
        var bundle = TestBundles.of(Map.of("Status.ATIVO", "Ativo"));

        List<SelectionFieldItem<Status>> items = SelectionFieldHelper.enumToSelectionFieldItemList(Status.class, bundle);

        assertEquals(2, items.size());
        assertEquals("Ativo", items.get(0).getLabel());
        assertEquals(Status.ATIVO, items.get(0).getValue());
        assertEquals("INATIVO", items.get(1).getLabel(), "chave ausente no bundle deve cair no nome da constante");
    }

    @Test
    void enumItemsWithNullBundleUseConstantName() {
        List<SelectionFieldItem<Status>> items = SelectionFieldHelper.enumToSelectionFieldItemList(Status.class, null);

        assertEquals(List.of("ATIVO", "INATIVO"), items.stream().map(SelectionFieldItem::getLabel).toList());
    }

    @Test
    void enumItemsRejectNonEnumClass() {
        assertThrows(IllegalArgumentException.class,
                () -> SelectionFieldHelper.enumToSelectionFieldItemList(String.class, null));
    }

    @Test
    void annotationItemsPairLabelsWithTypedValues() throws Exception {
        List<SelectionFieldItem> items = SelectionFieldHelper.selectionFieldItemsFromAnnotation(annotation("ints"));

        assertEquals(2, items.size());
        assertEquals("Dois", items.get(1).getLabel());
        assertEquals(2, items.get(1).getValue());
        assertInstanceOf(Integer.class, items.get(1).getValue());
    }

    @Test
    void annotationItemsPreferStringValues() throws Exception {
        List<SelectionFieldItem> items = SelectionFieldHelper.selectionFieldItemsFromAnnotation(annotation("strAndInt"));

        assertEquals("a", items.get(0).getValue());
    }

    @Test
    void annotationItemsWithoutValuesHaveNullValue() throws Exception {
        List<SelectionFieldItem> items = SelectionFieldHelper.selectionFieldItemsFromAnnotation(annotation("labelsOnly"));

        assertEquals(1, items.size());
        assertNull(items.get(0).getValue());
    }

    @Test
    void booleanItemsAreTrueThenFalseWithBundleLabels() {
        List<SelectionFieldItem<Boolean>> items = SelectionFieldHelper.booleanToSelectionFieldItemList(TestBundles.withBooleans());

        assertEquals(2, items.size());
        assertEquals("Sim", items.get(0).getLabel());
        assertEquals(Boolean.TRUE, items.get(0).getValue());
        assertEquals("Não", items.get(1).getLabel());
        assertEquals(Boolean.FALSE, items.get(1).getValue());
    }
}
