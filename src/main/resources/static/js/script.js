/**
 * Banking Management System - Main JavaScript
 * Handles UI interactions, form validation, and dynamic effects
 */

// ─────────────────────────── DOM Ready ──────────────────────────────
document.addEventListener('DOMContentLoaded', function () {

    // Auto-dismiss flash alerts after 5 seconds
    initAutoAlerts();

    // Animate numbers on page load (stat cards)
    initCounterAnimation();

    // Confirm dialogs for destructive actions
    initConfirmDialogs();

    // Amount input formatter
    initAmountFormatter();

    // Sidebar active link highlight
    initSidebarHighlight();

    // Form submit loading state
    initFormLoadingState();

    // Tooltip initialization
    initTooltips();
});

// ─────────────────────── Auto Dismiss Alerts ────────────────────────
function initAutoAlerts() {
    const alerts = document.querySelectorAll('.alert-auto-dismiss');
    alerts.forEach(function (alert) {
        setTimeout(function () {
            alert.style.transition = 'opacity 0.5s ease, transform 0.5s ease';
            alert.style.opacity = '0';
            alert.style.transform = 'translateY(-10px)';
            setTimeout(function () { alert.remove(); }, 500);
        }, 5000);
    });
}

// ──────────────────────── Counter Animation ──────────────────────────
function initCounterAnimation() {
    const counters = document.querySelectorAll('[data-counter]');
    counters.forEach(function (counter) {
        const target = parseInt(counter.getAttribute('data-counter'));
        const duration = 1500;
        const stepTime = Math.abs(Math.floor(duration / target)) || 50;
        let current = 0;

        const timer = setInterval(function () {
            current += Math.ceil(target / 30);
            if (current >= target) {
                current = target;
                clearInterval(timer);
            }
            counter.textContent = current.toLocaleString('en-IN');
        }, stepTime);
    });
}

// ──────────────────────── Confirm Dialogs ────────────────────────────
function initConfirmDialogs() {
    // Approve buttons
    document.querySelectorAll('[data-confirm-approve]').forEach(function (btn) {
        btn.addEventListener('click', function (e) {
            const name = this.getAttribute('data-confirm-approve');
            if (!confirm('✅ Approve user "' + name + '"?\nThis will generate their account number and activate their account.')) {
                e.preventDefault();
            }
        });
    });

    // Reject buttons
    document.querySelectorAll('[data-confirm-reject]').forEach(function (btn) {
        btn.addEventListener('click', function (e) {
            const name = this.getAttribute('data-confirm-reject');
            if (!confirm('❌ Reject user "' + name + '"?\nThis action will deny their registration.')) {
                e.preventDefault();
            }
        });
    });

    // Delete buttons
    document.querySelectorAll('[data-confirm-delete]').forEach(function (btn) {
        btn.addEventListener('click', function (e) {
            const name = this.getAttribute('data-confirm-delete');
            if (!confirm('🗑️ Delete user "' + name + '"?\nThis action cannot be undone!')) {
                e.preventDefault();
            }
        });
    });
}

// ──────────────────────── Amount Formatter ───────────────────────────
function initAmountFormatter() {
    document.querySelectorAll('input[type="number"][name="amount"]').forEach(function (input) {
        input.addEventListener('input', function () {
            // Remove leading zeros
            if (this.value.startsWith('0') && this.value.length > 1 && !this.value.startsWith('0.')) {
                this.value = parseFloat(this.value);
            }
            // Show formatted amount below
            const display = document.getElementById('amountDisplay');
            if (display && this.value) {
                const formatted = parseFloat(this.value).toLocaleString('en-IN', {
                    style: 'currency', currency: 'INR', minimumFractionDigits: 2
                });
                display.textContent = formatted;
                display.style.display = 'block';
            }
        });
    });
}

// ──────────────────────── Sidebar Highlight ──────────────────────────
function initSidebarHighlight() {
    const currentPath = window.location.pathname;
    document.querySelectorAll('.sidebar-item').forEach(function (link) {
        if (link.getAttribute('href') === currentPath) {
            link.classList.add('active');
        }
    });
}

// ──────────────────────── Form Loading State ─────────────────────────
function initFormLoadingState() {
    document.querySelectorAll('form[data-loading]').forEach(function (form) {
        form.addEventListener('submit', function () {
            const submitBtn = form.querySelector('button[type="submit"]');
            if (submitBtn) {
                submitBtn.disabled = true;
                const original = submitBtn.innerHTML;
                submitBtn.innerHTML = '<span class="spinner-border spinner-border-sm me-2" role="status"></span>Processing...';
                // Re-enable after 10 seconds (fallback)
                setTimeout(function () {
                    submitBtn.disabled = false;
                    submitBtn.innerHTML = original;
                }, 10000);
            }
        });
    });
}

// ──────────────────────── Bootstrap Tooltips ─────────────────────────
function initTooltips() {
    const tooltipTriggerList = document.querySelectorAll('[data-bs-toggle="tooltip"]');
    tooltipTriggerList.forEach(function (el) {
        new bootstrap.Tooltip(el);
    });
}

// ──────────────────────── Copy to Clipboard ──────────────────────────
function copyToClipboard(text, btn) {
    navigator.clipboard.writeText(text).then(function () {
        const original = btn.innerHTML;
        btn.innerHTML = '<i class="bi bi-check-lg"></i>';
        btn.classList.add('text-success');
        setTimeout(function () {
            btn.innerHTML = original;
            btn.classList.remove('text-success');
        }, 2000);
    });
}

// ──────────────────────── Search Debounce ────────────────────────────
let searchTimeout;
function debounceSearch(input, delay = 400) {
    clearTimeout(searchTimeout);
    searchTimeout = setTimeout(function () {
        if (input.form) input.form.submit();
    }, delay);
}

// ──────────────────────── Smooth Scroll ──────────────────────────────
document.querySelectorAll('a[href^="#"]').forEach(function (anchor) {
    anchor.addEventListener('click', function (e) {
        e.preventDefault();
        const target = document.querySelector(this.getAttribute('href'));
        if (target) {
            target.scrollIntoView({ behavior: 'smooth', block: 'start' });
        }
    });
});
