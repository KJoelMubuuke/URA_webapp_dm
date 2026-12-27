package org.ura;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/** Fails the build if a layer depends on one further out. */
@AnalyzeClasses(packages = "org.ura", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    @ArchTest
    static final ArchRule domainStandsAlone = noClasses().that().resideInAPackage("..domain..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "..application..", "..infrastructure..", "..web..", "org.hibernate..", "jakarta.faces..");

    @ArchTest
    static final ArchRule applicationKnowsOnlyTheDomain = noClasses().that().resideInAPackage("..application..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "..infrastructure..", "..web..", "org.hibernate..", "jakarta..");

    @ArchTest
    static final ArchRule infrastructureDoesNotUseTheWeb = noClasses().that().resideInAPackage("..infrastructure..")
            .should().dependOnClassesThat().resideInAPackage("..web..");
}
