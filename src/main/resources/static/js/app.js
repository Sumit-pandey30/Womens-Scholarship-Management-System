document.addEventListener('DOMContentLoaded', function () {
    // Auto-dismiss transient success alerts after 6 seconds
    const alerts = document.querySelectorAll('.alert-auto-dismiss');
    alerts.forEach(function (alertEl) {
        setTimeout(function () {
            if (window.bootstrap && bootstrap.Alert) {
                const bsAlert = bootstrap.Alert.getOrCreateInstance(alertEl);
                bsAlert.close();
            }
        }, 6000);
    });

    // Confirm deletion on scholarship delete forms
    const deleteForms = document.querySelectorAll('.confirm-delete-form');
    deleteForms.forEach(function (form) {
        form.addEventListener('submit', function (event) {
            const name = form.getAttribute('data-item-name') || 'this scholarship';
            if (!window.confirm('Are you sure you want to delete "' + name + '"? Linked applications will also be removed.')) {
                event.preventDefault();
            }
        });
    });
});
