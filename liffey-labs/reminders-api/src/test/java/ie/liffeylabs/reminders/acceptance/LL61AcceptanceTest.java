package ie.liffeylabs.reminders.acceptance;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;

/** LL-61 acceptance: a production-ready Dockerfile. (./corrib verify LL-61 also builds and runs it.) */
class LL61AcceptanceTest {

    static List<String> lines() throws Exception {
        return Files.readAllLines(Path.of("Dockerfile")).stream()
                .map(String::strip)
                .filter(l -> !l.isEmpty() && !l.startsWith("#"))
                .toList();
    }

    static int index(List<String> ls, String prefix, String contains) {
        for (int i = 0; i < ls.size(); i++) {
            if (ls.get(i).startsWith(prefix) && ls.get(i).contains(contains)) {
                return i;
            }
        }
        return -1;
    }

    @Test
    void multiStageWithPinnedImages() throws Exception {
        List<String> from = lines().stream().filter(l -> l.startsWith("FROM")).toList();
        assertThat(from).hasSizeGreaterThanOrEqualTo(2);
        assertThat(from.get(0)).startsWith("FROM maven:3.9-eclipse-temurin-21").contains(" AS ");
        assertThat(from.get(from.size() - 1)).startsWith("FROM eclipse-temurin:21-jre");
        assertThat(from).noneMatch(l -> l.contains(":latest"));
    }

    @Test
    void dependenciesResolvedBeforeTheCodeIsCopied() throws Exception {
        List<String> ls = lines();
        int pom = index(ls, "COPY", "pom.xml");
        int offline = index(ls, "RUN", "dependency:go-offline");
        int src = index(ls, "COPY", "src");
        assertThat(pom).isNotNegative();
        assertThat(offline).isGreaterThan(pom);
        assertThat(src).isGreaterThan(offline);
    }

    @Test
    void noSecretsInTheImage() throws Exception {
        assertThat(lines()).filteredOn(l -> l.startsWith("ENV") || l.startsWith("ARG"))
                .noneMatch(l -> l.toUpperCase().contains("SECRET") || l.toUpperCase().contains("TOKEN"));
    }

    @Test
    void runsAsNonRoot() throws Exception {
        assertThat(lines()).anyMatch(l -> l.startsWith("USER ") && !l.contains("root"));
    }

    @Test
    void startsTheJarOn8080() throws Exception {
        List<String> ls = lines();
        assertThat(ls).anyMatch(l -> l.equals("EXPOSE 8080"));
        String start = ls.stream().filter(l -> l.startsWith("ENTRYPOINT") || l.startsWith("CMD")).reduce((a, b) -> b).orElse("");
        assertThat(start).contains("java").contains("-jar");
    }
}
