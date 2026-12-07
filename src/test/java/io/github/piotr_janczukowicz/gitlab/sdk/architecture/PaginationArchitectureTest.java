package io.github.piotr_janczukowicz.gitlab.sdk.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaCall;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

@UnitTest
class PaginationArchitectureTest {

    private static final String SDK = "io.github.piotr_janczukowicz.gitlab.sdk";

    private static JavaClasses production;

    @BeforeAll
    static void importClasses() {
        production = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages(SDK);
    }

    @Test
    void production_shouldNotCallPageRequestFactories_whenListing() {
        noClasses()
                .should()
                .callMethodWhere(isPageRequestFactory())
                .because("list methods without a page request use the operation's own pagination")
                .check(production);
    }

    private static DescribedPredicate<JavaCall<?>> isPageRequestFactory() {
        return DescribedPredicate.describe(
                "a page request factory",
                call -> call.getTargetOwner().getSimpleName().endsWith("PageRequest")
                        && (call.getName().startsWith("by") || "none".equals(call.getName())));
    }
}
