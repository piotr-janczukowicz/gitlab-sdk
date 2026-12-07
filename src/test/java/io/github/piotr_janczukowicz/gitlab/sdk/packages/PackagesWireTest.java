package io.github.piotr_janczukowicz.gitlab.sdk.packages;

import static io.github.piotr_janczukowicz.gitlab.sdk.packages.PackagesFixtures.file;
import static io.github.piotr_janczukowicz.gitlab.sdk.packages.PackagesFixtures.pkg;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.delete;
import static io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall.get;

import io.github.piotr_janczukowicz.gitlab.sdk.GitLabSdk;
import io.github.piotr_janczukowicz.gitlab.sdk.wire.WireCall;
import io.github.piotr_janczukowicz.gitlab.sdk.wire.WireSweep;
import io.github.piotr_janczukowicz.test.http.StubHttpServer;
import io.github.piotr_janczukowicz.testsupport.IntegrationTest;
import java.io.ByteArrayOutputStream;
import java.nio.file.Path;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@IntegrationTest
class PackagesWireTest {

    private static final String PK = "/projects/42/packages/9";

    @RegisterExtension
    static final StubHttpServer HTTP = new StubHttpServer();

    @TempDir
    static Path temp;

    static Stream<WireCall> calls() {
        return Stream.of(
                get("ProjectPackage.refresh()", PK, sdk -> packageOf(sdk).refresh()),
                get(
                        "ProjectPackage.files()",
                        PK + "/package_files",
                        sdk -> packageOf(sdk).files()),
                delete("ProjectPackage.delete()", PK, sdk -> packageOf(sdk).delete()),
                get(
                        "PackageFile.download(Path)",
                        PK + "/package_files/3/download",
                        sdk -> fileOf(sdk).download(temp.resolve("package-file.bin"))),
                get(
                        "PackageFile.download(OutputStream)",
                        PK + "/package_files/3/download",
                        sdk -> fileOf(sdk).download(new ByteArrayOutputStream())),
                delete(
                        "PackageFile.delete()",
                        PK + "/package_files/3",
                        sdk -> fileOf(sdk).delete()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("calls")
    void call_shouldReachTheServer_whenTheSdkCallsTheClient(final WireCall call) throws Exception {
        WireSweep.run(HTTP, call);
    }

    private static ProjectPackage packageOf(final GitLabSdk sdk) {
        return new ProjectPackage(sdk.project("42"), pkg(9));
    }

    private static PackageFile fileOf(final GitLabSdk sdk) {
        return new PackageFile(packageOf(sdk), file(3));
    }
}
