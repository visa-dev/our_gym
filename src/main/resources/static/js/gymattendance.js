// ================= GLOBAL =================
let gymAttendance = {};
let memberList = [];
let selectedMember = null;

// ================= LOAD =================
window.addEventListener("load", () => {
    loadMembers();
    refreshGymAttendanceTable();
});

// ================= FORM RESET =================
function refreshGymAttendanceForm() {

    gymAttendance = {};
    selectedMember = null;

    document.querySelector("#formGymAttendance").reset();
    document.querySelector("#attMemberCard").classList.add("d-none");

    document.querySelector("#attMemberSearch").value = "";
}

// ================= LOAD MEMBERS =================
const loadMembers = () => {

    $.get("/member/alldata", (data) => {

        memberList = Array.isArray(data) ? data : data.content || data.data || [];

    });
};

// ================= SEARCH MEMBER =================
document.querySelector("#attMemberSearch")
    .addEventListener("input", function () {

        let value = this.value.toLowerCase();
        let dropdown = document.querySelector("#attMemberDropdown");

        dropdown.innerHTML = "";

        if (value === "") {
            dropdown.classList.add("d-none");
            return;
        }

        let filtered = memberList.filter(m =>
            (m.firstname + " " + m.lastname).toLowerCase().includes(value) ||
            (m.memberCode || "").toLowerCase().includes(value)
        );

        filtered.forEach(m => {

            let div = document.createElement("div");
            div.className = "p-2";
            div.style.cursor = "pointer";

            div.innerHTML =
                `<b>${m.memberCode || ""}</b> - ${m.firstname} ${m.lastname}`;

            div.onclick = () => {

                selectedMember = m;

                document.querySelector("#attMemberSearch").value =
                    `${m.memberCode} - ${m.firstname} ${m.lastname}`;

                document.querySelector("#attMemberCard").classList.remove("d-none");

                document.querySelector("#attMemberName").innerText =
                    m.firstname + " " + m.lastname;

                document.querySelector("#attMemberId").innerText =
                    m.memberCode || m.id;

                document.querySelector("#attMemberPhone").innerText =
                    m.mobile;

                dropdown.classList.add("d-none");
            };

            dropdown.appendChild(div);
        });

        dropdown.classList.remove("d-none");
    });

// ================= CLOSE DROPDOWN =================
document.addEventListener("click", function (e) {

    if (!e.target.closest("#attMemberSearch")) {
        document.querySelector("#attMemberDropdown").classList.add("d-none");
    }
});

// ================= CHECK IN =================
function gymCheckIn() {

    if (!selectedMember) {
        showError("Required", "Please select a member");
        return;
    }

    gymAttendance = {
        member: selectedMember
    };

    $.ajax({
        url: "/gymattendance/checkin",
        type: "POST",
        contentType: "application/json",
        data: JSON.stringify(gymAttendance),

        success: (res) => {

            if (res !== "OK") {
                showError("Error", res);
                return;
            }

            showSuccess("Success", "Member Checked In");
            refreshGymAttendanceTable();
        }
    });
}

// ================= CHECK OUT =================
function gymCheckOut() {

    if (!selectedMember) {
        showError("Required", "Please select a member");
        return;
    }

    $.get("/gymattendance/latest/" + selectedMember.id, (att) => {

        if (!att || !att.id) {
            showError("Error", "No active check-in found");
            return;
        }

        $.ajax({
            url: "/gymattendance/checkout/" + att.id,
            type: "PUT",

            success: (res) => {

                if (res !== "OK") {
                    showError("Error", res);
                    return;
                }

                showSuccess("Success", "Member Checked Out");
                refreshGymAttendanceTable();
            }
        });
    });
}

// ================= TABLE =================
const refreshGymAttendanceTable = () => {

    $.get("/gymattendance/alldata", (data) => {

        let display = [
            {dataType: "function",
                propertyName: (d) => d.member ? d.member.memberCode : ""},
            {dataType: "function",
                propertyName: (d) => d.member ? d.member.firstname + " " + d.member.lastname : ""},
            { dataType: "string", propertyName: "date" },
            {dataType: "function",
                propertyName: (d) => d.checkIn ? d.checkIn.split("T")[1].split(".")[0] : ""},
            {dataType: "function",
                propertyName: (d) => d.checkOut ? d.checkOut.split("T")[1].split(".")[0] : "-"},
            {dataType: "function",
                propertyName: (d) => {
                    if (d.status === "COMPLETED") {
                        return "<span class='badge bg-success'>COMPLETED</span>";
                    }
                    return "<span class='badge bg-warning text-dark'>IN</span>";
                }
            },
            {dataType: "function",
                propertyName: (d) => d.checkedBy ? d.checkedBy.username : "-"}

        ];

        fillDataIntoTable(
            document.querySelector("#gymAttendanceTable"),
            data,
            display,
            () => {}, // no edit
            null,
            null
        );
    });
};