let gymMembership = {};
let oldGymMembership = null;

let nameEl = document.querySelector("#gymName");
let durationEl = document.querySelector("#gymDuration");
let priceEl = document.querySelector("#gymPrice");
let descEl = document.querySelector("#gymDescription");
let statusEl = document.querySelector("#gymStatus");

let btnSubmit = document.querySelector("#btnGymSubmit");
let btnUpdate = document.querySelector("#btnGymUpdate");

window.addEventListener("load", () => {
    refreshGymMembershipTable();
    loadYears();
    btnUpdate.style.display = "none";
});

//auto generate year
const loadYears = () => {

    let yearEl = document.querySelector("#gymYear");

    let currentYear = new Date().getFullYear();

    yearEl.innerHTML = "";

    for (let i = currentYear - 2; i <= currentYear + 5; i++) {
        let option = document.createElement("option");
        option.value = i;
        option.text = i;

        if (i === currentYear) {
            option.selected = true;
        }

        yearEl.appendChild(option);
    }
    yearEl.value = currentYear;
};
const refreshGymMembershipTable = () => {
    $.ajax({
        url: "/gymmembership/alldata",
        type: "GET",
        success: function(data) {

            let display = [
                { dataType: "string", propertyName: "name" },
                { dataType: "string", propertyName: "duration" },
                { dataType: "string", propertyName: "price" },
                { dataType: "function", propertyName: (ob)=> getStatusBadge(ob.status) }
            ];

            fillDataIntoTable(
                document.querySelector("#tableBodyGymMembership"),
                data,
                display,
                refillGymForm,
                deleteGymMembership
            );
        }
    });
};
const refreshGymForm = () => {
    gymMembership = {};
    document.querySelector("#formGymMembership").reset();

    // FORCE current year AFTER reset
    document.querySelector("#gymYear").value = new Date().getFullYear();

};
const refillGymForm = (data) => {

    gymMembership = data;
    oldGymMembership = JSON.parse(JSON.stringify(data));

    $("#modalGymMembership").modal("show");

    nameEl.value = data.name;
    durationEl.value = data.duration;
    priceEl.value = data.price;
    descEl.value = data.description;
    statusEl.value = data.status;

    document.querySelector("#gymYear").value = data.year;

    btnSubmit.style.display = "none";
    btnUpdate.style.display = "inline-block";
};

const buttonGymSubmit = async () => {

    if (!validateGym()) return;

    const confirmed = await confirmAction({
        title:"Add Gym Membership?",
        html: `${gymMembership.name}`
    });

    if (!confirmed) return;

    gymMembership = {
        name: nameEl.value,
        duration: durationEl.value,
        price: priceEl.value,
        description: descEl.value,
        status: statusEl.value === "true",
        year: document.querySelector("#gymYear").value
    };

    $.ajax({
        url: "/gymmembership/save",
        type: "POST",
        contentType: "application/json",
        data: JSON.stringify(gymMembership),
        success: function (res) {
            if (res === "OK") {
                $("#modalGymMembership").modal("hide");
                refreshGymMembershipTable();
                showSuccess("Added", "Gym Membership added successfully");
            }
        },
        error: () => showError("Error", "Failed to save")
    });
};

const buttonGymUpdate = async () => {

    if (!validateGym()) return;

    const confirmed = await confirmAction( {
        title:"Update Gym Membership?",
        html: `${gymMembership.name}`
    });
    if (!confirmed) return;

    gymMembership.name = nameEl.value;
    gymMembership.duration = durationEl.value;
    gymMembership.price = priceEl.value;
    gymMembership.description = descEl.value;
    gymMembership.status = statusEl.value === "true";

    $.ajax({
        url: "/gymmembership/update",
        type: "PUT",
        contentType: "application/json",
        data: JSON.stringify(gymMembership),
        success: function (res)  {
            if (res === "OK") {
                $("#modalGymMembership").modal("hide");
                refreshGymMembershipTable();
                showSuccess("Updated", "Gym Membership updated");
            }
        },
        error: () => showError("Error", "Update failed")
    });
};
const deleteGymMembership = async (data) => {

    const confirmed = await confirmAction({
        title:"Delete this membership?",
        html: `${gymMembership.name}`
    });
    if (!confirmed) return;

    $.ajax({
        url: "/gymmembership/delete",
        type: "DELETE",
        contentType: "application/json",
        data: JSON.stringify(data),
        success: function (res) {
            if (res === "OK") {
                refreshGymMembershipTable();
                showSuccess("Deleted", "Membership deleted");
            }
        },
        error: () => showError("Error", "Delete failed")
    });
};

const buttonGymClear = () => {
    gymMembership = {};
    document.querySelector("#formGymMembership").reset();

    btnSubmit.style.display = "inline-block";
    btnUpdate.style.display = "none";
};

//VALIDATIONS
const validateGym = () => {

    if (!nameEl.value.trim()) {
        showError("Validation Error", "Name is required");
        return false;
    }

    if (!durationEl.value || durationEl.value <= 0) {
        showError("Validation Error", "Duration must be > 0");
        return false;
    }

    if (!priceEl.value || priceEl.value <= 0) {
        showError("Validation Error", "Price must be > 0");
        return false;
    }
    if (!document.querySelector("#gymYear").value) {
        showError("Validation Error", "Year required");
        return false;
    }

    return true;
};