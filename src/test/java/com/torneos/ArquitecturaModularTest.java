package com.torneos;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

/**
 * Practica 8 - Evaluacion de la arquitectura del monolito modular.
 * Cada paquete de primer nivel (torneo, equipo, partido, clasificacion, usuario, common) es un modulo.
 */
@AnalyzeClasses(packages = "com.torneos", importOptions = ImportOption.DoNotIncludeTests.class)
class ArquitecturaModularTest {

    @ArchTest
    static final ArchRule modulosSinDependenciasCiclicas = slices()
            .matching("com.torneos.(*)..")
            .should().beFreeOfCycles();

    @ArchTest
    static final ArchRule torneoNoDependeDeOtrosModulos = noClasses()
            .that().resideInAPackage("..torneo..")
            .should().dependOnClassesThat().resideInAnyPackage("..equipo..", "..partido..", "..clasificacion..");

    @ArchTest
    static final ArchRule equipoNoDependeDePartidoNiClasificacion = noClasses()
            .that().resideInAPackage("..equipo..")
            .should().dependOnClassesThat().resideInAnyPackage("..partido..", "..clasificacion..");

    @ArchTest
    static final ArchRule partidoNoDependeDeClasificacion = noClasses()
            .that().resideInAPackage("..partido..")
            .should().dependOnClassesThat().resideInAPackage("..clasificacion..");

    @ArchTest
    static final ArchRule nadieUsaElServicioConcretoDeTorneoFueraDeSuModulo = noClasses()
            .that().resideOutsideOfPackage("..torneo..")
            .should().dependOnClassesThat().haveSimpleName("TorneoService");

    @ArchTest
    static final ArchRule nadieUsaElServicioConcretoDeEquipoFueraDeSuModulo = noClasses()
            .that().resideOutsideOfPackage("..equipo..")
            .should().dependOnClassesThat().haveSimpleName("EquipoService");

    @ArchTest
    static final ArchRule nadieUsaElServicioConcretoDePartidoFueraDeSuModulo = noClasses()
            .that().resideOutsideOfPackage("..partido..")
            .should().dependOnClassesThat().haveSimpleName("FixtureService");

    @ArchTest
    static final ArchRule loscontroladoresNoAccedenAlaBaseDeDatos = noClasses()
            .that().haveSimpleNameEndingWith("Controller")
            .should().dependOnClassesThat().haveFullyQualifiedName("org.springframework.jdbc.core.JdbcTemplate");

    // ------------------------------------------------------------------------------------------
    // Fronteras entre modulos (Practica 8): de otro modulo solo se ve su contrato publico.
    // Cualquier otra clase (entidades en ..modelo.., repositorios, servicios, controladores,
    // helpers) es interna y ningun otro modulo puede usarla.
    // ------------------------------------------------------------------------------------------

    @ArchTest
    static final ArchRule soloElContratoPublicoDeTorneo =
            soloContratoPublico("torneo", "TorneoApi", "TorneoResumen", "InscritosPorTorneo");

    @ArchTest
    static final ArchRule soloElContratoPublicoDeEquipo =
            soloContratoPublico("equipo", "EquipoApi");

    @ArchTest
    static final ArchRule soloElContratoPublicoDePartido =
            soloContratoPublico("partido", "PartidoApi", "PartidoResumen", "FasePartido", "ClasificadorLiguilla");

    @ArchTest
    static final ArchRule clasificacionNoExponeClasesInternasAOtrosModulos =
            soloContratoPublico("clasificacion");

    @ArchTest
    static final ArchRule usuarioNoExponeClasesInternasAOtrosModulos =
            soloContratoPublico("usuario");

    @ArchTest
    static final ArchRule losControladoresRestNoUsanEntidades = noClasses()
            .that().haveSimpleNameEndingWith("ApiController")
            .should().dependOnClassesThat().resideInAPackage("..modelo..")
            .because("la API REST publica DTOs (p. ej. PartidoResumen), no las entidades internas");

    @ArchTest
    static final ArchRule losRepositoriosSoloLosUsaSuPropioModulo = noClasses()
            .that().resideOutsideOfPackages("..torneo..", "..equipo..", "..partido..", "..usuario..")
            .should().dependOnClassesThat().haveSimpleNameEndingWith("Repository");

    @ArchTest
    static final ArchRule soloLosRepositoriosAccedenAJdbc = noClasses()
            .that().haveSimpleNameEndingWith("Service")
            .should().dependOnClassesThat().haveFullyQualifiedName("org.springframework.jdbc.core.JdbcTemplate")
            .because("el SQL vive en los *Repository de cada modulo");

    @ArchTest
    static final ArchRule laEntidadPartidoNoLlegaAClasificacion = noClasses()
            .that().resideInAPackage("..clasificacion..")
            .should().dependOnClassesThat().haveFullyQualifiedName("com.torneos.partido.modelo.Partido");

    /** Ninguna clase fuera del modulo puede depender de una clase suya que no sea de su contrato publico. */
    private static ArchRule soloContratoPublico(String modulo, String... contrato) {
        DescribedPredicate<JavaClass> publico = DescribedPredicate.alwaysFalse();
        for (String nombre : contrato) {
            publico = publico.or(JavaClass.Predicates.simpleName(nombre));
        }
        String paquete = "com.torneos." + modulo + "..";
        return noClasses()
                .that().resideOutsideOfPackage(paquete)
                .should().dependOnClassesThat(
                        JavaClass.Predicates.resideInAPackage(paquete).and(DescribedPredicate.not(publico)))
                .as("Fuera de " + modulo + " solo se usa su contrato publico " + java.util.Arrays.toString(contrato));
    }
}
