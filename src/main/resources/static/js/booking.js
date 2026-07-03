document.addEventListener("DOMContentLoaded", function() {
    
    // =======================================================
    // 1. DYNAMIC TIME BOUNDARY ENGINE (Your original code)
    // =======================================================
    const dateInput = document.getElementById('appointmentDate');
    if (dateInput) {
        dateInput.addEventListener('change', function() {
            const dateString = this.value; 
            const timeInput = document.getElementById('appointmentTime');
            const hint = document.getElementById('timeHint');
            
            if(!dateString) return;

            const selectedDate = new Date(dateString);
            const dayOfWeek = selectedDate.getDay(); 

            const today = new Date();
            const yyyy = today.getFullYear();
            const mm = String(today.getMonth() + 1).padStart(2, '0');
            const dd = String(today.getDate()).padStart(2, '0');
            const todayString = `${yyyy}-${mm}-${dd}`; 
            
            const isToday = (dateString === todayString);

            let minTime = "";
            let maxTime = "";
            let hintHtml = "";

            if (dayOfWeek === 0) {
                minTime = "10:00";
                maxTime = "14:00";
                hintHtml = `<span class="dc-time-hint__badge dc-time-hint__badge--sunday">Sunday Hours</span> Clinic open from 10:00 AM to 02:00 PM.`;
                hint.className = "dc-time-hint active sunday";
            } else {
                minTime = "09:00";
                maxTime = "19:00";
                hintHtml = `<span class="dc-time-hint__badge dc-time-hint__badge--weekday">Standard Hours</span> Clinic open from 09:00 AM to 07:00 PM.`;
                hint.className = "dc-time-hint active weekday";
            }

            if (isToday) {
                const currentHours = String(today.getHours()).padStart(2, '0');
                const currentMinutes = String(today.getMinutes()).padStart(2, '0');
                const currentTimeStr = `${currentHours}:${currentMinutes}`;
                
                if (currentTimeStr > maxTime) {
                    minTime = maxTime; 
                    hintHtml = `<span class="dc-time-hint__badge dc-time-hint__badge--sunday bg-danger text-white border-danger">Closed</span> The clinic has already closed for today.`;
                } else if (currentTimeStr > minTime) {
                    minTime = currentTimeStr; 
                    hintHtml += `<br><small class="text-danger mt-1 d-block fw-bold">Note: You cannot book past times for today.</small>`;
                }
            }
            
            timeInput.min = minTime;
            timeInput.max = maxTime;
            hint.innerHTML = hintHtml;
            
            timeInput.value = ""; 
        });
    }

    // =======================================================
    // 2. ANTI-DOUBLE-SUBMISSION DEFENSE (The Fix!)
    // =======================================================
    const bookingForm = document.getElementById('bookingForm');
    if (bookingForm) {
        bookingForm.addEventListener('submit', function(event) {
            
            const submitBtn = document.getElementById('submitBtn');
            const btnText = submitBtn.querySelector('span');
            
            // Disable the button to prevent a second click
            submitBtn.disabled = true;
            
            // Change the text to show the user it is processing
            if(btnText) {
                btnText.innerText = "Processing...";
            }
            
            // Add a visual indicator that it's working
            submitBtn.classList.add('opacity-75');
            
            // The browser will now continue with the native form submission, 
            // but the button is locked down!
        });
    }
});