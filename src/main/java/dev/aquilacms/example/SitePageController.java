package dev.aquilacms.example;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Lets a reload or a shared link to a front end route work.
 *
 * <p>Vue Router owns /posts/... in the browser, but when someone reloads the page or opens a shared link, the browser
 * asks the SERVER for that path. This forwards it to the app's index.html and Vue Router takes over from there.
 *
 * <p>It lists the app's routes on purpose instead of using a catch-all, so /cms/**, /api/** and unknown paths are never
 * captured and still answer 404. "/" needs no mapping: Boot serves static/index.html as the welcome page.
 *
 * <p>{@code @Controller} (not {@code @RestController}) means the returned String is a view name, not the response body;
 * the "forward:" prefix makes Spring MVC re-dispatch the request internally to /index.html.
 */
@Controller
public class SitePageController {

    @GetMapping("/posts/{slug}")
    String post() {
        return "forward:/index.html";
    }
}
