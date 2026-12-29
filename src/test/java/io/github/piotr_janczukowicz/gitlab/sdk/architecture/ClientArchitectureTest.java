package io.github.piotr_janczukowicz.gitlab.sdk.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

@UnitTest
class ClientArchitectureTest {

    private static final String SDK = "io.github.piotr_janczukowicz.gitlab.sdk";
    private static final String GENERIC_API = "io.github.piotr_janczukowicz.gitlab.api.generic..";

    private static JavaClasses production;

    @BeforeAll
    static void importClasses() {
        production = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages(SDK);
    }

    @Test
    void production_shouldNotUseTheGenericApi_whenSendingRequests() {
        noClasses()
                .should()
                .dependOnClassesThat()
                .resideInAPackage(GENERIC_API)
                .because("the SDK sends every request through a typed call of the REST client")
                .check(production);
    }
}
