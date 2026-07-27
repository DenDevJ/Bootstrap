package ru.kata.spring.boot_security.demo.controller;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;
import ru.kata.spring.boot_security.demo.model.Role;
import ru.kata.spring.boot_security.demo.model.User;
import ru.kata.spring.boot_security.demo.service.RoleService;
import ru.kata.spring.boot_security.demo.service.UserService;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin")
public class AdminController {
    private final UserService userService;
    private final RoleService roleService;
    public AdminController(UserService userService, RoleService roleService) {
        this.userService = userService;
        this.roleService = roleService;
    }
    @GetMapping
    public ModelAndView adminPage(Authentication authentication) {
        ModelAndView mav = new ModelAndView("admin");
        String email = authentication.getName();
        User currentUser = userService.findByEmail(email);
        if (currentUser != null) {
            String roles = currentUser.getRoles().stream()
                    .map(role -> role.getName().replace("ROLE_", ""))
                    .collect(Collectors.joining(", "));
            List<Role> allRoles = roleService.findAll();
            mav.addObject("user", currentUser);
            mav.addObject("roles", roles);
            mav.addObject("allRoles", allRoles);
        }
        return mav;
    }
}