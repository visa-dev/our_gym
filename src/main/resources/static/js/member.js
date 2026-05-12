let member = {};

let firstNameEl = document.querySelector("#memberFirstName");
let lastNameEl = document.querySelector("#memberLastName");
let nicEl = document.querySelector("#memberNic");
let mobileEl = document.querySelector("#memberMobile");
let emailEl = document.querySelector("#memberEmail");
let addressEl = document.querySelector("#memberAddress");
let statusEl = document.querySelector("#memberStatus");

window.addEventListener("load", () => {
    refreshMemberTable();
    member = {};
});

// ================= TABLE =================
const refreshMemberTable = () => {
    $.ajax({
        url: "/member/alldata",
        type: "GET",
        success: function(data) {

            let display = [
                { dataType: "string", propertyName: "memberCode" },
                { dataType: "function", propertyName: (ob)=> ob.firstname+" "+ob.lastname },
                { dataType: "string", propertyName: "nic" },
                { dataType: "string", propertyName: "mobile" },
                { dataType: "string", propertyName: "email" },
                {dataType: "function",
                    propertyName: (ob) => {
                        if (ob.status === "ACTIVE") {
                            return "<span class='badge bg-success'>ACTIVE</span>";
                        } else if (ob.status === "INACTIVE") {
                            return "<span class='badge bg-danger'>INACTIVE</span>";
                        } else {
                            return "<span class='badge bg-warning text-dark'>NEW</span>";
                        }
                    }
                }
            ];

            fillDataIntoTable(
                document.querySelector("#tableBodyMember"),
                data,
                display,
                refillMemberForm,
                deleteMember

            );
        }
    });
};

// ================= REFILL =================
const refillMemberForm = (data) => {

    member = data;
    oldMember = JSON.parse(JSON.stringify(data));

    $("#modalMemberForm").modal("show");

    firstNameEl.value = member.firstname;
    lastNameEl.value = member.lastname;
    nicEl.value = member.nic;
    mobileEl.value = member.mobile;
    emailEl.value = member.email;
    addressEl.value = member.address;
    statusEl.value = member.status;

    setElementColor([
        firstNameEl, lastNameEl, nicEl, mobileEl,
        emailEl, addressEl, statusEl
    ], "2px solid green");

    divButtonMemberUpdate.style.display = "none";
    divButtonMemberSubmit.style.display = "block";
};

// ================= VALIDATIONS =================
firstNameEl.addEventListener("keyup", () => {
    textElementValidator(firstNameEl, "^[A-Za-z]{2,50}$", member, "firstname");
});
lastNameEl.addEventListener("keyup", () => {
    textElementValidator(lastNameEl, "^[A-Za-z]{2,50}$", member, "lastname");
});
nicEl.addEventListener("keyup", () => {
    textElementValidator(nicEl, "^([0-9]{9}[vVxX]|[0-9]{12})$", member, "nic");
});
mobileEl.addEventListener("keyup", () => {
    textElementValidator(mobileEl, "^0[0-9]{9}$", member, "mobile");
});
emailEl.addEventListener("keyup", () => {
    textElementValidator(emailEl, "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$", member, "email");
});
addressEl.addEventListener("keyup", () => {
    member.address = addressEl.value;
});
statusEl.addEventListener("change", () => {
    selectElementValidator(statusEl, member, "status");
});

// ================= VALIDATION CHECK =================
const checkMemberErrors = () => {
    let errors = "";

    if (!member.firstname) errors += "First name required\n";
    if (!member.lastname) errors += "Last name required\n";
    if (!member.nic) errors += "Valid NIC required\n";
    if (!member.mobile) errors += "Valid mobile required\n";
    if (!member.status) errors += "Select status\n";

    return errors;
};

// ================= SUBMIT =================
const buttonMemberSubmit = async () => {

    let errors = checkMemberErrors();
    if (errors !== "") {
        showError("Validation Error", errors);
        return;
    }

    const confirmed = await confirmAction({
        title: "Add Member?",
        html: `${member.firstname} ${member.lastname}`
    });

    if (!confirmed) return;

    $.ajax({
        url: "/member/save",
        type: "POST",
        contentType: "application/json",
        data: JSON.stringify(member),
        success: function(res) {
            if (res === "OK") {
                $("#modalMemberForm").modal("hide");
                refreshMemberTable();
                showSuccess("ADDED", "Member added");
            }
        }
    });
};

// ================= UPDATE =================
const buttonMemberUpdate = async () => {

    let errors = checkMemberErrors();
    if (errors !== "") {
        showError("Validation Error", errors);
        return;
    }

    const confirmed = await confirmAction({
        title: "Update Member?"
    });

    if (!confirmed) return;

    $.ajax({
        url: "/member/update",
        type: "PUT",
        contentType: "application/json",
        data: JSON.stringify(member),
        success: function(res) {
            if (res === "OK") {
                $("#modalMemberForm").modal("hide");
                refreshMemberTable();
                showSuccess("UPDATED", "Member updated successfully");
            }
        }
    });
};

// ================= DELETE =================
const deleteMember = async (data) => {

    member = data;

    const confirmed = await confirmAction({
        title: "Delete Member?"
    });

    if (!confirmed) return;

    $.ajax({
        url: "/member/delete",
        type: "DELETE",
        contentType: "application/json",
        data: JSON.stringify(member),
        success: function(res) {
            if (res === "OK") {
                refreshMemberTable();
                showSuccess("Deleted", "Member deleted");
            }
        }
    });
};

// ================= FORM =================
const refreshMemberForm = () => {
    member = {};
    document.querySelector("#formMember").reset();
    // ✅ DEFAULT STATUS
    statusEl.value = "NEW";
    member.status = "NEW";
};

const buttonMemberClear = async () => {
    const confirmed = await confirmAction({ title: "Clear Form?" });
    if (confirmed) refreshMemberForm();
};