package ru.kata.spring.boot_security.demo.service;

import ru.kata.spring.boot_security.demo.dao.UserDao;
import ru.kata.spring.boot_security.demo.model.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private final UserDao userDao;
    private final PasswordEncoder passwordEncoder; // ИСПРАВЛЕНО: используем интерфейс

    public UserServiceImpl(UserDao userDao, PasswordEncoder passwordEncoder) { // ИСПРАВЛЕНО: используем интерфейс
        this.userDao = userDao;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void save(User user) {
        validateUserForSave(user);

        if (existsByEmail(user.getEmail())) {
            throw new RuntimeException("User with email " + user.getEmail() + " already exists");
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        userDao.save(user);
    }

    @Override
    @Transactional
    public void update(User user) {
        validateUserForUpdate(user);

        User existingUser = findById(user.getId());
        if (existingUser == null) {
            throw new RuntimeException("User not found with id: " + user.getId());
        }

        if (user.getEmail() != null && !user.getEmail().isEmpty()) {
            User userWithSameEmail = findByEmail(user.getEmail());
            if (userWithSameEmail != null && !userWithSameEmail.getId().equals(user.getId())) {
                throw new RuntimeException("User with email " + user.getEmail() + " already exists");
            }
            existingUser.setEmail(user.getEmail());
        }

        if (user.getFirstName() != null) {
            existingUser.setFirstName(user.getFirstName());
        }
        if (user.getLastName() != null) {
            existingUser.setLastName(user.getLastName());
        }
        if (user.getAge() != null) {
            existingUser.setAge(user.getAge());
        }

        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            existingUser.setPassword(passwordEncoder.encode(user.getPassword()));
        }

        if (user.getRoles() != null && !user.getRoles().isEmpty()) {
            existingUser.setRoles(user.getRoles());
        }

        userDao.update(existingUser);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }

        if (!existsById(id)) {
            throw new RuntimeException("User not found with id: " + id);
        }

        userDao.delete(id);
    }

    @Override
    public User findById(Long id) {
        if (id == null) {
            return null;
        }
        return userDao.findByIdWithRoles(id);
    }

    @Override
    public User findByEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return null;
        }
        return userDao.findByEmailWithRoles(email);
    }

    @Override
    public List<User> findAll() {
        return userDao.findAllWithRoles();
    }

    @Override
    public boolean existsById(Long id) {
        if (id == null) {
            return false;
        }
        return userDao.existsById(id);
    }

    @Override
    public boolean existsByEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        return userDao.existsByEmail(email);
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = findByEmail(email);
        if (user == null) {
            throw new UsernameNotFoundException("User not found with email: " + email);
        }
        return user;
    }

    // ========== PRIVATE VALIDATION METHODS ==========

    /**
     * Проверяет, что строка не null и не пустая
     */
    private void validateRequiredField(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty");
        }
    }

    /**
     * Проверяет, что пользователь не null
     */
    private void validateUserNotNull(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }
    }

    /**
     * Валидация при сохранении нового пользователя
     */
    private void validateUserForSave(User user) {
        validateUserNotNull(user);
        validateRequiredField(user.getEmail(), "Email");
        validateRequiredField(user.getPassword(), "Password");
        validateRequiredField(user.getFirstName(), "First name");
        validateRequiredField(user.getLastName(), "Last name");
    }

    /**
     * Валидация при обновлении пользователя
     */
    private void validateUserForUpdate(User user) {
        validateUserNotNull(user);
        if (user.getId() == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
    }
}