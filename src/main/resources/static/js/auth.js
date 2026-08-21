async function login(email, password) {
    try {
        const data = await apiFetch('/auth/login', {
            method: 'POST',
            body: JSON.stringify({ email, password })
        });
        localStorage.setItem('token', data.token);
        localStorage.setItem('user', JSON.stringify({
            name: data.name,
            email: data.email,
            role: data.role
        }));
        // Redirect based on role
        if (data.role === 'ADMIN') {
            window.location.href = 'admin/dashboard.html';
        } else if (data.role === 'VENDOR') {
            window.location.href = 'vendor/dashboard.html';
        } else {
            window.location.href = 'index.html';
        }
    } catch (error) {
        showAlert(error.message, 'danger');
    }
}

async function register(name, email, password, role) {
    try {
        const data = await apiFetch('/auth/register', {
            method: 'POST',
            body: JSON.stringify({ name, email, password, role })
        });
        localStorage.setItem('token', data.token);
        localStorage.setItem('user', JSON.stringify({
            name: data.name,
            email: data.email,
            role: data.role
        }));
        if (data.role === 'VENDOR') {
            window.location.href = 'vendor/dashboard.html';
        } else {
            window.location.href = 'index.html';
        }
    } catch (error) {
        showAlert(error.message, 'danger');
    }
}
