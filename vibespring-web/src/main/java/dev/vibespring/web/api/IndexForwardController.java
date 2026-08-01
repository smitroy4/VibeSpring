package dev.vibespring.web.api;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Forwards client-side routes to the single-page application entry point.
 *
 * <p>API routes are served by the REST controllers; any other extension-less GET path is the
 * concern of the React router and is forwarded to {@code index.html}.</p>
 */
@Controller
public final class IndexForwardController {

    /**
     * Serves the SPA entry point for the root and nested routes.
     *
     * @return the forward to the entry point
     */
    @GetMapping(value = {"/", "/{path:[^\\.]*}", "/**/{path:[^\\.]*}"})
    public String index() {
        return "forward:/index.html";
    }
}
