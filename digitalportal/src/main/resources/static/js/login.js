document.addEventListener('DOMContentLoaded', function() {
    const loginForm = document.getElementById('loginForm');
    const usernameInput = document.getElementById('username');
    const passwordInput = document.getElementById('password');
    const loginButton = document.getElementById('loginButton');
    const alertContainer = document.getElementById('alertContainer');

    if (loginForm) {
        loginForm.addEventListener('submit', handleLogin);
    }

    if (usernameInput) {
        usernameInput.addEventListener('input', clearErrors);
        usernameInput.addEventListener('blur', validateUsername);
    }

    if (passwordInput) {
        passwordInput.addEventListener('input', clearErrors);
        passwordInput.addEventListener('blur', validatePassword);
    }

    function handleLogin(event) {
        event.preventDefault();
        
        if (!validateForm()) {
            return;
        }

        setLoading(true);

        setTimeout(function() {
            loginForm.submit();
        }, 500);
    }

    function validateForm() {
        let isValid = true;

        if (!validateUsername()) {
            isValid = false;
        }

        if (!validatePassword()) {
            isValid = false;
        }

        return isValid;
    }

    function validateUsername() {
        const username = usernameInput.value.trim();
        const errorElement = document.getElementById('usernameError');
        
        if (username === '') {
            showError(usernameInput, errorElement, 'Username is required');
            return false;
        }

        if (username.length < 3) {
            showError(usernameInput, errorElement, 'Username must be at least 3 characters');
            return false;
        }

        clearError(usernameInput, errorElement);
        return true;
    }

    function validatePassword() {
        const password = passwordInput.value;
        const errorElement = document.getElementById('passwordError');
        
        if (password === '') {
            showError(passwordInput, errorElement, 'Password is required');
            return false;
        }

        clearError(passwordInput, errorElement);
        return true;
    }

    function showError(input, errorElement, message) {
        input.classList.add('error');
        if (errorElement) {
            errorElement.textContent = message;
            errorElement.style.display = 'block';
        }
    }

    function clearError(input, errorElement) {
        input.classList.remove('error');
        if (errorElement) {
            errorElement.style.display = 'none';
        }
    }

    function clearErrors() {
        clearError(usernameInput, document.getElementById('usernameError'));
        clearError(passwordInput, document.getElementById('passwordError'));
    }

    function setLoading(loading) {
        if (loading) {
            loginButton.classList.add('loading');
            loginButton.disabled = true;
        } else {
            loginButton.classList.remove('loading');
            loginButton.disabled = false;
        }
    }

    function showAlert(type, message) {
        if (alertContainer) {
            alertContainer.className = 'login-alert login-alert-' + type + ' show';
            alertContainer.textContent = message;
        }
    }

    function hideAlert() {
        if (alertContainer) {
            alertContainer.classList.remove('show');
        }
    }

    window.showAlert = showAlert;
    window.hideAlert = hideAlert;
});
