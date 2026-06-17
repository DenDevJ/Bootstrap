package ru.kata.spring.boot_security.demo.controller;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;
import ru.kata.spring.boot_security.demo.model.User;
import ru.kata.spring.boot_security.demo.service.UserService;
@Controller
public class UserController {
    private final UserService userService;
    public UserController(UserService userService) {
        this.userService = userService;
    }
    @GetMapping("/user")
    public ModelAndView userPage() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        User user = userService.findByEmail(email);
        ModelAndView mav = new ModelAndView("user");
        mav.addObject("user", user);
        // Добавляем роль текущего пользователя для переключателя
        if (user != null && !user.getRoles().isEmpty()) {
            String currentRole = user.getRoles().iterator().next().getName();
            mav.addObject("currentUserRole", currentRole.replace("ROLE_", ""));
        } else {
            mav.addObject("currentUserRole", "USER");
        }
        return mav;
    }
}