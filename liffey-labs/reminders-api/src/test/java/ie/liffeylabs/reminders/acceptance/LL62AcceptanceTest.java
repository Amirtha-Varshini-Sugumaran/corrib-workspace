package ie.liffeylabs.reminders.acceptance;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

/** LL-62 acceptance: CI runs finished acceptance tests and builds the Docker image on every pull request. */
class LL62AcceptanceTest {

    static String ci() throws Exception {
        return Files.readString(Path.of("../../.github/workflows/ci.yml"));
    }

    @Test
    void runsOnPullRequests() throws Exception {
        assertThat(ci()).contains("pull_request");
    }

    @Test
    void runsAcceptanceTests() throws Exception {
        assertThat(ci()).as("add a step that runs the acceptance tests of finished tickets").contains("AcceptanceTest");
    }

    @Test
    void buildsTheDockerImage() throws Exception {
        String t = ci();
        assertThat(t.contains("docker build") || t.contains("docker/build-push-action")).isTrue();
    }

    @Test
    void tagsTheImageWithTheCommitSha() throws Exception {
        assertThat(ci()).as("tag the image with ${{ github.sha }}, not latest").contains("github.sha");
    }
}
