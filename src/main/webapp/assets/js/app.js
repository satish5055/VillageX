document.addEventListener('DOMContentLoaded', () => {
    // Confirmation dialog for destructive actions
    document.querySelectorAll('[data-confirm]').forEach((el) => {
        el.addEventListener('click', (e) => {
            if (!confirm(el.dataset.confirm)) {
                e.preventDefault();
            }
        });
    });

    // High Contrast accessibility mode
    const contrastKey = 'vx_high_contrast';
    const contrastBtn = document.getElementById('vxContrastToggle');
    if (localStorage.getItem(contrastKey) === '1') {
        document.body.classList.add('vx-high-contrast');
    }
    if (contrastBtn) {
        contrastBtn.addEventListener('click', () => {
            const active = document.body.classList.toggle('vx-high-contrast');
            localStorage.setItem(contrastKey, active ? '1' : '0');
        });
    }

    // Password show/hide toggles
    document.querySelectorAll('[data-toggle-password]').forEach((btn) => {
        btn.addEventListener('click', () => {
            const targetId = btn.getAttribute('data-toggle-password');
            const input = document.getElementById(targetId);
            if (!input) return;
            const isPwd = input.type === 'password';
            input.type = isPwd ? 'text' : 'password';
            const icon = btn.querySelector('i');
            if (icon) {
                icon.className = isPwd ? 'bi bi-eye-slash' : 'bi bi-eye';
            }
        });
    });

    // Lightweight loading indicator on form submit buttons
    document.querySelectorAll('form[data-loading]').forEach((form) => {
        form.addEventListener('submit', () => {
            const btn = form.querySelector('button[type="submit"]');
            if (btn && !btn.disabled) {
                btn.dataset.originalHtml = btn.innerHTML;
                btn.innerHTML = '<span class="spinner-border spinner-border-sm me-2" role="status" aria-hidden="true"></span>Processing...';
                btn.disabled = true;
            }
        });
    });
});
