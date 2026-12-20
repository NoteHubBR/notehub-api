package br.com.notehub.prompt;

import br.com.notehub.application.chat.enums.HelpSection;
import br.com.notehub.application.chat.enums.RouteSection;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;

public class PromptContentTest {

    private static final Pattern HEADER = Pattern.compile("^\\[(.+)\\][ \\t]*$", Pattern.MULTILINE);
    private static final String NO_LINK = "no link";

    private static Set<String> headersOf(String resource) throws IOException {
        String content = new ClassPathResource(resource).getContentAsString(StandardCharsets.UTF_8);
        Matcher matcher = HEADER.matcher(content);
        Set<String> headers = new LinkedHashSet<>();
        while (matcher.find()) headers.add(matcher.group(1));
        return headers;
    }

    private static Set<String> split(String joined) {
        return new LinkedHashSet<>(Arrays.asList(joined.split(", ")));
    }

    @Test
    void shouldHaveHelpHeader_forEveryHelpSection() throws IOException {
        Set<String> missing = split(HelpSection.ids());
        missing.removeAll(headersOf("prompts/help.st"));

        assertThat(missing).as("help sections without a header in help.st").isEmpty();
    }

    @Test
    void shouldHaveHelpSection_forEveryHelpHeader() throws IOException {
        Set<String> unknown = new LinkedHashSet<>(headersOf("prompts/help.st"));
        unknown.removeAll(split(HelpSection.ids()));

        assertThat(unknown).as("headers in help.st that the assistant cannot link to").isEmpty();
    }

    @Test
    void shouldHaveRoutesHeader_forEveryRouteSection() throws IOException {
        Set<String> missing = split(RouteSection.paths());
        missing.removeAll(headersOf("prompts/routes.st"));

        assertThat(missing).as("routes without a header in routes.st").isEmpty();
    }

    @Test
    void shouldHaveRouteSection_forEveryRoutesHeader() throws IOException {
        Set<String> unknown = new LinkedHashSet<>(headersOf("prompts/routes.st"));
        unknown.remove(NO_LINK);
        unknown.removeAll(split(RouteSection.paths()));

        assertThat(unknown).as("headers in routes.st that the assistant cannot link to").isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {"/", "/help", "/settings/account/info"})
    void shouldAcceptRoute_whenPathIsInTheList(String path) {
        assertThat(RouteSection.exists(path)).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "settings", "/settings/", "/SETTINGS", "/settings/info",
            "https://example.com", "//example.com", "/settings/account/info?x=1", ""
    })
    void shouldRejectRoute_whenPathIsNotInTheList(String path) {
        assertThat(RouteSection.exists(path)).isFalse();
    }

}