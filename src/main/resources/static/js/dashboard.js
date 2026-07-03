// 1. Function for the Doughnut Chart (Service Popularity - TOP 5 + OTHER)
function initServiceChart(serviceData) {
    const ctx = document.getElementById('serviceChart').getContext('2d');
    
    // Convert backend data to an array and sort it from Highest to Lowest
    let sortedData = Object.entries(serviceData)
                           .sort((a, b) => b[1] - a[1]);

    let finalLabels = [];
    let finalData = [];

    // Fallback if no data exists
    if (sortedData.length === 0) {
        ctx.font = "16px Outfit";
        ctx.fillStyle = "#5a7573";
        ctx.textAlign = "center";
        ctx.fillText("No bookings data available yet.", 
                     document.getElementById('serviceChart').width / 2, 
                     document.getElementById('serviceChart').height / 2);
        return; 
    }

    // If 5 or fewer services, show them all normally
    if (sortedData.length <= 5) {
        finalLabels = sortedData.map(item => item[0]);
        finalData = sortedData.map(item => item[1]);
    } 
    // If more than 5, take the Top 4 and group the rest into "Other"
    else {
        const top4 = sortedData.slice(0, 4);
        const others = sortedData.slice(4);
        
        // Sum up all the remaining services
        const othersSum = others.reduce((sum, current) => sum + current[1], 0);

        finalLabels = top4.map(item => item[0]);
        finalLabels.push("Other Treatments"); 

        finalData = top4.map(item => item[1]);
        finalData.push(othersSum);
    }

    new Chart(ctx, {
        type: 'doughnut',
        data: {
            labels: finalLabels,
            datasets: [{
                label: 'Number of Bookings',
                data: finalData,
                backgroundColor: [
                    '#0b7b6d', '#c8863a', '#1a73e8', 
                    '#e11d48', '#8b5cf6', '#9ca3af' // Added a grey color at the end for "Other"
                ],
                borderWidth: 0,
                hoverOffset: 10
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: {
                    position: 'right',
                    labels: { font: { family: 'Outfit', size: 14 } }
                }
            },
            cutout: '65%'
        }
    });
}


function initRevenueChart(revenueData) {
    const canvas = document.getElementById('revenueChart');
    if (!canvas) return; // Safety check
    
    const ctx = canvas.getContext('2d');

    // 1. Extract the raw data from the Thymeleaf object
    const rawDates = Object.keys(revenueData);
    const amounts = Object.values(revenueData);

    // 2. Format dates beautifully (e.g., "2026-05-24" becomes "24 May")
    const formattedDates = rawDates.map(dateStr => {
        const date = new Date(dateStr);
        return date.toLocaleDateString('en-IN', { day: 'numeric', month: 'short' });
    });

    // 3. Draw the Chart
    new Chart(ctx, {
        type: 'bar', // Tip: Change this to 'line' if you want a trend graph!
        data: {
            labels: formattedDates,
            datasets: [{
                label: 'Actual Revenue',
                data: amounts,
                backgroundColor: '#118274', // The elegant teal color from your UI
                borderRadius: 6,            // Smooth rounded corners on the bars
                borderSkipped: false,
                maxBarThickness: 60         // Prevents the bar from getting ridiculously wide
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: {
                    display: false // Hides the redundant legend block at the top
                },
                tooltip: {
                    backgroundColor: '#1e293b',
                    padding: 12,
                    callbacks: {
                        label: function(context) {
                            // Adds the Rupee symbol and commas to the hover tooltip
                            return ' ₹ ' + context.parsed.y.toLocaleString('en-IN');
                        }
                    }
                }
            },
            scales: {
                y: {
                    beginAtZero: true,
                    border: { display: false },
                    grid: {
                        color: '#f1f5f9',
                        drawTicks: false,
                    },
                    ticks: {
                        padding: 10,
                        color: '#64748b',
                        callback: function(value) {
                            // Adds the Rupee symbol to the left axis
                            return '₹' + value.toLocaleString('en-IN');
                        }
                    }
                },
                x: {
                    grid: {
                        display: false, // Hides vertical grid lines for a cleaner look
                        drawBorder: false
                    },
                    ticks: {
                        color: '#64748b',
                        font: {
                            weight: 'bold'
                        }
                    }
                }
            }
        }
    });
}
