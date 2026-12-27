package dev.aquilacms.example;

import static org.assertj.core.api.Assertions.assertThat;

import dev.aquilacms.cms.controller.dto.ItemRequest;
import dev.aquilacms.cms.items.ItemService;
import dev.aquilacms.cms.items.RevisionService;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

/**
 * Pages from the aquila-page module, drawn by this site's own files and visited without a login. The tests share one
 * running site, so each makes its own template and uses its own slugs. None ticks "Home page?": "/" must stay the Vue
 * front end's.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.datasource.url=jdbc:h2:mem:examplepages;DB_CLOSE_DELAY=-1",
        "aquila.cms.media.storage-path=target/test-media"})
class ExamplePagesIT {

    @LocalServerPort
    int port;

    // The services behind the admin API, called directly so the tests need no login.
    @Autowired
    ItemService items;

    @Autowired
    RevisionService revisions;

    final HttpClient http = HttpClient.newHttpClient();

    @Test
    void pageIsDrawnWithItsBlocks() throws Exception {
        long template = template("Two blocks", null);
        publish("page", "about", Map.of("title", "About", "template", template, "blocks", List.of(
                Map.of("_type", "hero", "slot", "content", "source", "large", "heading", "Welcome",
                        "text", "<p>We draw <strong>pages</strong></p>"),
                Map.of("_type", "rich-text", "slot", "content", "source", "paragraph",
                        "text", "<p>And a paragraph</p>"))));

        var r = get("/about");

        assertThat(r.statusCode()).isEqualTo(200);
        assertThat(r.headers().firstValue("Content-Type").orElse("")).startsWith("text/html");
        assertThat(r.body()).contains("<title>About</title>", "<h1>About</h1>", "<a href=\"/\">");
        // The hero is the site's own block, in its own view; the rich text is the module's. No image, so no <img>.
        assertThat(between(r.body(), "<main>", "</main>")).isEqualToIgnoringWhitespace("""
                <div class="block block-hero banner-lg">
                <h2>Welcome</h2>
                <p>We draw <strong>pages</strong></p>
                </div>
                <div class="block block-rich-text"><p>And a paragraph</p></div>""");
        assertThat(r.body()).doesNotContain("site-app", "<footer");
    }

    @Test
    void textIsEscapedAndAnEmptyPageIsDrawn() throws Exception {
        long template = template("Markup", null);
        publish("page", "markup", Map.of("title", "<script>alert(1)</script>", "template", template, "blocks", List.of(
                Map.of("_type", "hero", "slot", "content", "heading", "<script>alert(2)</script>"))));
        publish("page", "no-blocks", Map.of("title", "Nothing to say", "template", template));

        var markup = get("/markup");
        assertThat(markup.statusCode()).isEqualTo(200);
        assertThat(markup.body()).contains("&lt;script&gt;alert(1)", "&lt;script&gt;alert(2)")
                .doesNotContain("<script>alert", "null");

        var noBlocks = get("/no-blocks");
        assertThat(noBlocks.statusCode()).isEqualTo(200);
        assertThat(noBlocks.body()).contains("<h1>Nothing to say</h1>", "<main></main>");
    }

    @Test
    void controllerPutsTheNewestPublishedPostsInTheFooter() throws Exception {
        for (String title : List.of("Oldest", "Second", "Third", "Newest")) {
            publish("blog-post", "post-" + title.toLowerCase(), Map.of("title", title));
        }
        items.create("blog-post", new ItemRequest("post-draft", Map.of("title", "Draft")));
        publish("page", "with-posts", Map.of("title", "With posts",
                "template", template("With posts", "latest-posts-data")));

        String footer = between(get("/with-posts").body(), "<footer>", "</footer>");

        assertThat(footer).containsSubsequence("<a href=\"/posts/post-newest\">Newest</a>", "Third", "Second")
                .doesNotContain("Oldest", "Draft");
    }

    @Test
    void vueFrontEndStillOwnsRoot() throws Exception {
        publish("page", "beside-the-front-end", Map.of("title", "Beside the front end",
                "template", template("Beside the front end", null)));

        for (String path : new String[] {"/", "/posts/x"}) {
            var r = get(path);
            assertThat(r.statusCode()).as(path).isEqualTo(200);
            assertThat(r.body()).as(path).contains("id=\"site-app\"");
        }
    }

    /** What the README's steps make in the admin: a template with one slot, "content", allowing a hero and a text. */
    private long template(String name, String controller) {
        Map<String, Object> form = new HashMap<>(Map.of("name", name, "file", "pages/content", "slots", List.of(
                Map.of("key", "content", "label", "Main content", "blocks", List.of(
                        // The _id is what a placed block has as its "source". The admin makes one up for each row.
                        Map.of("_id", "large", "block", "hero", "name", "Large banner", "cssClass", "banner-lg"),
                        Map.of("_id", "paragraph", "block", "rich-text", "name", "Paragraph"))))));
        form.put("controller", controller);
        return items.create("page-template", new ItemRequest(null, form)).entity().getId();
    }

    private void publish(String type, String slug, Map<String, Object> form) {
        long id = items.create(type, new ItemRequest(slug, form)).entity().getId();
        revisions.publish(type, id);
    }

    private static String between(String text, String start, String end) {
        assertThat(text).contains(start);
        int from = text.indexOf(start) + start.length();
        return text.substring(from, text.indexOf(end, from));
    }

    private HttpResponse<String> get(String path) throws Exception {
        return http.send(HttpRequest.newBuilder(URI.create("http://localhost:" + port + path)).build(),
                HttpResponse.BodyHandlers.ofString());
    }
}
