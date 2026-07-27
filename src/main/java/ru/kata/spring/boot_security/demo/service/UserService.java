package ru.kata.spring.boot_security.demo.service;

import ru.kata.spring.boot_security.demo.model.User;
import org.springframework.security.core.userdetails.UserDetailsService;

import java.util.List;

public interface UserService extends UserDetailsService {

    // ========== БАЗОВЫЕ CRUD ОПЕРАЦИИ ==========

    void save(User user);
    void update(User user);
    void delete(Long id);

    // ========== ПОИСК ==========

    User findById(Long id);
    User findByEmail(String email);
    List<User> findAll();

    // ========== ПРОВЕРКА СУЩЕСТВОВАНИЯ ==========

    boolean existsById(Long id);
    boolean existsByEmail(String email);
}