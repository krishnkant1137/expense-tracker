package com.krishnkant.expensetracker.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.krishnkant.expensetracker.entity.User;
import com.krishnkant.expensetracker.enums.Status;
import com.krishnkant.expensetracker.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Map;
import java.util.Optional;

public class BasicAuthFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(BasicAuthFilter.class);

    private static final String AUTH_HEADER = "Authorization";
    private static final String BASIC_PREFIX = "Basic ";
    private static final String AUTH_USER_ATTR = "authenticatedUser";
    private static final String AUTH_PATH = "/api/v1/auth";

    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;
    private final BCryptPasswordEncoder passwordEncoder;

    public BasicAuthFilter(UserRepository userRepository,
                           ObjectMapper objectMapper,
                           BCryptPasswordEncoder passwordEncoder) {


        this.userRepository = userRepository;
        this.objectMapper = objectMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getRequestURI();

        if (path == null) {
            filterChain.doFilter(request, response);
            return;
        }

        // Skip authentication for auth endpoints
        if (path.startsWith(AUTH_PATH)) {
            filterChain.doFilter(request, response);
            return;
        }

        String authHeader = request.getHeader(AUTH_HEADER);

        // 1️⃣ Validate header
        if (authHeader == null || !authHeader.startsWith(BASIC_PREFIX)) {
            logger.warn("Missing or invalid Authorization header for path: {}", request.getRequestURI());
            sendUnauthorized(response, request, "Missing or invalid Authorization header");
            return;
        }

        try {
            // 2️⃣ Decode Base64
            String base64Credentials = authHeader.substring(BASIC_PREFIX.length());
            byte[] decodedBytes = Base64.getDecoder().decode(base64Credentials);
            String decoded = new String(decodedBytes, StandardCharsets.UTF_8);

            // 3️⃣ Extract credentials safely
            String[] credentials = decoded.split(":", 2);
            if (credentials.length != 2) {
                logger.warn("Invalid Basic auth format for path: {}", request.getRequestURI());
                sendUnauthorized(response, request, "Invalid Authorization format");
                return;
            }

            String username = credentials[0].trim();
            String password = credentials[1];

            // 4️⃣ Fetch user
            Optional<User> optionalUser = userRepository.findByUsername(username);

            if (optionalUser.isEmpty()) {
                logger.warn("Authentication failed for username: {}", username);
                sendUnauthorized(response, request, "Invalid credentials");
                return;
            }

            User user = optionalUser.get();

            // 5️⃣ Validate password
            if (!passwordEncoder.matches(password, user.getPassword())) {
                logger.warn("Invalid password attempt for username: {}", username);
                sendUnauthorized(response, request, "Invalid credentials");
                return;
            }

            // 6️⃣ Check user status
            if (user.getStatus() != Status.ACTIVE) {
                logger.warn("Inactive user attempted login: {}", username);
                sendForbidden(response, request, "User account is not active");
                return;
            }

            // 7️⃣ Attach user to request
            request.setAttribute(AUTH_USER_ATTR, user);

            // 8️⃣ Continue chain
            filterChain.doFilter(request, response);

        } catch (IllegalArgumentException e) {
            logger.error("Base64 decoding failed for path: {}", request.getRequestURI());
            sendUnauthorized(response, request, "Invalid Authorization format");
        }
    }

    private void sendUnauthorized(HttpServletResponse response,
                                  HttpServletRequest request,
                                  String message) throws IOException {

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");

        Map<String, Object> errorResponse = Map.of(
                "timestamp", LocalDateTime.now(),
                "status", 401,
                "error", "UNAUTHORIZED",
                "message", message,
                "path", request.getRequestURI()
        );

        objectMapper.writeValue(response.getOutputStream(), errorResponse);
    }

    private void sendForbidden(HttpServletResponse response,
                               HttpServletRequest request,
                               String message) throws IOException {

        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("application/json");

        Map<String, Object> errorResponse = Map.of(
                "timestamp", LocalDateTime.now(),
                "status", 403,
                "error", "FORBIDDEN",
                "message", message,
                "path", request.getRequestURI()
        );

        objectMapper.writeValue(response.getOutputStream(), errorResponse);
    }
}