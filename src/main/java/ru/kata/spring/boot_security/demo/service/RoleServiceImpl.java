package ru.kata.spring.boot_security.demo.service;
import ru.kata.spring.boot_security.demo.dao.RoleDao;
import ru.kata.spring.boot_security.demo.model.Role;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Set;
@Service
@Transactional(readOnly = true)
public class RoleServiceImpl implements RoleService {
    private final RoleDao roleDao;
    public RoleServiceImpl(RoleDao roleDao) {
        this.roleDao = roleDao;
    }
    @Override
    @Transactional
    public void save(Role role) {
        if (role == null) {
            throw new IllegalArgumentException("Role cannot be null");
        }
        if (role.getName() == null || role.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Role name cannot be empty");
        }
        if (findByName(role.getName()) != null) {
            throw new RuntimeException("Role with name " + role.getName() + " already exists");
        }
        roleDao.save(role);
    }
    @Override
    @Transactional
    public void update(Role role) {
        if (role == null || role.getId() == null) {
            throw new IllegalArgumentException("Role and role ID cannot be null");
        }
        if (findById(role.getId()) == null) {
            throw new RuntimeException("Role not found with id: " + role.getId());
        }
        roleDao.update(role);
    }
    @Override
    @Transactional
    public void delete(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Role ID cannot be null");
        }
        if (findById(id) == null) {
            throw new RuntimeException("Role not found with id: " + id);
        }
        roleDao.delete(id);
    }
    @Override
    public Role findById(Long id) {
        if (id == null) {
            return null;
        }
        return roleDao.findById(id);
    }
    @Override
    public Role findByName(String name) {
        return roleDao.findByName(name);
    }
    @Override
    public List<Role> findAll() {
        return roleDao.findAll();
    }
    @Override
    public Set<Role> findAllByIds(Set<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Set.of();
        }
        return roleDao.findAllByIds(ids);
    }
}