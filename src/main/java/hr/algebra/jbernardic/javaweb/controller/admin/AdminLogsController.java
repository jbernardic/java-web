package hr.algebra.jbernardic.javaweb.controller.admin;

import hr.algebra.jbernardic.javaweb.repository.LoginHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin/logs")
@RequiredArgsConstructor
public class AdminLogsController {

    private final LoginHistoryRepository loginHistoryRepository;

    @GetMapping
    public String index(Model model) {
        model.addAttribute("records", loginHistoryRepository.findAllByOrderByLoggedInAtDesc());
        return "admin/logs";
    }
}
