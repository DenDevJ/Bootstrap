package ru.kata.spring.boot_security.demo.controller;
import ru.kata.spring.boot_security.demo.model.User;
import ru.kata.spring.boot_security.demo.model.Role;
import ru.kata.spring.boot_security.demo.service.UserService;
import ru.kata.spring.boot_security.demo.service.RoleService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.ModelAndView;
import java.util.HashSet;
import java.util.Set;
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
        mav.addObject("users", userService.findAll());
        mav.addObject("allRoles", roleService.findAll());
        // Добавляем роль текущего пользователя для кнопки переключения
        String email = authentication.getName();
        User currentUser = userService.findByEmail(email);
        if (currentUser != null && !currentUser.getRoles().isEmpty()) {
            String currentRole = currentUser.getRoles().iterator().next().getName();
            mav.addObject("currentUserRole", currentRole.replace("ROLE_", ""));
        } else {
            mav.addObject("currentUserRole", "ADMIN");
        }
        return mav;
    }
    @GetMapping("/addUser")
    public ModelAndView showAddForm() {
        ModelAndView mav = new ModelAndView("addUser");
        mav.addObject("user", new User());
        mav.addObject("allRoles", roleService.findAll());
        return mav;
    }
    @PostMapping("/addUser")
    public ModelAndView addUser(@ModelAttribute User user,
                                @RequestParam(value = "roleIds", required = false) Set<Long> roleIds) {
        if (roleIds != null && !roleIds.isEmpty()) {
            user.setRoles(new HashSet<>(roleService.findAllByIds(roleIds)));
        }
        userService.save(user);
        return new ModelAndView("redirect:/admin");
    }
    @GetMapping("/edit")
    public ModelAndView showEditForm(@RequestParam("id") Long id) {
        ModelAndView mav = new ModelAndView("editUser");
        mav.addObject("user", userService.findById(id));
        mav.addObject("allRoles", roleService.findAll());
        return mav;
    }
    @PostMapping("/editUser")
    public ModelAndView editUser(@RequestParam("id") Long id,
                                 @RequestParam("firstName") String firstName,
                                 @RequestParam("lastName") String lastName,
                                 @RequestParam("age") int age,
                                 @RequestParam("email") String email,
                                 @RequestParam(value = "password", required = false) String password,
                                 @RequestParam(value = "roleIds", required = false) Set<Long> roleIds) {
        User existingUser = userService.findById(id);
        if (existingUser != null) {
            existingUser.setFirstName(firstName);
            existingUser.setLastName(lastName);
            existingUser.setAge(age);
            existingUser.setEmail(email);
            if (password != null && !password.isEmpty()) {
                existingUser.setPassword(password);
            }
            if (roleIds != null && !roleIds.isEmpty()) {
                existingUser.setRoles(new HashSet<>(roleService.findAllByIds(roleIds)));
            }
            userService.update(existingUser);
        }
        return new ModelAndView("redirect:/admin");
    }
    @PostMapping("/deleteUser")
    public ModelAndView deleteUser(@RequestParam("id") Long id) {
        userService.delete(id);
        return new ModelAndView("redirect:/admin");
    }
    // ЭНДПОИНТ ДЛЯ ПЕРЕКЛЮЧЕНИЯ РОЛИ ТЕКУЩЕГО ПОЛЬЗОВАТЕЛЯ
    @PostMapping("/switchRole")
    public ModelAndView switchRole(@RequestParam("role") String roleName,
                                   Authentication authentication) {
        String email = authentication.getName();
        User currentUser = userService.findByEmail(email);
        Role role = roleService.findByName(roleName);
        if (currentUser != null && role != null) {
            currentUser.getRoles().clear();
            currentUser.getRoles().add(role);
            userService.update(currentUser);
        }
        return new ModelAndView("redirect:/user");
    }
    @PostMapping("/user/{userId}/role/{roleId}/add")
    public ModelAndView addRoleToUser(@PathVariable Long userId, @PathVariable Long roleId) {
        User user = userService.findById(userId);
        Role role = roleService.findById(roleId);
        if (user != null && role != null) {
            user.getRoles().add(role);
            userService.update(user);
        }
        return new ModelAndView("redirect:/admin/edit?id=" + userId);
    }
    @PostMapping("/user/{userId}/role/{roleId}/remove")
    public ModelAndView removeRoleFromUser(@PathVariable Long userId, @PathVariable Long roleId) {
        User user = userService.findById(userId);
        Role role = roleService.findById(roleId);
        if (user != null && role != null) {
            user.getRoles().remove(role);
            userService.update(user);
        }
        return new ModelAndView("redirect:/admin/edit?id=" + userId);
    }
}