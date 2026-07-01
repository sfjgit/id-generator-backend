document.addEventListener('DOMContentLoaded', function() {
    initializeDashboard();
});

function initializeDashboard() {
    setupApplicationCards();
    setupLogoutConfirmation();
    setupResponsiveMenu();
}

function setupApplicationCards() {
    const cards = document.querySelectorAll('.application-card');
    cards.forEach((card, index) => {
        card.style.animationDelay = (index * 0.1) + 's';
        card.classList.add('fade-in-up');
    });
}

function setupLogoutConfirmation() {
    const logoutButton = document.getElementById('logoutButton');
    if (logoutButton) {
        logoutButton.addEventListener('click', function(e) {
            if (confirm('Are you sure you want to logout?')) {
                window.location.href = '/logout';
            } else {
                e.preventDefault();
            }
        });
    }
}

function setupResponsiveMenu() {
    const menuToggle = document.getElementById('menuToggle');
    const mobileMenu = document.getElementById('mobileMenu');
    
    if (menuToggle && mobileMenu) {
        menuToggle.addEventListener('click', function() {
            mobileMenu.classList.toggle('active');
        });
    }
}

function openApplication(applicationId) {
    const button = document.querySelector(`[data-application-id="${applicationId}"]`);
    if (button) {
        button.classList.add('loading');
        button.disabled = true;
        
        setTimeout(function() {
            window.location.href = `/applications/${applicationId}`;
        }, 300);
    }
}

function trackApplicationUsage(applicationId) {
    const data = {
        applicationId: applicationId,
        timestamp: new Date().toISOString()
    };
    
    console.log('Application accessed:', data);
}
