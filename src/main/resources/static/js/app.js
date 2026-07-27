// ============================================
// ГЛОБАЛЬНЫЕ ПЕРЕМЕННЫЕ
// ============================================
const ADMIN_API_URL = '/api/admin';
const USER_API_URL = '/api/user';
let currentUser = null;
let deleteUserId = null;

// ============================================
// ИНИЦИАЛИЗАЦИЯ
// ============================================
$(document).ready(function() {
    // Загружаем текущего пользователя
    loadCurrentUser();

    // Загружаем роли для модального окна
    loadRoles();

    // Загружаем список пользователей
    loadUsers();

    // Обработчики событий
    $('#addUserBtn').click(openAddModal);
    $('#saveUserBtn').click(saveUser);
    $('#confirmDeleteBtn').click(confirmDelete);
});

// ============================================
// ЗАГРУЗКА ДАННЫХ (FETCH API)
// ============================================

// Загрузка текущего пользователя
function loadCurrentUser() {
    fetch(`${USER_API_URL}/current`)
        .then(response => {
            if (!response.ok) throw new Error('Ошибка загрузки текущего пользователя');
            return response.json();
        })
        .then(user => {
            currentUser = user;
            displayCurrentUser(user);

            // Если пользователь не админ, скрываем кнопку "Добавить"
            const isAdmin = user.roles && user.roles.some(r => r.name === 'ROLE_ADMIN');
            if (!isAdmin) {
                $('#addUserBtn').hide();
            }
        })
        .catch(error => {
            console.error('Error:', error);
        });
}

// Отображение текущего пользователя (уже отображается через Thymeleaf)
function displayCurrentUser(user) {
    // Thymeleaf уже отображает эту информацию
    // Эта функция может использоваться для дополнительных действий
}

// Загрузка всех пользователей
function loadUsers() {
    fetch(`${ADMIN_API_URL}/users`)
        .then(response => {
            if (!response.ok) throw new Error('Ошибка загрузки пользователей');
            return response.json();
        })
        .then(users => {
            renderUserTable(users);
        })
        .catch(error => {
            console.error('Error:', error);
            showAlert('Не удалось загрузить пользователей', 'danger');
        });
}

// Загрузка ролей для модального окна
function loadRoles() {
    fetch(`${ADMIN_API_URL}/roles`)
        .then(response => {
            if (!response.ok) throw new Error('Ошибка загрузки ролей');
            return response.json();
        })
        .then(roles => {
            populateRolesSelect(roles);
        })
        .catch(error => {
            console.error('Error:', error);
            showAlert('Не удалось загрузить роли', 'danger');
        });
}

// ============================================
// ОТРИСОВКА ТАБЛИЦЫ
// ============================================

function renderUserTable(users) {
    const tbody = $('#userTableBody');
    tbody.empty();

    if (!users || users.length === 0) {
        tbody.append(`
            <tr>
                <td colspan="4" class="text-center">Нет пользователей</td>
            </tr>
        `);
        return;
    }

    users.forEach(user => {
        // Формируем строку с ролями в виде бейджей
        let rolesHtml = '';
        if (user.roles && user.roles.length > 0) {
            user.roles.forEach(role => {
                rolesHtml += `<span class="role-badge">${role.name}</span> `;
            });
        } else {
            rolesHtml = '<span class="text-muted">Нет ролей</span>';
        }

        // Проверяем, является ли текущий пользователь ADMIN
        const isAdmin = currentUser && currentUser.roles &&
            currentUser.roles.some(r => r.name === 'ROLE_ADMIN');

        let actionsHtml = '';
        if (isAdmin) {
            actionsHtml = `
                <button class="btn btn-sm btn-warning btn-actions edit-btn" data-id="${user.id}">
                    <i class="fas fa-edit"></i>
                </button>
                <button class="btn btn-sm btn-danger btn-actions delete-btn" data-id="${user.id}" data-name="${user.firstName} ${user.lastName}">
                    <i class="fas fa-trash"></i>
                </button>
            `;
        } else {
            actionsHtml = '<span class="text-muted">Только просмотр</span>';
        }

        const row = `
            <tr>
                <td>${user.id}</td>
                <td>${user.email}</td>
                <td>${rolesHtml}</td>
                <td>${actionsHtml}</td>
            </tr>
        `;
        tbody.append(row);
    });

    // Назначаем обработчики для кнопок Edit и Delete
    $('.edit-btn').click(function() {
        const id = $(this).data('id');
        openEditModal(id);
    });

    $('.delete-btn').click(function() {
        const id = $(this).data('id');
        const name = $(this).data('name');
        openDeleteModal(id, name);
    });
}

// ============================================
// ЗАПОЛНЕНИЕ SELECT С РОЛЯМИ
// ============================================

function populateRolesSelect(roles) {
    const select = $('#roles');
    select.empty();

    roles.forEach(role => {
        select.append(`<option value="${role.id}">${role.name}</option>`);
    });
}

// ============================================
// РАБОТА С МОДАЛЬНЫМ ОКНОМ (ДОБАВЛЕНИЕ/РЕДАКТИРОВАНИЕ)
// ============================================

// Открытие модального окна для добавления
function openAddModal() {
    $('#modalTitle').text('Добавление пользователя');
    $('#userId').val('');
    $('#firstName').val('');
    $('#lastName').val('');
    $('#age').val('');
    $('#email').val('');
    $('#password').val('');
    $('#password').prop('required', true);
    $('#passwordHint').text('Введите пароль для нового пользователя');
    $('#roles option').prop('selected', false);

    // Показываем модальное окно
    const modal = new bootstrap.Modal(document.getElementById('userModal'));
    modal.show();
}

// Открытие модального окна для редактирования
function openEditModal(id) {
    // Загружаем данные пользователя
    fetch(`${ADMIN_API_URL}/users/${id}`)
        .then(response => {
            if (!response.ok) throw new Error('Ошибка загрузки пользователя');
            return response.json();
        })
        .then(user => {
            $('#modalTitle').text('Редактирование пользователя');
            $('#userId').val(user.id);
            $('#firstName').val(user.firstName || '');
            $('#lastName').val(user.lastName || '');
            $('#age').val(user.age || '');
            $('#email').val(user.email || '');
            $('#password').val('');
            $('#password').prop('required', false);
            $('#passwordHint').text('Оставьте пустым, чтобы не менять пароль');

            // Выбираем роли пользователя
            $('#roles option').prop('selected', false);
            if (user.roles) {
                user.roles.forEach(role => {
                    $(`#roles option[value="${role.id}"]`).prop('selected', true);
                });
            }

            // Показываем модальное окно
            const modal = new bootstrap.Modal(document.getElementById('userModal'));
            modal.show();
        })
        .catch(error => {
            console.error('Error:', error);
            showAlert('Не удалось загрузить данные пользователя', 'danger');
        });
}

// ============================================
// МОДАЛЬНОЕ ОКНО ПОДТВЕРЖДЕНИЯ УДАЛЕНИЯ
// ============================================

function openDeleteModal(id, name) {
    deleteUserId = id;
    $('#deleteUserName').text(name || 'без имени');
    const modal = new bootstrap.Modal(document.getElementById('deleteModal'));
    modal.show();
}

function confirmDelete() {
    if (deleteUserId) {
        deleteUser(deleteUserId);
        const modal = bootstrap.Modal.getInstance(document.getElementById('deleteModal'));
        modal.hide();
        deleteUserId = null;
    }
}

// ============================================
// СОХРАНЕНИЕ ПОЛЬЗОВАТЕЛЯ (CREATE/UPDATE)
// ============================================

function saveUser() {
    // Собираем данные из формы
    const id = $('#userId').val();
    const firstName = $('#firstName').val();
    const lastName = $('#lastName').val();
    const age = $('#age').val();
    const email = $('#email').val();
    const password = $('#password').val();

    // Получаем выбранные роли
    const selectedRoles = [];
    $('#roles option:selected').each(function() {
        selectedRoles.push({
            id: parseInt($(this).val())
        });
    });

    // Валидация
    if (!firstName || !lastName || !age || !email) {
        showAlert('Заполните все обязательные поля', 'warning');
        return;
    }

    if (selectedRoles.length === 0) {
        showAlert('Выберите хотя бы одну роль', 'warning');
        return;
    }

    // Формируем данные для отправки
    const userData = {
        firstName: firstName,
        lastName: lastName,
        age: parseInt(age),
        email: email,
        roles: selectedRoles
    };

    // Добавляем пароль только если он заполнен
    if (password) {
        userData.password = password;
    }

    // Определяем, создание это или обновление
    const isNew = !id || id === '';
    const url = isNew ? `${ADMIN_API_URL}/users` : `${ADMIN_API_URL}/users/${id}`;
    const method = isNew ? 'POST' : 'PUT';

    // Отправляем запрос
    fetch(url, {
        method: method,
        headers: {
            'Content-Type': 'application/json'
        },
        body: JSON.stringify(userData)
    })
        .then(response => {
            if (!response.ok) throw new Error('Ошибка сохранения');
            return response.json();
        })
        .then(user => {
            // Закрываем модальное окно
            const modal = bootstrap.Modal.getInstance(document.getElementById('userModal'));
            modal.hide();

            // Показываем уведомление
            showAlert(isNew ? 'Пользователь создан!' : 'Пользователь обновлен!', 'success');

            // Обновляем таблицу (без перезагрузки страницы!)
            loadUsers();
        })
        .catch(error => {
            console.error('Error:', error);
            showAlert('Ошибка при сохранении пользователя', 'danger');
        });
}

// ============================================
// УДАЛЕНИЕ ПОЛЬЗОВАТЕЛЯ
// ============================================

function deleteUser(id) {
    fetch(`${ADMIN_API_URL}/users/${id}`, {
        method: 'DELETE'
    })
        .then(response => {
            if (!response.ok) throw new Error('Ошибка удаления');
            showAlert('Пользователь удален!', 'success');
            // Обновляем таблицу (без перезагрузки страницы!)
            loadUsers();
        })
        .catch(error => {
            console.error('Error:', error);
            showAlert('Ошибка при удалении пользователя', 'danger');
        });
}

// ============================================
// ВСПОМОГАТЕЛЬНЫЕ ФУНКЦИИ
// ============================================

// Показ уведомлений (Alert)
function showAlert(message, type = 'success') {
    const alertHtml = `
        <div class="alert alert-${type} alert-dismissible fade show" role="alert">
            <i class="fas fa-${type === 'success' ? 'check-circle' : type === 'danger' ? 'exclamation-circle' : 'info-circle'}"></i>
            ${message}
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
    `;

    // Удаляем старые алерты
    $('.alert').remove();

    // Вставляем новый алерт
    $(alertHtml).insertAfter('.container h1');

    // Автоматически скрываем через 3 секунды
    setTimeout(() => {
        $('.alert').fadeOut(500, function() {
            $(this).remove();
        });
    }, 3000);
}