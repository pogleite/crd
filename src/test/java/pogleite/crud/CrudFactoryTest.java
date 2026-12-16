package pogleite.crud;

import pogleite.crud.annotation.*;
import pogleite.crud.model.*;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.Instant;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes focados nas partes mais sujeitas a erro do {@link CrudFactory}:
 * inferência de tipo, valores "sentinela" das anotações, conversão de defaultValue,
 * resolução de labels via ResourceBundle, herança e campos compostos.
 */
@SuppressWarnings("unused")
class CrudFactoryTest {

    // ------------------------------------------------------------------ helpers

    private static Map<String, Field> fieldsByName(Class<?> clazz, ResourceBundle bundle) {
        Map<String, Field> result = new LinkedHashMap<>();
        for (Field f : CrudFactory.createFields(clazz, bundle)) {
            result.put(f.getName(), f);
        }
        return result;
    }

    private static Field field(Class<?> clazz, String name) {
        Field f = fieldsByName(clazz, TestBundles.withBooleans()).get(name);
        assertNotNull(f, "campo não gerado: " + name);
        return f;
    }

    // ------------------------------------------------------------------ fixtures

    enum Cor {AZUL, VERDE}

    static class Tipos {
        String texto;
        Integer inteiro;
        Long longo;
        Float flutuante;
        Double duplo;
        Date dataHora;
        LocalDate data;
        LocalTime hora;
        Boolean booleano;
        Cor cor;
        List<Cor> cores;

        @CrudField(type = FieldType.TEXT)
        String descricao;

        @CrudImageField
        String foto;

        @CrudFileField
        String arquivo;

        @CrudAutoCompleteField
        Long cliente;

        @CrudSelectionField(labels = {"A"}, valuesStr = {"a"})
        String opcao;
    }

    static class Atributos {
        String semAnotacao;

        @CrudField
        String anotacaoPadrao;

        @CrudField(label = "Nome", placeHolder = "Digite", mask = "999", editable = false, hideOnMobile = true,
                mandatory = true, mandatoryAsFilter = true, maxLength = 50, presentationOrder = 3,
                readOnly = true, showOnResult = true, template = "{{nome}}")
        String completo;

    }

    static class Defaults {
        @CrudField(defaultValue = "abc")
        String texto;
        @CrudField(defaultValue = "42")
        Integer inteiro;
        @CrudField(defaultValue = "1.5")
        Double decimal;
        @CrudField(defaultValue = "2024-03-10")
        LocalDate data;
        @CrudField(defaultValue = "08:30")
        LocalTime hora;
        @CrudField(defaultValue = "2024-03-10T12:00:00Z")
        Date dataHora;
        @CrudField
        String semDefault;
    }

    static class DefaultInvalido {
        @CrudField(defaultValue = "AZUL")
        Cor cor;
    }

    static class Base {
        String id;
        String criadoPor;
    }

    static class Meio extends Base {
        String meio;
    }

    static class Filho extends Meio {
        String nome;

        @CrudIgnore
        String interno;
    }

    @CrudIgnoreClasses(classes = Meio.class)
    static class FilhoIgnorandoMeio extends Meio {
        String nome;
    }

    static class Selecoes {
        @CrudSelectionField(labels = {"Um", "Dois"}, valuesInt = {1, 2})
        Integer fixo;

        @CrudSelectionField(loadByIdUrl = "/x/{id}", searchUrl = "/x", labelField = "nome",
                valueField = "id", searchContentField = "termo")
        Long remoto;

        @CrudAutoCompleteField(searchUrl = "/c", loadByIdUrl = "/c/{id}", valueField = "id",
                labelField = "nome", searchContentField = "q")
        Long autocomplete;
    }

    static class Endereco {
        String rua;
        String cidade;
    }

    @CrudEntity(label = "Telefone")
    static class Telefone {
        String numero;
    }

    static class Compostos {
        @CrudComplexField
        Endereco endereco;

        @CrudListOfEntitities(maxElements = 3)
        List<Telefone> telefones;

        @CrudListOfEntitities
        List<Telefone> telefonesSemLimite;

        @CrudImageField(maxWidth = 100, base64Field = "fotoB64", fileExtensions = "png", maxFileSize = 1024)
        String foto;

        @CrudImageField
        String fotoPadrao;

        @CrudFileField
        String arquivoPadrao;
    }

    @CrudEntity(label = "Pedido", baseUrl = "/pedido")
    static class Pedido {
        String numero;
    }

    @CrudEntity(name = "pedidoCustom", label = "Pedido", desktopListViewType = ListViewType.CARD,
            mobileListViewType = ListViewType.TABLE, addNew = false)
    @CrudSortOptions(labels = {"Número", "Data"}, params = {"sort=numero", "sort=data"})
    static class PedidoCustom {
        String numero;
    }

    static class PedidoFiltro {
        String termo;
        Cor cor;
    }

    static class SemCrudEntity {
        String x;
    }

    // ------------------------------------------------------------------ inferência de tipo

    @Nested
    class InferenciaDeTipo {

        @ParameterizedTest(name = "{0} -> {1}")
        @CsvSource({
                "texto, STRING",
                "inteiro, INTEGER",
                "longo, INTEGER",
                "flutuante, FLOAT",
                "duplo, FLOAT",
                "dataHora, DATE_TIME",
                "data, DATE",
                "hora, TIME",
                "booleano, SIMPLE_SELECTION",
                "cor, SIMPLE_SELECTION",
                "cores, MULTIPLE_SELECTION",
                "descricao, TEXT",
                "foto, IMAGE",
                "arquivo, FILE",
                "cliente, AUTOCOMPLETE",
                "opcao, SIMPLE_SELECTION",
        })
        void tipoEhInferidoDoTipoJavaOuDaAnotacao(String nome, FieldType esperado) {
            assertEquals(esperado, field(Tipos.class, nome).getType());
        }

        @Test
        void classeDoModeloCorrespondeAoTipo() {
            Map<String, Field> fields = fieldsByName(Tipos.class, TestBundles.withBooleans());

            assertEquals(Field.class, fields.get("texto").getClass());
            assertInstanceOf(SelectionField.class, fields.get("cor"));
            assertInstanceOf(SelectionField.class, fields.get("cores"));
            assertInstanceOf(ImageField.class, fields.get("foto"));
            assertInstanceOf(FileField.class, fields.get("arquivo"));
            assertInstanceOf(AutocompleteField.class, fields.get("cliente"));
        }
    }

    // ------------------------------------------------------------------ atributos da @CrudField

    @Nested
    class AtributosDoCampo {

        @Test
        void campoSemAnotacaoRecebeValoresPadrao() {
            Field f = field(Atributos.class, "semAnotacao");

            assertEquals("semAnotacao", f.getLabel());
            assertEquals("", f.getPlaceHolder());
            assertTrue(f.isEditable());
            assertFalse(f.isMandatory());
            assertFalse(f.isShowOnResult());
            assertNull(f.getMaxLength());
            assertNull(f.getPresentationOrder());
            assertNull(f.getTemplate());
            assertNull(f.getDefaultValue());
        }

        @Test
        void valoresSentinelaDaAnotacaoViramNull() {
            Field f = field(Atributos.class, "anotacaoPadrao");

            assertEquals("anotacaoPadrao", f.getLabel(), "label padrão deve cair no nome do campo");
            assertNull(f.getMask());
            assertNull(f.getTemplate());
            assertNull(f.getMaxLength());
            assertNull(f.getPresentationOrder());
            assertNull(f.getDefaultValue());
        }

        @Test
        void valoresExplicitosSaoCopiados() {
            Field f = field(Atributos.class, "completo");

            assertAll(
                    () -> assertEquals("Nome", f.getLabel()),
                    () -> assertEquals("Digite", f.getPlaceHolder()),
                    () -> assertEquals("999", f.getMask()),
                    () -> assertFalse(f.isEditable()),
                    () -> assertTrue(f.isHideOnMobile()),
                    () -> assertTrue(f.isMandatory()),
                    () -> assertTrue(f.isMandatoryAsFilter()),
                    () -> assertEquals(50, f.getMaxLength()),
                    () -> assertEquals(3, f.getPresentationOrder()),
                    () -> assertTrue(f.getReadOnly()),
                    () -> assertTrue(f.isShowOnResult()),
                    () -> assertEquals("{{nome}}", f.getTemplate())
            );
        }
    }

    // ------------------------------------------------------------------ defaultValue

    @Nested
    class ValorPadrao {

        @Test
        void defaultValueEhConvertidoConformeOTipo() {
            Map<String, Field> f = fieldsByName(Defaults.class, TestBundles.empty());

            assertAll(
                    () -> assertEquals("abc", f.get("texto").getDefaultValue()),
                    () -> assertEquals(42, f.get("inteiro").getDefaultValue()),
                    () -> assertEquals(1.5f, f.get("decimal").getDefaultValue()),
                    () -> assertEquals(LocalDate.of(2024, 3, 10), f.get("data").getDefaultValue()),
                    () -> assertEquals(LocalTime.of(8, 30), f.get("hora").getDefaultValue()),
                    () -> assertEquals(Date.from(Instant.parse("2024-03-10T12:00:00Z")), f.get("dataHora").getDefaultValue()),
                    () -> assertNull(f.get("semDefault").getDefaultValue())
            );
        }

        @Test
        void defaultValueEmTipoNaoSuportadoLancaExcecao() {
            assertThrows(IllegalArgumentException.class,
                    () -> CrudFactory.createFields(DefaultInvalido.class, TestBundles.empty()));
        }
    }

    // ------------------------------------------------------------------ labels via ResourceBundle

    @Nested
    class Labels {

        @Test
        void labelDoBundleTemPrioridadeSobreAnotacao() {
            ResourceBundle bundle = TestBundles.of(Map.of("crud.Atributos.completo", "Nome traduzido"));

            assertEquals("Nome traduzido", fieldsByName(Atributos.class, bundle).get("completo").getLabel());
        }

        @Test
        void campoHerdadoUsaNomeDaClasseQueODeclara() {
            ResourceBundle bundle = TestBundles.of(Map.of(
                    "crud.Base.id", "Identificador",
                    "crud.Filho.id", "não deveria ser usado"));

            assertEquals("Identificador", fieldsByName(Filho.class, bundle).get("id").getLabel());
        }

        @Test
        void labelDaEntidadeVemDoBundlePeloNomeSimplesDaClasse() {
            ResourceBundle bundle = TestBundles.of(Map.of("crud.PedidoCustom", "Pedido traduzido"));

            Entity entity = CrudFactory.createEntity(PedidoCustom.class, null, bundle);

            assertEquals("Pedido traduzido", entity.getLabel());
            assertEquals("pedidoCustom", entity.getName());
        }
    }

    // ------------------------------------------------------------------ herança

    @Nested
    class Heranca {

        @Test
        void camposDaSuperclasseVemPrimeiroECrudIgnoreEhRespeitado() {
            List<String> nomes = CrudFactory.createFields(Filho.class, TestBundles.empty())
                    .stream().map(Field::getName).toList();

            assertEquals(List.of("id", "criadoPor", "meio", "nome"), nomes);
        }

        @Test
        void crudIgnoreClassesRemoveAClasseESuasAncestrais() {
            List<String> nomes = CrudFactory.createFields(FilhoIgnorandoMeio.class, TestBundles.empty())
                    .stream().map(Field::getName).toList();

            assertEquals(List.of("nome"), nomes);
        }
    }

    // ------------------------------------------------------------------ seleção / autocomplete

    @Nested
    class Selecao {

        @Test
        void enumGeraItensComLabelsDoBundle() {
            ResourceBundle bundle = TestBundles.of(Map.of("Cor.AZUL", "Azul", "true", "Sim", "false", "Não"));

            SelectionField<?> f = (SelectionField<?>) fieldsByName(Tipos.class, bundle).get("cor");

            assertEquals(2, f.getItens().size());
            assertEquals("Azul", f.getItens().get(0).getLabel());
            assertEquals(Cor.AZUL, f.getItens().get(0).getValue());
            assertEquals("VERDE", f.getItens().get(1).getLabel());
        }

        @Test
        void listaDeEnumGeraItensDoEnum() {
            SelectionField<?> f = (SelectionField<?>) field(Tipos.class, "cores");

            assertEquals(List.of(Cor.AZUL, Cor.VERDE), f.getItens().stream().map(SelectionFieldItem::getValue).toList());
        }

        @Test
        void booleanGeraItensSimENao() {
            SelectionField<?> f = (SelectionField<?>) field(Tipos.class, "booleano");

            assertEquals(List.of("Sim", "Não"), f.getItens().stream().map(SelectionFieldItem::getLabel).toList());
            assertEquals(List.of(true, false), f.getItens().stream().map(SelectionFieldItem::getValue).toList());
        }

        @Test
        void selecaoComOpcoesFixas() {
            SelectionField<?> f = (SelectionField<?>) field(Selecoes.class, "fixo");

            assertEquals(FieldType.SIMPLE_SELECTION, f.getType());
            assertEquals(List.of("Um", "Dois"), f.getItens().stream().map(SelectionFieldItem::getLabel).toList());
            assertEquals(List.of(1, 2), f.getItens().stream().map(SelectionFieldItem::getValue).toList());
            assertNull(f.getLoadByIdUrl());
        }

        @Test
        void selecaoRemotaCopiaUrlsESemItens() {
            SelectionField<?> f = (SelectionField<?>) field(Selecoes.class, "remoto");

            assertNull(f.getItens());
            assertEquals("/x/{id}", f.getLoadByIdUrl());
            assertEquals("/x", f.getSearchUrl());
            assertEquals("nome", f.getLabelField());
            assertEquals("id", f.getValueField());
            assertEquals("termo", f.getSearchContentField());
        }

        @Test
        void autocompleteCopiaAtributosDaAnotacao() {
            AutocompleteField f = (AutocompleteField) field(Selecoes.class, "autocomplete");

            assertEquals("/c", f.getSearchUrl());
            assertEquals("/c/{id}", f.getLoadByIdUrl());
            assertEquals("id", f.getValueField());
            assertEquals("nome", f.getLabelField());
            assertEquals("q", f.getSearchContentField());
        }
    }

    // ------------------------------------------------------------------ compostos / arquivos

    @Nested
    class Compostos_ {

        @Test
        void campoComplexoGeraSubcampos() {
            ComplexField f = (ComplexField) field(Compostos.class, "endereco");

            assertEquals(FieldType.COMPLEX, f.getType());
            assertEquals(List.of("rua", "cidade"), f.getFields().stream().map(Field::getName).toList());
        }

        @Test
        void listaDeEntidadesGeraEntidadeAninhadaEMaxElements() {
            ListOfEntitiesField f = (ListOfEntitiesField) field(Compostos.class, "telefones");

            assertEquals(FieldType.LIST_OF_ENTITIES, f.getType());
            assertEquals(3, f.getMaxElements());
            assertNotNull(f.getEntity());
            assertEquals("Telefone", f.getEntity().getName());
            assertEquals(List.of("numero"), f.getEntity().getFields().stream().map(Field::getName).toList());

            assertNull(((ListOfEntitiesField) field(Compostos.class, "telefonesSemLimite")).getMaxElements());
        }

        @Test
        void imagemEArquivoConvertemSentinelasParaNull() {
            ImageField foto = (ImageField) field(Compostos.class, "foto");
            assertEquals(100, foto.getMaxWidth());
            assertNull(foto.getMaxHeight());
            assertEquals(1024L, foto.getMaxFileSize());
            assertEquals("fotoB64", foto.getBase64Field());
            assertEquals("png", foto.getFileExtensions());

            ImageField fotoPadrao = (ImageField) field(Compostos.class, "fotoPadrao");
            assertNull(fotoPadrao.getMaxWidth());
            assertNull(fotoPadrao.getMaxFileSize());

            FileField arquivo = (FileField) field(Compostos.class, "arquivoPadrao");
            assertNull(arquivo.getMaxFileSize());
        }
    }

    // ------------------------------------------------------------------ entidade

    @Nested
    class Entidade {

        @Test
        void entidadeComValoresPadraoDaAnotacao() {
            Entity e = CrudFactory.createEntity(Pedido.class, null, TestBundles.empty());

            assertEquals("Pedido", e.getName(), "nome padrão deve ser o nome simples da classe");
            assertEquals("Pedido", e.getLabel());
            assertEquals("/pedido", e.getBaseUrl());
            assertEquals(ListViewType.TABLE, e.getDesktopListViewType());
            assertEquals(ListViewType.CARD, e.getMobileListViewType());
            assertTrue(e.isAddNew());
            assertNotNull(e.getFilters());
            assertTrue(e.getFilters().isEmpty());
            assertNull(e.getSortOptions());
        }

        @Test
        void entidadeComAtributosCustomizadosEOrdenacao() {
            Entity e = CrudFactory.createEntity(PedidoCustom.class, null, TestBundles.empty());

            assertEquals(ListViewType.CARD, e.getDesktopListViewType());
            assertEquals(ListViewType.TABLE, e.getMobileListViewType());
            assertFalse(e.isAddNew());
            assertEquals(2, e.getSortOptions().size());
            assertEquals("Data", e.getSortOptions().get(1).getLabel());
            assertEquals("sort=data", e.getSortOptions().get(1).getParam());
        }

        @Test
        void filtrosSaoGeradosAPartirDaClasseDeFiltro() {
            Entity e = CrudFactory.createEntity(Pedido.class, PedidoFiltro.class, TestBundles.empty());

            assertEquals(List.of("termo", "cor"), e.getFilters().stream().map(Field::getName).toList());
            assertEquals(FieldType.SIMPLE_SELECTION, e.getFilters().get(1).getType());
        }

        @Test
        void classeSemCrudEntityRetornaNull() {
            assertNull(CrudFactory.createEntity(SemCrudEntity.class, null, TestBundles.empty()));
        }
    }
}
