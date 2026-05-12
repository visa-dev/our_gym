// ================= GLOBAL =================
let gymPayment = {};
let oldGymPayment = null;

// ================= LOAD =================
window.addEventListener("load", () => {
    refreshGymPaymentTable();
    loadMembers();
});

// ================= FORM RESET =================
const refreshGymPaymentForm = () => {
    gymPayment = {};
    document.querySelector("#formPayment").reset();

    document.querySelector("#payMemberCard").classList.add("d-none");
};



// ================= LOAD MEMBERS =================
const loadMembers = () => {
    $.get("/gymregistration/registered-members", (data) => {

        // let list = Array.isArray(data) ? data : data.content || data.data || [];

        let select = document.querySelector("#payMember");
        select.innerHTML = "<option value=''>Select Member</option>";

        data.forEach(m => {
            let option = document.createElement("option");
            option.value = JSON.stringify(m);
            option.textContent = m.memberCode + " - " + m.firstname + " " + m.lastname;
            select.appendChild(option);
        });
    });
};

// ================= MEMBER SELECT =================
document.querySelector("#payMember").addEventListener("change", function () {

    let member = JSON.parse(this.value);

    document.querySelector("#payMemberCard").classList.remove("d-none");

    document.querySelector("#payMemberName").innerText =
        member.firstname + " " + member.lastname;

    document.querySelector("#payMemberId").innerText =
        member.memberCode || member.id;

    document.querySelector("#payMemberPhone").innerText = member.mobile;

    loadRegistrations(member.id);
});

// ================= LOAD REGISTRATIONS =================
const loadRegistrations = (memberId) => {

    $.get("/gymregistration/byMember/" + memberId, (data) => {

        let list = Array.isArray(data) ? data : data.content || data.data || [];

        let select = document.querySelector("#payRegistration");
        select.innerHTML = "";

        list.forEach(r => {
            let option = document.createElement("option");
            option.value = JSON.stringify(r);
            option.textContent = r.membership.name + " - " + r.fee;
            select.appendChild(option);
        });

        select.dispatchEvent(new Event("change"));
    });
};

// ================= REGISTRATION SELECT =================
document.querySelector("#payRegistration").addEventListener("change", function () {

    let reg = JSON.parse(this.value);

        document.querySelector("#totalAmount").value = reg.fee;

});

// ================= PAYMENT TYPE =================
const getPaymentType = () => {

    let types = [];

    if (document.querySelector("#cash").checked) types.push("CASH");
    if (document.querySelector("#card").checked) types.push("CARD");
    if (document.querySelector("#bank").checked) types.push("BANK");

    return types.join(",");
};

// sAVE TO FUNCTION FOR ALREADY PAID
function saveToServer() {
    $.ajax({
        url: "/gympayment/save",
        type: "POST",
        contentType: "application/json",
        data: JSON.stringify(gymPayment),

        success: (res) => {

            if (res !== "OK") {
                showError("Cannot Save", res);
                return;
            }

            $("#modalPayment").modal("hide");
            refreshGymPaymentTable();
            showSuccess("Saved", "Payment added successfully");
        }
    });
}

// ================= SAVE =================
const buttonPaymentSubmit = () => {

    gymPayment = {
        member: JSON.parse(document.querySelector("#payMember").value),
        registration: JSON.parse(document.querySelector("#payRegistration").value),
        totalAmount: document.querySelector("#totalAmount").value,
        paymentType: getPaymentType()
    };

    let reg = gymPayment.registration;

    // CHECK DUPLICATE FIRST
    $.get("/gympayment/check/" + reg.id, (exists) => {

        if (exists) {
            showError("Already Paid", "This registration already has a payment");
            return;
        }

        // aFTER THAT SAVE (call to above function)
        saveToServer();
    });
};
// ================= TABLE =================
const refreshGymPaymentTable = () => {

    $.get("/gympayment/alldata", (data) => {

        let display = [

            { dataType: "function", propertyName: (d) =>
                    d.member ? d.member.memberCode : "" },

            { dataType: "function", propertyName: (d) =>
                    d.member ? d.member.firstname + " " + d.member.lastname : "" },

            { dataType: "function", propertyName: (d) =>
                    d.registration ? d.registration.membership.name : "" },

            { dataType: "string", propertyName: "totalAmount" },

            { dataType: "string", propertyName: "paymentType" }

        ];

        fillDataIntoTable(
            document.querySelector("#paymentTable"),
            data,
            display,
            null,
            deleteGymPayment,
            printGymPayment
        );
    });
};

// ================= DELETE =================
const deleteGymPayment = (data) => {

    confirmAction({
        title: "Delete Payment?",
        html: "Are you sure you want to delete this payment?",
        icon: "warning"
    }).then(result => {

        if (result) {

            $.ajax({
                url: "/gympayment/delete",
                type: "DELETE",
                contentType: "application/json",
                data: JSON.stringify(data),
                success: () => {
                    refreshGymPaymentTable();
                    showSuccess("Deleted", "Payment removed");
                }
            });
        }
    });
};

// ================= PRINT =================
const printGymPayment = (data) => {

    let win = window.open("", "", "width=800,height=600");

    win.document.write(`
        <h3>Gym Payment</h3>
        <p>Member: ${data.member.memberCode}</p>
        <p>Name: ${data.member.firstname}</p>
        <p>Membership: ${data.registration.membership.name}</p>
        <p>Total: ${data.totalAmount}</p>
        <p>Paid: ${data.paidAmount}</p>
        <p>Balance: ${data.balance}</p>
    `);

    win.print();
};