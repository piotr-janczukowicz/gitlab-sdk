package io.github.piotr_janczukowicz.gitlab.sdk.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.domain.JavaConstructorCall;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

@UnitTest
class PayloadArchitectureTest {

    private static final String SDK = "io.github.piotr_janczukowicz.gitlab.sdk";

    private static JavaClasses production;

    @BeforeAll
    static void importClasses() {
        production = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages(SDK);
    }

    @Test
    void production_shouldNotCallPositionalPayloadConstructors_whenBuildingRequests() {
        noClasses()
                .should()
                .callConstructorWhere(isMultiComponentPayloadConstructor())
                .because(
                        "a request record with several components is built with its generated builder, not by position")
                .check(production);
    }

    private static DescribedPredicate<JavaConstructorCall> isMultiComponentPayloadConstructor() {
        return DescribedPredicate.describe(
                "a constructor of a request record with several components",
                call -> isRequestRecord(call.getTargetOwner().getSimpleName())
                        && call.getTarget().getRawParameterTypes().size() > 1);
    }

    private static boolean isRequestRecord(final String simpleName) {
        return simpleName.endsWith("Payload") || simpleName.matches(".*Snippets(Create|Update)File");
    }
}
