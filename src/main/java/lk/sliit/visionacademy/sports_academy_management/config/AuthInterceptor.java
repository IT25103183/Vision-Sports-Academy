package lk.sliit.visionacademy.sports_academy_management.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Locale;
import java.util.Set;

@Component
public class AuthInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String uri = request.getRequestURI();
        String method = request.getMethod().toUpperCase(Locale.ROOT);
        if (uri.equals("/") || uri.equals("/login") || uri.equals("/api/auth/login")
                || uri.startsWith("/css/") || uri.startsWith("/js/")
                || uri.startsWith("/images/") || uri.equals("/favicon.ico")) return true;

        var session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            if (!uri.startsWith("/api/")) {
                response.sendRedirect("/login");
                return false;
            }
            return deny(response, HttpServletResponse.SC_UNAUTHORIZED, "Authentication required.");
        }

        String role = String.valueOf(session.getAttribute("role"));
        String username = String.valueOf(session.getAttribute("user"));
        boolean write = !Set.of("GET", "HEAD", "OPTIONS").contains(method);
        String origin = request.getHeader("Origin");
        if (write && origin != null) {
            String expectedOrigin = request.getScheme() + "://" + request.getServerName()
                    + ((request.getServerPort() == 80 && "http".equals(request.getScheme()))
                    || (request.getServerPort() == 443 && "https".equals(request.getScheme()))
                    ? "" : ":" + request.getServerPort());
            if (!expectedOrigin.equalsIgnoreCase(origin)) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                return false;
            }
        }

        boolean allowed = isAllowed(role, username, uri, method);
        if (!allowed) {
            if (!uri.startsWith("/api/")) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                return false;
            }
            return deny(response, HttpServletResponse.SC_FORBIDDEN, "This role cannot access that resource.");
        }
        return true;
    }

    private boolean isAllowed(String role, String username, String uri, String method) {
        if (uri.equals("/api/auth/me") || uri.equals("/api/auth/logout") || uri.equals("/dashboard")) return true;
        boolean readOnly = Set.of("GET", "HEAD", "OPTIONS").contains(method);
        if ("ADMIN".equals(role)) return true;

        return switch (role) {
            case "COACH" -> switch (uri) {
                case "/players", "/training-sessions", "/attendance", "/attendance-report", "/performance" -> true;
                default -> uri.startsWith("/api/auth/")
                        || (uri.startsWith("/api/players") && readOnly)
                        || uri.startsWith("/api/training-sessions")
                        || uri.startsWith("/api/attendance")
                        || uri.startsWith("/api/performances");
            };
            case "PARENT", "PLAYER" -> {
                boolean page = uri.equals("/players") || uri.equals("/attendance-report")
                        || uri.equals("/performance") || uri.equals("/training-sessions");
                boolean apiRead = readOnly && (uri.startsWith("/api/auth/")
                        || uri.startsWith("/api/players") || uri.startsWith("/api/training-sessions")
                        || uri.startsWith("/api/attendance") || uri.startsWith("/api/performances"));
                yield page || apiRead;
            }
            default -> false;
        };
    }

    private boolean deny(HttpServletResponse response, int status, String message) throws Exception {
        response.setStatus(status);
        response.setContentType("application/json");
        response.getWriter().write("{\"success\":false,\"message\":\"" + message + "\"}");
        return false;
    }
}
