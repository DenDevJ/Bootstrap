package ru.kata.spring.boot_security.demo.dao;
import ru.kata.spring.boot_security.demo.model.Role;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.NoResultException;
import java.util.List;
import java.util.Set;
import java.util.HashSet;
@Repository
public class RoleDaoImpl implements RoleDao {
    @PersistenceContext
    private EntityManager entityManager;
    @Override
    @Transactional
    public void save(Role role) {
        if (role == null) {
            throw new IllegalArgumentException("Role cannot be null");
        }
        if (role.getName() == null || role.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Role name cannot be empty");
        }
        entityManager.persist(role);
    }
    @Override
    @Transactional
    public void update(Role role) {
        if (role == null || role.getId() == null) {
            throw new IllegalArgumentException("Role and role ID cannot be null");
        }
        if (role.getName() == null || role.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Role name cannot be empty");
        }
        entityManager.merge(role);
    }
    @Override
    @Transactional
    public void delete(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Role ID cannot be null");
        }
        Role role = findById(id);
        if (role != null) {
            entityManager.remove(entityManager.contains(role) ? role : entityManager.merge(role));
        } else {
            throw new RuntimeException("Role not found with id: " + id);
        }
    }
    @Override
    public Role findById(Long id) {
        if (id == null) {
            return null;
        }
        return entityManager.find(Role.class, id);
    }
    @Override
    public Role findByName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return null;
        }
        try {
            return entityManager.createQuery(
                            "SELECT r FROM Role r WHERE r.name = :name",
                            Role.class)
                    .setParameter("name", name.trim())
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }
    @Override
    public List<Role> findAll() {
        return entityManager.createQuery(
                        "SELECT r FROM Role r ORDER BY r.id",
                        Role.class)
                .getResultList();
    }
    @Override
    public Set<Role> findAllByIds(Set<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return new HashSet<>();
        }
        List<Role> roles = entityManager.createQuery(
                        "SELECT r FROM Role r WHERE r.id IN :ids",
                        Role.class)
                .setParameter("ids", ids)
                .getResultList();
        return new HashSet<>(roles);
    }
}