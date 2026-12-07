package io.github.piotr_janczukowicz.gitlab.sdk.architecture;

import static org.assertj.core.api.Assertions.assertThat;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import io.github.piotr_janczukowicz.testsupport.UnitTest;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.RecordComponent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

@UnitTest
class AccessorArchitectureTest {

    private static final String SDK = "io.github.piotr_janczukowicz.gitlab.sdk";
    private static final List<String> TIMESTAMPS = List.of("createdAt", "updatedAt");

    private static final Map<String, String> READ_FORMS = Map.ofEntries(
            Map.entry("allowCollaboration", "allowsCollaboration"),
            Map.entry("commitCommitterCheck", "checksCommitter"),
            Map.entry("commitCommitterNameCheck", "checksCommitterName"),
            Map.entry("denyDeleteTag", "deniesTagDeletion"),
            Map.entry("disableOverridingApproversPerMergeRequest", "disablesOverridingApproversPerMergeRequest"),
            Map.entry("enableSslVerification", "isSslVerificationEnabled"),
            Map.entry("hostKeys", "hostKeyFingerprints"),
            Map.entry("keepDivergentRefs", "keepsDivergentRefs"),
            Map.entry("memberCheck", "checksMembers"),
            Map.entry("mergeRequestsAuthorApproval", "allowsAuthorApproval"),
            Map.entry("mergeRequestsDisableCommittersApproval", "disablesCommittersApproval"),
            Map.entry("mirrorTriggerBuilds", "triggersBuilds"),
            Map.entry("onlyMirrorProtectedBranches", "mirrorsOnlyProtectedBranches"),
            Map.entry("onlyProtectedBranches", "mirrorsOnlyProtectedBranches"),
            Map.entry("preventSecrets", "preventsSecrets"),
            Map.entry("rejectNonDcoCommits", "rejectsNonDcoCommits"),
            Map.entry("rejectUnsignedCommits", "rejectsUnsignedCommits"),
            Map.entry("requireReauthenticationToApprove", "requiresReauthenticationToApprove"),
            Map.entry("resetApprovalsOnPush", "resetsApprovalsOnPush"),
            Map.entry("runUntagged", "runsUntagged"),
            Map.entry("selectiveCodeOwnerRemovals", "usesSelectiveCodeOwnerRemovals"));

    private static final Set<String> EXCLUDED_SETTERS = Set.of();

    private static final Map<String, String> ENTITY_NAMES = Map.<String, String>of();

    private static List<Class<?>> production;

    @BeforeAll
    static void importClasses() {
        production = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS).importPackages(SDK).stream()
                        .filter(type -> !type.isNestedClass())
                        .map(JavaClass::reflect)
                        .filter(type -> Modifier.isPublic(type.getModifiers()))
                        .collect(Collectors.toList());
    }

    @Test
    void entities_shouldDeclareCreatedAtAndUpdatedAt_whenTheirResponseHasThem() {
        final List<String> missing = new ArrayList<>();
        for (final Class<?> type : production) {
            final Class<?> response = responseType(type);
            if (response == null) {
                continue;
            }
            for (final String timestamp : TIMESTAMPS) {
                if (components(response).contains(timestamp) && !hasAccessor(type, timestamp)) {
                    missing.add(type.getSimpleName() + "." + timestamp + "()");
                }
            }
        }

        assertThat(missing).isEmpty();
    }

    @Test
    void entities_shouldReadBackWhatTheirUpdatesSet_whenTheResponseHasTheField() {
        final List<String> missing = new ArrayList<>();
        for (final Class<?> builder : production) {
            final String name = builder.getSimpleName();
            if (!name.endsWith("Update") && !name.endsWith("Draft")) {
                continue;
            }
            final Class<?> entity = entityOf(builder);
            final Class<?> response = entity == null ? null : responseType(entity);
            if (response == null) {
                continue;
            }
            final Set<String> components = components(response);
            for (final String field : setterFields(builder)) {
                if (EXCLUDED_SETTERS.contains(name + "." + field) || !components.contains(field)) {
                    continue;
                }
                if (!hasAnyAccessor(entity, field)) {
                    missing.add(name + "." + field + " -> " + entity.getSimpleName());
                }
            }
        }

        assertThat(missing).isEmpty();
    }

    private static Class<?> entityOf(final Class<?> builder) {
        final String name = builder.getSimpleName();
        final String entityName = ENTITY_NAMES.getOrDefault(
                name, name.substring(0, name.length() - (name.endsWith("Update") ? "Update" : "Draft").length()));
        return production.stream()
                .filter(type -> type.getSimpleName().equals(entityName) && responseType(type) != null)
                .findFirst()
                .orElse(null);
    }

    private static Set<String> setterFields(final Class<?> builder) {
        final Set<String> fields = new TreeSet<>();
        for (final Method method : builder.getDeclaredMethods()) {
            if (!Modifier.isPublic(method.getModifiers())
                    || method.getParameterCount() == 0
                    || method.getReturnType() != builder) {
                continue;
            }
            fields.add(field(method.getName()));
        }
        return fields;
    }

    private static String field(final String setter) {
        for (final String prefix : List.of("clear", "add", "remove")) {
            if (setter.startsWith(prefix)
                    && setter.length() > prefix.length()
                    && Character.isUpperCase(setter.charAt(prefix.length()))) {
                final String rest = setter.substring(prefix.length());
                return Character.toLowerCase(rest.charAt(0)) + rest.substring(1);
            }
        }
        return setter;
    }

    private static boolean hasAnyAccessor(final Class<?> entity, final String field) {
        final String capital = Character.toUpperCase(field.charAt(0)) + field.substring(1);
        return Stream.of(field, "is" + capital, READ_FORMS.getOrDefault(field, field))
                .anyMatch(name -> hasAccessor(entity, name));
    }

    private static boolean hasAccessor(final Class<?> type, final String name) {
        return Arrays.stream(type.getMethods())
                .anyMatch(method -> method.getName().equals(name) && method.getParameterCount() == 0);
    }

    private static Class<?> responseType(final Class<?> type) {
        try {
            final Method method = type.getMethod("response");
            return method.getReturnType();
        } catch (final NoSuchMethodException e) {
            return null;
        }
    }

    private static Set<String> components(final Class<?> response) {
        if (response.isRecord()) {
            return Arrays.stream(response.getRecordComponents())
                    .map(RecordComponent::getName)
                    .collect(Collectors.toCollection(TreeSet::new));
        }
        if (response.isSealed()) {
            final Map<String, Integer> counts = new LinkedHashMap<>();
            final Class<?>[] permitted = response.getPermittedSubclasses();
            for (final Class<?> variant : permitted) {
                for (final String component : components(variant)) {
                    counts.merge(component, 1, Integer::sum);
                }
            }
            return counts.entrySet().stream()
                    .filter(entry -> entry.getValue() == permitted.length)
                    .map(Map.Entry::getKey)
                    .collect(Collectors.toCollection(TreeSet::new));
        }
        return Set.of();
    }
}
