let membership = {};
let currentType = "gym"; // IMPORTANT FIX

let nameEl = document.querySelector("#membershipName");
let durationEl = document.querySelector("#membershipDuration");
let priceEl = document.querySelector("#membershipPrice");
let descEl = document.querySelector("#membershipDescription");
let statusEl = document.querySelector("#membershipStatus");
let divButtonMembershipSubmit = document.querySelector("#divButtonMembershipSubmit");
let divButtonMembershipUpdate = document.querySelector("#divButtonMembershipUpdate");

window.addEventListener("load", () => {
    refreshGymMembershipTable();
    refreshClassMembershipTable();

    divButtonMembershipUpdate.style.display = "none";
    membership = {};
});

const setMembershipType = (type) => {
    currentType = type;
    refreshMembershipForm();
};

const refreshGymMembershipTable = () => {
    $.ajax({
        url:"gymmembership/alldata",
        type:"GET",
        success: function (data) {
            let display =[
                { dataType: "string", propertyName: "name" },
                { dataType: "string", propertyName: "duration" },
                { dataType: "string", propertyName: "price" },
                { dataType: "function",  propertyName: (ob)=> getStatusBadge(ob.status) }
            ];
            fillDataIntoTable(
                document.querySelector("#tableBodyGymMembership"),
                data,
                display,
                (ob) => refillMembershipForm(ob, "gym"),
                deleteGymMembership
            );

        }
    });
};


const refreshClassMembershipTable = () => {
    $.ajax({
        url:"classmembership/alldata",
        type:"GET",
        success: function (data) {
            let display =[
                { dataType: "string", propertyName: "name" },
                { dataType: "string", propertyName: "duration" },
                { dataType: "string", propertyName: "price" },
                { dataType: "function",  propertyName: (ob)=> getStatusBadge(ob.status) }
            ];
            fillDataIntoTable(
                document.querySelector("#tableBodyClassMembership"),
                data,
                display,
                (ob) => refillMembershipForm(ob, "class"),
                deleteClassMembership
            );

        }
    });
};


const checkMembershipErrors = () => {
    let errors = "";
    if (!membership.name) errors += "Name required\n";
    if (!membership.duration) errors += "Duration required\n";
    if (membership.status == null) errors += "Status required\n";
    return errors;
};

const buttonMembershipSubmit = async () => {

    // 🔥 collect form data
    membership.name = nameEl.value;
    membership.duration = parseInt(durationEl.value);
    membership.price = parseFloat(priceEl.value);
    membership.description = descEl.value;
    membership.status = statusEl.value === "true";

    let errors = checkMembershipErrors();
    if (errors) {
        showError("Validation Error", errors);
        return;
    }

    let url = currentType === "gym"
        ? "/gymmembership/save"
        : "/classmembership/save";

    $.ajax({
        url: url,
        type: "POST",
        contentType: "application/json",
        data: JSON.stringify(membership),
        success: function(res) {
            if (res === "OK") {
                $("#modalMembershipForm").modal("hide");

                refreshGymMembershipTable();
                refreshClassMembershipTable();

                showSuccess("ADDED", currentType + " membership added");
            }
        }
    });
};

const buttonMembershipUpdate = async () => {

    // 🔥 collect updated values
    membership.name = nameEl.value;
    membership.duration = durationEl.value;
    membership.price = priceEl.value;
    membership.description = descEl.value;
    membership.status = statusEl.value === "true";

    let errors = checkMembershipErrors();
    if (errors) {
        showError("Validation Error", errors);
        return;
    }

    let url = currentType === "gym"
        ? "/gymmembership/update"
        : "/classmembership/update";

    $.ajax({
        url: url,
        type: "PUT",
        contentType: "application/json",
        data: JSON.stringify(membership),
        success: function(res) {
            if (res === "OK") {
                $("#modalMembershipForm").modal("hide");

                refreshGymMembershipTable();
                refreshClassMembershipTable();

                showSuccess("UPDATED", currentType + " membership updated");
            }
        }
    });
};
const deleteGymMembership = (data) => {
    $.ajax({
        url: "/gymmembership/delete",
        type: "DELETE",
        contentType: "application/json",
        data: JSON.stringify(data),
        success: () => refreshGymMembershipTable()
    });
};

const deleteClassMembership = (data) => {
    $.ajax({
        url: "/classmembership/delete",
        type: "DELETE",
        contentType: "application/json",
        data: JSON.stringify(data),
        success: () => refreshClassMembershipTable()
    });
};

const refillMembershipForm = (data, type) => {

    membership = data;
    currentType = type;   //

    $("#modalMembershipForm").modal("show");

    nameEl.value = data.name;
    durationEl.value = data.duration;
    priceEl.value = data.price;
    descEl.value = data.description;
    statusEl.value = data.status;

    divButtonMembershipSubmit.style.display = "none";
    divButtonMembershipUpdate.style.display = "block";
};
const refreshMembershipForm = () => {

    membership = {};
    document.querySelector("#formMembership").reset();

    divButtonMembershipSubmit.style.display = "block";
    divButtonMembershipUpdate.style.display = "none";
};

// const printMembership = (data) => {
//     let win = window.open();
//     win.document.write(`
//         <h2>${data.name}</h2>
//         <p>Duration: ${data.duration}</p>
//         <p>Price: ${data.price}</p>
//     `);
//     win.print();
// };