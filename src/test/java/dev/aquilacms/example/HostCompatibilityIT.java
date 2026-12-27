package dev.aquilacms.example;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import javax.sql.DataSource;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Proves the CMS module coexists with a host that has its own security, entities and Flyway migrations.
 * RANDOM_PORT starts the real server on a free port; requests go over real HTTP with java.net.http.HttpClient.
 */
@ExtendWith(OutputCaptureExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.datasource.url=jdbc:h2:mem:hostcompat;DB_CLOSE_DELAY=-1",
        "aquila.cms.media.storage-path=target/test-media"})
class HostCompatibilityIT {

    @LocalServerPort
    int port;

    @Autowired
    DataSource dataSource;

    final HttpClient http = HttpClient.newHttpClient();

    @Test
    void bothMigrationHistoriesExist() {
        assertHistories(dataSource);
    }

    @Test
    void hostSecurityStillApplies() throws Exception {
        assertHostSecurity();
    }

    @Test
    void cmsWorksBesideHost() throws Exception {
        assertCmsWorks();
    }

    @Test
    void cmsLoginDoesNotOpenHostPages() throws Exception {
        var config = send("GET", "/cms/api/admin/config", null);
        String csrf = cookie(config, "CMS-XSRF-TOKEN");
        var login = send("POST", "/cms/api/admin/login", "{\"username\":\"admin\",\"password\":\"admin\"}",
                "Content-Type", "application/json", "X-CMS-XSRF-TOKEN", csrf, "Cookie", "CMS-XSRF-TOKEN=" + csrf);
        assertThat(login.statusCode()).isEqualTo(200);
        String session = cookie(login, "JSESSIONID");
        assertThat(session).isNotNull();
        // the session really is a CMS admin session...
        assertThat(send("GET", "/cms/api/admin/me", null, "Cookie", "JSESSIONID=" + session).statusCode()).isEqualTo(200);
        // ...and still opens nothing on the host
        var r = send("POST", "/api/notes", "{\"text\":\"x\"}", "Content-Type", "application/json",
                "Cookie", "JSESSIONID=" + session);
        assertThat(r.statusCode()).isEqualTo(401);
    }

    @Test
    void adminAppServed() throws Exception {
        var r = send("GET", "/cms/admin/", null);
        assertThat(r.statusCode()).isEqualTo(200);
        assertThat(r.body()).contains("<div id=\"app\"");
        assertThat(r.body()).doesNotContain("site-app");
    }

    @Test
    void siteFrontEndServedAtRoot() throws Exception {
        var r = send("GET", "/", null);
        assertThat(r.statusCode()).isEqualTo(200);
        assertThat(r.body()).contains("id=\"site-app\"");
    }

    @Test
    void siteDeepLinkServesFrontEnd() throws Exception {
        var r = send("GET", "/posts/hello-world", null);
        assertThat(r.statusCode()).isEqualTo(200);
        assertThat(r.body()).contains("id=\"site-app\"");
    }

    @Test
    void cmsApiNotCapturedBySite() throws Exception {
        var r = send("GET", "/cms/api/content/no-such-type", null);
        assertThat(r.statusCode()).isEqualTo(404);
        assertThat(r.headers().firstValue("Content-Type").orElse("")).startsWith("application/problem+json");
        assertThat(r.body()).doesNotContain("site-app");
    }

    @Test
    void noteIsNotManaged() throws Exception {
        // Note is the site's own entity, not a @CmsType, so the CMS must not list it.
        var login = adminLogin(port);
        var types = send("GET", "/cms/api/admin/types", null, login);
        assertThat(types.statusCode()).isEqualTo(200);
        assertThat(types.body()).contains("blog-post").doesNotContain("\"note\"");
    }

    @Test
    void unknownPathStaysNotFound() throws Exception {
        var r = send("GET", "/nope", null);
        assertThat(r.statusCode()).isEqualTo(404);
        assertThat(r.body()).doesNotContain("site-app");
    }

    @Test
    void startupHasNoMultipartWarning(CapturedOutput output) {
        assertThat(output.getAll()).doesNotContain("Aquila CMS: spring.servlet.multipart");
    }

    @Test
    void hostCredentialsDontOpenCms() throws Exception {
        assertHostCredentialsDontOpenCms();
    }

    /** Same context settings, but Hibernate is allowed to alter the schema ("update"): the CMS must still start and work. */
    @Nested
    @SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
            "spring.datasource.url=jdbc:h2:mem:hostcompat-update;DB_CLOSE_DELAY=-1",
            "spring.jpa.hibernate.ddl-auto=update",
            "aquila.cms.media.storage-path=target/test-media"})
    class DdlAutoUpdate {

        @LocalServerPort
        int nestedPort;

        @Autowired
        DataSource nestedDataSource;

        @Test
        void ddlAutoUpdateAlsoStarts() throws Exception {
            assertHistories(nestedDataSource);
            HostCompatibilityIT.this.assertCmsWorksOn(nestedPort);
        }
    }

    // ---- assertions shared by both contexts ----

    private static void assertHistories(DataSource ds) {
        var jdbc = new JdbcTemplate(ds);
        // Flyway creates the host history table lower case and quoted on H2, so it must be quoted here too.
        assertThat(jdbc.queryForObject("select count(*) from \"flyway_schema_history\"", Integer.class)).isPositive();
        assertThat(jdbc.queryForObject("select count(*) from cms_flyway_history", Integer.class)).isPositive();
    }

    private void assertHostSecurity() throws Exception {
        String body = "{\"text\":\"hello from the host\"}";
        assertThat(send("POST", "/api/notes", body, "Content-Type", "application/json").statusCode()).isEqualTo(401);
        var created = send("POST", "/api/notes", body, "Content-Type", "application/json",
                "Authorization", basic("site", "sitepass"));
        assertThat(created.statusCode()).isEqualTo(201);
        var list = send("GET", "/api/notes", null);
        assertThat(list.statusCode()).isEqualTo(200);
        assertThat(list.body()).contains("hello from the host");
        assertThat(list.body()).doesNotContain("site-app");
    }

    private void assertHostCredentialsDontOpenCms() throws Exception {
        var r = send("GET", "/cms/api/admin/me", null, "Authorization", basic("site", "sitepass"));
        assertThat(r.statusCode()).isEqualTo(401);
    }

    private void assertCmsWorks() throws Exception {
        assertCmsWorksOn(port);
    }

    private void assertCmsWorksOn(int p) throws Exception {
        String[] auth = adminLogin(p);
        assertThat(send(p, "GET", "/cms/api/admin/me", null, auth).statusCode()).isEqualTo(200);

        // create an author, then a post linking to it, and publish the post
        var author = send(p, "POST", "/cms/api/admin/types/author/items",
                "{\"data\":{\"name\":\"Ada Writer\"}}", auth);
        assertThat(author.statusCode()).isEqualTo(201);
        long authorId = idOf(author.body());
        String slug = "hello-" + p;
        var post = send(p, "POST", "/cms/api/admin/types/blog-post/items",
                "{\"slug\":\"" + slug + "\",\"data\":{\"title\":\"Hello\",\"author\":" + authorId + "}}", auth);
        assertThat(post.statusCode()).isEqualTo(201);
        long postId = idOf(post.body());
        assertThat(send(p, "POST", "/cms/api/admin/types/blog-post/items/" + postId + "/publish", null, auth)
                .statusCode()).isEqualTo(200);

        // the public API serves it, with the linked author resolved
        var pub = send(p, "GET", "/cms/api/content/blog-post/" + slug, null);
        assertThat(pub.statusCode()).isEqualTo(200);
        assertThat(pub.body()).contains("\"title\":\"Ada Writer\"");
        // the extension's field is part of the type
        assertThat(send(p, "GET", "/cms/api/types/blog-post", null).body()).contains("metaDescription");
    }

    /** Logs in as the example admin; returns headers (CSRF + session cookies) for later requests. */
    private String[] adminLogin(int p) throws Exception {
        // 1. any admin call hands out the CSRF cookie
        var config = send(p, "GET", "/cms/api/admin/config", null);
        assertThat(config.body()).contains("Example Site");
        String csrf = cookie(config, "CMS-XSRF-TOKEN");
        // 2. login rotates the CSRF token: keep the cookie from the login response
        var login = send(p, "POST", "/cms/api/admin/login", "{\"username\":\"admin\",\"password\":\"admin\"}",
                "Content-Type", "application/json", "X-CMS-XSRF-TOKEN", csrf,
                "Cookie", "CMS-XSRF-TOKEN=" + csrf);
        assertThat(login.statusCode()).isEqualTo(200);
        String session = cookie(login, "JSESSIONID");
        String token = cookie(login, "CMS-XSRF-TOKEN");
        return new String[] {"Content-Type", "application/json", "X-CMS-XSRF-TOKEN", token,
                "Cookie", "JSESSIONID=" + session + "; CMS-XSRF-TOKEN=" + token};
    }

    private static long idOf(String json) {
        var m = java.util.regex.Pattern.compile("\"id\":(\\d+)").matcher(json);
        assertThat(m.find()).as(json).isTrue();
        return Long.parseLong(m.group(1));
    }

    // ---- tiny HTTP helpers ----

    private HttpResponse<String> send(String method, String path, String body, String... headers) throws Exception {
        return send(port, method, path, body, headers);
    }

    private HttpResponse<String> send(int p, String method, String path, String body, String... headers)
            throws Exception {
        var b = HttpRequest.newBuilder(URI.create("http://localhost:" + p + path))
                .method(method, body == null ? BodyPublishers.noBody() : BodyPublishers.ofString(body));
        for (int i = 0; i < headers.length; i += 2) {
            b.header(headers[i], headers[i + 1]);
        }
        return http.send(b.build(), HttpResponse.BodyHandlers.ofString());
    }

    private static String basic(String user, String pass) {
        return "Basic " + Base64.getEncoder().encodeToString((user + ":" + pass).getBytes(StandardCharsets.UTF_8));
    }

    private static String cookie(HttpResponse<?> response, String name) {
        List<String> all = response.headers().allValues("Set-Cookie");
        return all.stream().filter(c -> c.startsWith(name + "=")).findFirst()
                .map(c -> c.substring(name.length() + 1, c.indexOf(';') < 0 ? c.length() : c.indexOf(';')))
                .orElseThrow(() -> new AssertionError("no " + name + " cookie in " + all));
    }
}
