package com.dtsolution.auth.config;

import com.dtsolution.auth.model.UserSession;
import com.dtsolution.auth.repository.UserRepository;
import com.dtsolution.auth.repository.UserSessionRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class LoginSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final UserRepository userRepository;
    private final UserSessionRepository userSessionRepository;

    @Override
    @Transactional
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException {

        String username = authentication.getName();
        System.out.println("=== LoginSuccessHandler 실행됨. username: " + username);

        userRepository.findByUsername(username).ifPresent(user -> {
            user.setLastLoginAt(LocalDateTime.now());
            userRepository.save(user);

            String sessionId = request.getSession(false) != null
                    ? request.getSession(false).getId()
                    : request.getSession().getId();
            String ip = getClientIp(request);
            String userAgent = request.getHeader("User-Agent");

            System.out.println("=== sessionId: " + sessionId);
            System.out.println("=== ip: " + ip);

            UserSession userSession = new UserSession();
            userSession.setUser(user);
            userSession.setSessionToken(sessionId);
            userSession.setIpAddress(ip);
            userSession.setUserAgent(userAgent);
            userSession.setLoginAt(LocalDateTime.now());
            userSession.setActive(true);

            UserSession saved = userSessionRepository.save(userSession);
            System.out.println("=== 세션 저장 완료. id: " + saved.getId());
        });

        getRedirectStrategy().sendRedirect(request, response, "/home");
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty()) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}
