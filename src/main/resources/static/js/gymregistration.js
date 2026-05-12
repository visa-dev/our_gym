// ================= GLOBAL =================
let gymReg = {};
let oldGymReg = null;

// ================= LOAD =================
window.addEventListener("load", () => {
    refreshGymRegTable();
    loadMembers();
    loadMemberships();
    loadTrainers();

    document.querySelector("#startDate").value = new Date().toISOString().split("T")[0];
    document.querySelector("#btnRegUpdate").style.display = "none";
});

// ================= FORM RESET =================
const refreshGymRegForm = () => {
    gymReg = {};
    document.querySelector("#formGymReg").reset();

    document.querySelector("#startDate").value = new Date().toISOString().split("T")[0];

    document.querySelector("#btnRegSubmit").style.display = "inline-block";
    document.querySelector("#btnRegUpdate").style.display = "none";
};

// ================= MEMBER LOAD =================
const loadMembers = () => {
    $.get("/member/alldata", (data) => {

        let list = Array.isArray(data) ? data : data.content || data.data || [];

        let select = document.querySelector("#regMember");
        select.innerHTML = "<option value=''>Select Member</option>";
        list.forEach(m => {
            let option = document.createElement("option");
            option.value = JSON.stringify(m);
            option.textContent = m.firstname + " " + m.lastname;
            select.appendChild(option);
        });
        // $('#regMember').trigger('change');
        // fillDataIntoSelect(document.querySelector("#regMember"), "Select Member", list, "firstname");
    });
};

// ================= MEMBERSHIP LOAD =================
const loadMemberships = () => {
    $.get("/gymmembership/alldata", (data) => {

        let list = Array.isArray(data) ? data : data.content || data.data || [];

        let active = list.filter(m => m.status === true);

        fillDataIntoSelect(document.querySelector("#regMembership"), "Select Membership", active, "name");
    });
};

// ================= TRAINER LOAD =================
const loadTrainers = () => {
    $.get("/employee/alldata", (data) => {

        let list = Array.isArray(data) ? data : data.content || data.data || [];

        fillDataIntoSelect(document.querySelector("#trainerSelect"), "Select Trainer", list, "firstname");
    });
};

// ================= MEMBER SELECT =================
document.querySelector("#regMember").addEventListener("change", function () {

    let member = JSON.parse(this.value);

    document.querySelector("#memberCard").classList.remove("d-none");

    document.querySelector("#memberName").innerText =
        member.firstname + " " + member.lastname;
    document.querySelector("#memberId").innerText = member.id;
    document.querySelector("#memberPhone").innerText = member.mobile;
    document.querySelector("#memberEmail").innerText = member.email;
    document.querySelector("#memberImage").src = member.imagePath || "/Images/imagesQ.png";
});

// ================= TRAINER TOGGLE =================
document.querySelector("#withTrainer").addEventListener("change", function () {

    let trainerDropdown = document.querySelector("#trainerSelect");

    if (this.checked) {
        trainerDropdown.classList.remove("d-none");
        calculateFee(true);
    } else {
        trainerDropdown.classList.add("d-none");
        calculateFee(false);
    }
});

// ================= MEMBERSHIP CHANGE =================
document.querySelector("#regMembership").addEventListener("change", () => {

    let membership = JSON.parse(document.querySelector("#regMembership").value);

    let start = new Date(document.querySelector("#startDate").value);
    start.setMonth(start.getMonth() + membership.duration);

    document.querySelector("#endDate").value = start.toISOString().split("T")[0];

    calculateFee(document.querySelector("#withTrainer").checked);
});

// ================= FEE CALC =================
const calculateFee = (withTrainer) => {

    let membership = JSON.parse(document.querySelector("#regMembership").value);
    let fee = membership.price;

    if (withTrainer) fee *= 2;

    document.querySelector("#regFee").value = fee;
};

// ================= TABLE =================
const refreshGymRegTable = () => {

    $.get("/gymregistration/alldata", (data) => {

        let display = [
            { dataType: "function", propertyName: (d) => d.member ? d.member.firstname + " " + d.member.lastname : "" },
            {dataType: "function", propertyName: (d) => d.membership ? d.membership.name : ""},
            { dataType: "string", propertyName: "fee" },
            {
                dataType: "function",
                propertyName: (d) => {

                    let status = d.status;

                    if (status === "ACTIVE") {
                        return `<span class="badge bg-success">ACTIVE</span>`;
                    }

                    if (status === "PENDING") {
                        return `<span class="badge bg-warning text-dark">PENDING</span>`;
                    }

                    if (status === "INACTIVE") {
                        return `<span class="badge bg-danger">INACTIVE</span>`;
                    }

                    return status;
                }
            }
        ];

        fillDataIntoTable(
            document.querySelector("#tableBodyGymReg"),
            data,
            display,
            refillGymRegForm,
            deleteGymReg,
            printGymReg
        );
    });
};

// ================= REFILL FORM =================
const refillGymRegForm = (data) => {

    gymReg = data;
    oldGymReg = JSON.parse(JSON.stringify(data));

    $("#modalGymReg").modal("show");

    // ================= MEMBER SELECT =================
    let memberSelect = document.querySelector("#regMember");

    Array.from(memberSelect.options).forEach(opt => {

        // skip placeholder
        if (!opt.value || opt.value === "Select Member") return;

        let m = JSON.parse(opt.value);

        if (m.id === data.member.id) {
            memberSelect.value = opt.value;
        }
    });

    // ================= SHOW MEMBER CARD =================
    document.querySelector("#memberCard").classList.remove("d-none");

    document.querySelector("#memberName").innerText =
        data.member.firstname + " " + data.member.lastname;

    document.querySelector("#memberId").innerText = data.member.id;
    document.querySelector("#memberPhone").innerText = data.member.mobile;
    document.querySelector("#memberEmail").innerText = data.member.email;
    document.querySelector("#memberImage").src =
        data.member.imagePath || "/img/default.png";


    // ================= MEMBERSHIP SELECT =================
    let membershipSelect = document.querySelector("#regMembership");

    Array.from(membershipSelect.options).forEach(opt => {
        if (!opt.value || opt.value === "Select Membership") return;
        let m = JSON.parse(opt.value);
        if (m.id === data.membership.id) {
            membershipSelect.value = opt.value;
        }
    });


    // ================= TRAINER =================
    if (data.employee) {
        document.querySelector("#withTrainer").checked = true;
        document.querySelector("#trainerSelect").classList.remove("d-none");

        let trainerSelect = document.querySelector("#trainerSelect");

        Array.from(trainerSelect.options).forEach(opt => {
            if (!opt.value || opt.value === "Select Trainer") return;
            let t = JSON.parse(opt.value);
            if (t.id === data.employee.id) {
                trainerSelect.value = opt.value;
            }
        });

    } else {
        document.querySelector("#withTrainer").checked = false;
        document.querySelector("#trainerSelect").classList.add("d-none");
    }


    // ================= OTHER FIELDS =================
    document.querySelector("#regFee").value = data.fee;
    document.querySelector("#startDate").value = data.startDate;
    document.querySelector("#endDate").value = data.endDate;
    document.querySelector("#regStatus").value = data.status;

    // ================= BUTTONS =================
    document.querySelector("#btnRegSubmit").style.display = "none";
    document.querySelector("#btnRegUpdate").style.display = "inline-block";
};

// ================= SUBMIT =================
const buttonGymRegSubmit = () => {

    gymReg = {
        member: JSON.parse(document.querySelector("#regMember").value),
        membership: JSON.parse(document.querySelector("#regMembership").value),
        employee: document.querySelector("#withTrainer").checked
            ? JSON.parse(document.querySelector("#trainerSelect").value) : null,
        fee: document.querySelector("#regFee").value,
        startDate: document.querySelector("#startDate").value,
        endDate: document.querySelector("#endDate").value,
        status: document.querySelector("#regStatus").value
    };

    $.ajax({
        url: "/gymregistration/save",
        type: "POST",
        contentType: "application/json",
        data: JSON.stringify(gymReg),
        success: (res) => {

            if (res !== "OK") {
                // 🔴 SHOW ERROR TO USER
                showError("Cannot Save", res);
                return;
            }

            // ✅ SUCCESS
            $("#modalGymReg").modal("hide");
            refreshGymRegTable();
            showSuccess("Saved", "Registration completed");
        }
    });
};

// ================= UPDATE =================
const buttonGymRegUpdate = () => {

    gymReg = {
        id: oldGymReg.id,

        member: JSON.parse(document.querySelector("#regMember").value),
        membership: JSON.parse(document.querySelector("#regMembership").value),
        employee: document.querySelector("#withTrainer").checked
            ? JSON.parse(document.querySelector("#trainerSelect").value)
            : null,

        fee: document.querySelector("#regFee").value,
        startDate: document.querySelector("#startDate").value,
        endDate: document.querySelector("#endDate").value,
        status: document.querySelector("#regStatus").value
    };

    $.ajax({
        url: "/gymregistration/update",
        type: "PUT",
        contentType: "application/json",
        data: JSON.stringify(gymReg),

        success: () => {
            $("#modalGymReg").modal("hide");
            refreshGymRegTable();
            showSuccess("Updated", "Registration updated successfully");
        }
    });
};
// ================= DELETE =================
const deleteGymReg = (data) => {
    $.ajax({
        url: "/gymregistration/delete",
        type: "DELETE",
        contentType: "application/json",
        data: JSON.stringify(data),
        success: refreshGymRegTable
    });
};

// ================= PRINT =================
const printGymReg = (data) => {

    let win = window.open("", "", "width=800,height=600");

    win.document.write(`
        <h3>Gym Registration</h3>
        <p>Member: ${data.member.name}</p>
        <p>Membership: ${data.membership.name}</p>
        <p>Fee: ${data.fee}</p>
        <p>Status: ${data.status}</p>
    `);

    win.print();
};
// ===== INIT SELECT2 =====
// $(document).ready(function () {
//     $('.select2').select2({
//         dropdownParent: $('#formGymReg'), // modal container
//         placeholder: "Select option",
//         allowClear: true,
//         width: '100%'
//     });
// });