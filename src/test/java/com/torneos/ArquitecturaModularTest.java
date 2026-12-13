package com.torneos;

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
}
