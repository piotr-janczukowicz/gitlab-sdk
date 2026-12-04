package io.github.piotr_janczukowicz.gitlab.sdk.architecture;

import static com.tngtech.archunit.lang.SimpleConditionEvent.violated;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.domain.JavaConstructor;
import com.tngtech.archunit.core.domain.JavaMethod;
import com.tngtech.archunit.core.domain.JavaModifier;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ConditionEvents;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

@UnitTest
class ConstructorArchitectureTest {

    private static final String SDK = "io.github.piotr_janczukowicz.gitlab.sdk";

    private static final Set<String> WITHOUT_OWNER = Set.of(SDK + ".repository.Comparison");

    private static JavaClasses production;

    @BeforeAll
    static void importClasses() {
        production = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages(SDK);
    }

    @Test
    void updatesAndDrafts_shouldNotHavePublicConstructors_whenInProduction() {
        classes()
                .that()
                .haveSimpleNameEndingWith("Update")
                .or()
                .haveSimpleNameEndingWith("Draft")
                .and(areNotNested())
                .should(haveNoPublicConstructor())
                .because("applications get updates and drafts from the object that owns them")
                .check(production);
    }

    @Test
    void entities_shouldTakeAnOwnerAndTheirResponseLast_whenTheyHaveAPublicConstructor() {
        classes()
                .that(haveAResponseMethod())
                .and(areNotNested())
                .should(takeAnOwnerAndTheirResponseLast())
                .because("an entity is made from the object it belongs to and the response it wraps")
                .check(production);
    }

    private static DescribedPredicate<JavaClass> areNotNested() {
        return DescribedPredicate.describe("are not nested", type -> !type.isNestedClass());
    }

    private static ArchCondition<JavaClass> haveNoPublicConstructor() {
        return new ArchCondition<>("have no public constructor") {
            @Override
            public void check(final JavaClass type, final ConditionEvents events) {
                for (final JavaConstructor constructor : type.getConstructors()) {
                    if (constructor.getModifiers().contains(JavaModifier.PUBLIC)) {
                        events.add(violated(constructor, constructor.getDescription() + " is public"));
                    }
                }
            }
        };
    }

    private static DescribedPredicate<JavaClass> haveAResponseMethod() {
        return DescribedPredicate.describe(
                "have a response() method", type -> responseMethod(type).isPresent());
    }

    private static Optional<JavaMethod> responseMethod(final JavaClass type) {
        return type.getMethods().stream()
                .filter(method -> "response".equals(method.getName())
                        && method.getRawParameterTypes().isEmpty())
                .findFirst();
    }

    private static ArchCondition<JavaClass> takeAnOwnerAndTheirResponseLast() {
        return new ArchCondition<>("take an owner and the response type of response() as the last parameter") {
            @Override
            public void check(final JavaClass type, final ConditionEvents events) {
                if (WITHOUT_OWNER.contains(type.getName())) {
                    return;
                }
                final JavaClass response = responseMethod(type).orElseThrow().getRawReturnType();
                for (final JavaConstructor constructor : type.getConstructors()) {
                    if (!constructor.getModifiers().contains(JavaModifier.PUBLIC)) {
                        continue;
                    }
                    final var parameters = constructor.getRawParameterTypes();
                    if (parameters.size() < 2
                            || !parameters.get(parameters.size() - 1).equals(response)) {
                        events.add(violated(
                                constructor,
                                constructor.getDescription() + " does not end with " + response.getName()));
                    }
                }
            }
        };
    }
}
