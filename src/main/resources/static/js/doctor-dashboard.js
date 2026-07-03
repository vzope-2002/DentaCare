console.log("✅ Doctor Dashboard JS loaded!");

document.addEventListener("DOMContentLoaded", function() {
    
    const treatmentModal = document.getElementById('treatmentModal');
    
    if (treatmentModal) {
        treatmentModal.addEventListener('show.bs.modal', function (event) {
            
            // Grab the button that was clicked
            const button = event.relatedTarget;
            
            // Extract data from the button's data-* attributes
            const apptId = button.getAttribute('data-appt-id');
            const patientName = button.getAttribute('data-patient-name');
            
            // Inject the data into the hidden form input and the UI text span
            document.getElementById('modalApptId').value = apptId;
            document.getElementById('modalPatientName').textContent = patientName;
            
            // Security/UX Failsafe: Uncheck all boxes when opening a new modal
            // (Prevents accidentally charging Patient B for Patient A's treatments!)
            const checkboxes = treatmentModal.querySelectorAll('input[type="checkbox"]');
            checkboxes.forEach(cb => cb.checked = false);
            
            console.log("🔍 Opened Treatment Modal for Patient:", patientName, "| Appt ID:", apptId);
        });
    } else {
        console.error("❌ ERROR: treatmentModal ID not found on this page.");
    }
});