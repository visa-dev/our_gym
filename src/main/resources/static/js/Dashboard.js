window.addEventListener("load", () => {
    loadDashboard();
});

const loadDashboard = () => {

    $.ajax({
        url: "/dashboard/data",
        type: "GET",
        success: function(data) {
            console.log("DASHBOARD DATA:", data);
            // ✅ update counts
            document.querySelector("#activeCount").innerText = data.active;
            document.querySelector("#inactiveCount").innerText = data.inactive;
            document.querySelector("#newCount").innerText = data.newMembers;
            document.querySelector("#monthCount").innerText = data.thisMonth;

            loadCharts(data);
        }
    });
};

const loadCharts = (data) => {

    const barCtx = document.getElementById("barChart");
    const pieCtx = document.getElementById("pieChart");

    if (!barCtx || !pieCtx) {
        console.error("Canvas not found");
        return;
    }

    new Chart(barCtx, {
        type: 'bar',
        data: {
            labels: ['Active', 'Inactive', 'New'],
            datasets: [{
                label: 'Members',
                data: [data.active, data.inactive, data.newMembers]
            }]
        }
    });

    new Chart(pieCtx, {
        type: 'pie',
        data: {
            labels: ['Active', 'Inactive', 'New'],
            datasets: [{
                data: [data.active, data.inactive, data.newMembers]
            }]
        }
    });
};