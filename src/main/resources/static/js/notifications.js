
document.addEventListener("DOMContentLoaded", function () {

    const urlParams = new URLSearchParams(window.location.search);

    // =========================
    // SUCCESS NOTIFICATIONS
    // =========================

    if (urlParams.has('bookingSuccess')) {
        Swal.fire({
            title: 'Booking Confirmed!',
            text: 'Thank you for choosing DentaCare. Your appointment has been successfully scheduled.',
            icon: 'success',
            confirmButtonColor: '#0d9488',
            timer: 4500,
            timerProgressBar: true
        });
        cleanUrl();
    }

    if (urlParams.has('doctorAdded')) {
        Swal.fire({
            title: 'Doctor Registered!',
            text: 'The new doctor has been successfully added to the system.',
            icon: 'success',
            confirmButtonColor: '#0d9488',
            timer: 4000,
            timerProgressBar: true
        });
        cleanUrl();
    }

    if (urlParams.has('receptionistAdded')) {
        Swal.fire({
            title: 'Staff Account Created!',
            text: 'The new receptionist account has been successfully generated.',
            icon: 'success',
            confirmButtonColor: '#0d9488',
            timer: 4000,
            timerProgressBar: true
        });
        cleanUrl();
    }

    if (urlParams.has('serviceSaved')) {
        Swal.fire({
            title: 'Catalogue Updated!',
            text: 'The dental treatment has been successfully saved to the system.',
            icon: 'success',
            confirmButtonColor: '#0d9488',
            timer: 4000,
            timerProgressBar: true
        });
        cleanUrl();
    }

    if (urlParams.has('serviceDeleted')) {
        Swal.fire({
            title: 'Treatment Removed!',
            text: 'The treatment has been removed from the catalogue.',
            icon: 'info',
            confirmButtonColor: '#0d9488',
            timer: 4000,
            timerProgressBar: true
        });
        cleanUrl();
    }

    if (urlParams.has('treatmentSaved')) {
        Swal.fire({
            title: 'Treatments Saved!',
            text: 'Patient treatment records have been successfully updated.',
            icon: 'success',
            confirmButtonColor: '#0d9488',
            timer: 4000,
            timerProgressBar: true
        });
        cleanUrl();
    }

    if (urlParams.has('prescriptionSaved')) {
        Swal.fire({
            title: 'Prescription Saved!',
            text: 'The prescription has been successfully recorded.',
            icon: 'success',
            confirmButtonColor: '#0d9488',
            timer: 4000,
            timerProgressBar: true
        });
        cleanUrl();
    }

    if (urlParams.has('emailSuccess')) {
        Swal.fire({
            title: 'Prescription Sent!',
            text: 'The prescription PDF has been emailed to the patient.',
            icon: 'success',
            confirmButtonColor: '#0d9488',
            timer: 4000,
            timerProgressBar: true
        });
        cleanUrl();
    }

    if (urlParams.has('invoiceGenerated')) {
        Swal.fire({
            title: 'Checkout Complete!',
            text: 'Payment recorded and invoice generated successfully.',
            icon: 'success',
            confirmButtonColor: '#0d9488',
            timer: 4500,
            timerProgressBar: true
        });
        cleanUrl();
    }

    if (urlParams.has('replySuccess')) {
        Swal.fire({
            title: 'Sent Successfully!',
            text: 'Your reply has been emailed to the patient.',
            icon: 'success',
            confirmButtonColor: '#0d9488',
            timer: 3000,
            timerProgressBar: true
        });
        cleanUrl();
    }

    if (urlParams.has('contactSuccess')) {
        Swal.fire({
            title: 'Message Sent!',
            text: 'Thank you for reaching out. Our team will get back to you shortly.',
            icon: 'success',
            confirmButtonColor: '#0d9488',
            timer: 4000,
            timerProgressBar: true
        });
        cleanUrl();
    }

    if (urlParams.has('resetSuccess')) {
        Swal.fire({
            title: 'Password Updated!',
            text: 'Your password has been successfully reset. You can now log in.',
            icon: 'success',
            confirmButtonColor: '#0d9488'
        });
        cleanUrl();
    }

    if (urlParams.has('logout')) {
        Swal.fire({
            title: 'Logged Out',
            text: 'You have been securely logged out of the system.',
            icon: 'info',
            confirmButtonColor: '#0d9488',
            timer: 3000,
            timerProgressBar: true
        });
        cleanUrl();
    }

    // =========================
    // ERROR NOTIFICATIONS
    // =========================

    if (urlParams.has('error')) {

        let errorTitle = 'Action Failed';
        let errorMessage = 'We could not process your request at this time. Please try again.';

        if (urlParams.get('error') === 'not_patient') {
            errorTitle = 'Verification Failed';
            errorMessage = "We couldn't find any appointment records for this email address.";
        }

        else if (urlParams.get('error') === 'send_failed') {
            errorTitle = 'Email Failed';
            errorMessage = 'Failed to send the email. Please try again.';
        }

        else if (urlParams.get('error') === 'not_found') {
            errorTitle = 'Record Not Found';
            errorMessage = 'The requested inquiry could not be found.';
        }

        else if (window.location.pathname.includes('/login')) {
            errorTitle = 'Login Failed';
            errorMessage = 'Invalid username or password. Please try again.';
        }

        else if (
            window.location.pathname.includes('/verify-otp') &&
            urlParams.get('error') === 'invalid'
        ) {
            errorTitle = 'Invalid Code';
            errorMessage = 'The OTP you entered is incorrect.';
        }

        else if (window.location.pathname.includes('/admin/receptionists')) {
            errorTitle = 'Account Creation Failed';
            errorMessage = 'An account with that email already exists.';
        }

        else if (window.location.pathname.includes('/forgot-password')) {
            errorTitle = 'Account Not Found';
            errorMessage = 'No registered staff account was found with that email.';
        }

        Swal.fire({
            title: errorTitle,
            text: errorMessage,
            icon: 'error',
            confirmButtonColor: '#dc3545'
        });

        cleanUrl();
    }

    // =========================
    // URL CLEANER
    // =========================

    function cleanUrl() {
		const url = new URL(window.location);
		
		url.searchParams.delete('error');
		url.searchParams.delete('resetSuccess');
		url.searchParams.delete('bookingSuccess');
        
		window.history.replaceState({ path: url.href }, '', url.href);
    }
});