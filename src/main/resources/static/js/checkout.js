console.log("✅ Checkout.js file has successfully loaded!");

document.addEventListener("DOMContentLoaded", function() {
    
    const checkoutModal = document.getElementById('checkoutModal');
    const qrContainer = document.getElementById('qrcode-container');
    
    if(checkoutModal) {
        console.log("✅ Modal found in the HTML!");

        checkoutModal.addEventListener('shown.bs.modal', function (event) {
            console.log("✅ Modal CSS fade animation finished!");
            
            qrContainer.innerHTML = "";
            document.getElementById('utrNumber').value = ""; 

            const button = event.relatedTarget;
            const appointmentId = button.getAttribute('data-appt-id');
            let amount = button.getAttribute('data-amount'); // Changed 'const' to 'let' so we can fix it if it's empty
            
            console.log("🔍 Data extracted -> ID:", appointmentId, "| Amount: ₹", amount);

            // --- THE FAILSAFE ---
            if (!amount || amount.trim() === "") {
                amount = "0.0";
                console.error("Warning: No amount found on button, defaulting to 0.0");
            }

            // --- THE FIX: We added 'modalSubmitAmount' to send data to Spring Boot ---
            document.getElementById('modalAppointmentId').value = appointmentId;
            document.getElementById('modalSubmitAmount').value = amount; 
            document.getElementById('modalDisplayAmount').innerText = "₹" + amount;

            const clinicUPI = "vedant.z@ptyes";
            const clinicName = "DentaCare Dental Clinic";
            const upiString = `upi://pay?pa=${clinicUPI}&pn=${clinicName}&am=${amount}&tn=Appt_${appointmentId}`;
            
            console.log("🔍 Generating QR code for string:", upiString);

            try {
                new QRCode(qrContainer, {
                    text: upiString,
                    width: 200,
                    height: 200,
                    colorDark : "#198754", 
                    colorLight : "#f8f9fa", 
                    correctLevel : QRCode.CorrectLevel.H 
                });
                console.log("✅ QR Code successfully drawn on screen!");
            } catch (e) {
                console.error("❌ ERROR: qrcode.js failed to draw ->", e);
            }
        });
    } else {
        console.error("❌ ERROR: checkoutModal ID not found on this page.");
    }
	
	// --- CASH VS UPI TOGGLE LOGIC ---
    const radioButtons = document.querySelectorAll('.payment-toggle');
    const upiSection = document.getElementById('upiSection');
    const cashSection = document.getElementById('cashSection');
    const hiddenPaymentMode = document.getElementById('hiddenPaymentMode');
    const utrInput = document.getElementById('utrNumber');
    const completeBtn = document.getElementById('completeBtn');

    if(radioButtons.length > 0) {
        radioButtons.forEach(radio => {
            radio.addEventListener('change', function() {
                if (this.value === 'CASH') {
                    // Switch to Cash Mode
                    upiSection.classList.add('d-none'); // Hide QR and UTR
                    cashSection.classList.remove('d-none'); // Show Cash instructions
                    hiddenPaymentMode.value = 'CASH'; // Update database payload
                    utrInput.removeAttribute('required'); // Stop HTML5 validation
                    utrInput.value = ''; // Clear any typed numbers
                    completeBtn.innerText = "Confirm Cash Collected";
                } else {
                    // Switch to UPI Mode
                    upiSection.classList.remove('d-none');
                    cashSection.classList.add('d-none');
                    hiddenPaymentMode.value = 'UPI';
                    utrInput.setAttribute('required', 'required'); // Enforce UTR again
                    completeBtn.innerText = "Verify UTR & Complete Bill";
                }
            });
        });
    }
});