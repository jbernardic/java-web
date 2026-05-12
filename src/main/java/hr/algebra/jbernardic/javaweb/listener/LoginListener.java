package hr.algebra.jbernardic.javaweb.listener;

import hr.algebra.jbernardic.javaweb.model.LoginHistory;
import hr.algebra.jbernardic.javaweb.repository.LoginHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.security.web.authentication.WebAuthenticationDetails;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class LoginListener {

    private final LoginHistoryRepository loginHistoryRepository;

    @EventListener
    public void onAuthenticationSuccess(AuthenticationSuccessEvent event) {
        var record = new LoginHistory();
        record.setUsername(event.getAuthentication().getName());
        record.setLoggedInAt(LocalDateTime.now());

        if (event.getAuthentication().getDetails() instanceof WebAuthenticationDetails details) {
            record.setIpAddress(details.getRemoteAddress());
        }

        loginHistoryRepository.save(record);
    }
}
