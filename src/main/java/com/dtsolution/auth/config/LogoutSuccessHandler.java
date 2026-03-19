package com.dtsolution.auth.config;

import com.dtsolution.auth.model.UserSession;
import com.dtsolution.auth.repository.UserSessionRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.SimpleUrlLogoutSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class LogoutSuccessHandler extends SimpleUrlLogoutSuccessHandler {

    private final UserSessionRepository userSessionRepository;

    @Override
    public void onLogoutSuccess(HttpServletRequest request,
                                HttpServletResponse response,
                                Authentication authentication) throws IOException {

        // 로그아웃 전에 세션 ID 가져오기
        HttpSession session = request.getSession(false);
        if (session != null) {
            String sessionToken = session.getId();

            // 해당 세션 이력에 로그아웃 시간 기록
            Optional<UserSession> userSession =
                    userSessionRepository.findBySessionTokenAndActiveTrue(sessionToken);

            userSession.ifPresent(s -> {
                s.setLogoutAt(LocalDateTime.now());
                s.setActive(false);  // Boolean active 필드
                userSessionRepository.save(s);
            });
        }

        getRedirectStrategy().sendRedirect(request, response, "/logout-complete");
    }
}
