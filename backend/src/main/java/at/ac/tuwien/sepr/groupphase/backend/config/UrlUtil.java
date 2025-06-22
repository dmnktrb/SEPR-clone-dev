package at.ac.tuwien.sepr.groupphase.backend.config;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

public class UrlUtil {

    /**
     * Returns scheme://host[:port] for the current request.
     */
    public static String getBaseUrl(HttpServletRequest request) {
        return ServletUriComponentsBuilder
            .fromRequestUri(request)
            .replacePath(null)
            .build()
            .toUriString();
    }

    /**
     * Returns the Origin header, if present, otherwise null.
     */
    public static String getOrigin(HttpServletRequest request) {
        return request.getHeader("Origin");
    }
}
