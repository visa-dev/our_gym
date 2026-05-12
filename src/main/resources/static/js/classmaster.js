let classMaster = {};
let oldClassMaster = {};

let classTypeEl = document.querySelector("#classType");
let classSessionEl = document.querySelector("#classSession");
let generatedNameEl = document.querySelector("#generatedName");
let classStatusEl = document.querySelector("#classStatus");

window.addEventListener("load", () => {

    refreshClassMasterTable();
    classMaster = {};

});

// ================= TABLE =================
const refreshClassMasterTable = () => {

    $.ajax({

        url: "/classmaster/alldata",
        type: "GET",

        success: function (data) {

            let display = [

                {dataType: "string", propertyName: "classType"},
                {dataType: "string", propertyName: "session"},
                {dataType: "string", propertyName: "generatedName"},

                {
                    dataType: "function",
                    propertyName: (ob) => {

                        if (ob.status === "ACTIVE") {

                            return "<span class='badge bg-success'>ACTIVE</span>";

                        } else {

                            return "<span class='badge bg-danger'>INACTIVE</span>";

                        }

                    }
                }

            ];

            fillDataIntoTable(

                document.querySelector("#tableBodyClassMaster"),
                data,
                display,
                refillClassMasterForm,
                deleteClassMaster

            );

        }

    });

};

// ================= AUTO GENERATE =================
const generateClassName = () => {

    if (classTypeEl.value !== "" &&
        classSessionEl.value !== "") {

        generatedNameEl.value =
            classTypeEl.value.trim() + " " +
            classSessionEl.value;

        classMaster.generatedName =
            generatedNameEl.value;

    }

};

// ================= REFILL =================
const refillClassMasterForm = (data) => {

    classMaster = data;
    oldClassMaster = JSON.parse(JSON.stringify(data));

    $("#modalClassMasterForm").modal("show");

    classTypeEl.value = classMaster.classType;
    classSessionEl.value = classMaster.session;
    generatedNameEl.value = classMaster.generatedName;
    classStatusEl.value = classMaster.status;

    setElementColor([

        classTypeEl,
        classSessionEl,
        generatedNameEl,
        classStatusEl

    ], "2px solid green");

    divButtonClassMasterUpdate.style.display = "block";
    divButtonClassMasterSubmit.style.display = "none";

};

// ================= VALIDATIONS =================
classTypeEl.addEventListener("keyup", () => {

    textElementValidator(

        classTypeEl,
        "^[A-Za-z ]{2,50}$",
        classMaster,
        "classType"

    );

    generateClassName();

});

classSessionEl.addEventListener("change", () => {

    selectElementValidator(

        classSessionEl,
        classMaster,
        "session"

    );

    generateClassName();

});

classStatusEl.addEventListener("change", () => {

    selectElementValidator(

        classStatusEl,
        classMaster,
        "status"

    );

});

// ================= ERROR CHECK =================
const checkClassMasterErrors = () => {

    let errors = "";

    if (!classMaster.classType)
        errors += "Class type required\n";

    if (!classMaster.session)
        errors += "Session required\n";

    if (!classMaster.generatedName)
        errors += "Generated name required\n";

    if (!classMaster.status)
        errors += "Status required\n";

    return errors;

};

// ================= SUBMIT =================
const buttonClassMasterSubmit = async () => {

    let errors = checkClassMasterErrors();

    if (errors !== "") {

        showError("Validation Error", errors);
        return;

    }

    const confirmed = await confirmAction({

        title: "Add Class?",
        html: `${classMaster.generatedName}`

    });

    if (!confirmed) return;

    $.ajax({

        url: "/classmaster/save",
        type: "POST",
        contentType: "application/json",
        data: JSON.stringify(classMaster),

        success: function (res) {

            if (res === "OK") {

                $("#modalClassMasterForm").modal("hide");

                refreshClassMasterTable();

                showSuccess("ADDED", "Class added successfully");

            } else {
                showError(
                    "This Class Name Already Exist!"
                );
            }

        }

    });

};

// ================= UPDATE =================
const buttonClassMasterUpdate = async () => {

    let errors = checkClassMasterErrors();

    if (errors !== "") {

        showError("Validation Error", errors);
        return;

    }

    const confirmed = await confirmAction({

        title: "Update Class?"

    });

    if (!confirmed) return;

    $.ajax({

        url: "/classmaster/update",
        type: "PUT",
        contentType: "application/json",
        data: JSON.stringify(classMaster),

        success: function (res) {

            if (res === "OK") {

                $("#modalClassMasterForm").modal("hide");

                refreshClassMasterTable();

                showSuccess("UPDATED", "Class updated successfully");

            }

        }

    });

};

// ================= DELETE =================
const deleteClassMaster = async (data) => {

    classMaster = data;

    const confirmed = await confirmAction({

        title: "Delete Class?"

    });

    if (!confirmed) return;

    $.ajax({

        url: "/classmaster/delete",
        type: "DELETE",
        contentType: "application/json",
        data: JSON.stringify(classMaster),

        success: function (res) {

            if (res === "OK") {

                refreshClassMasterTable();

                showSuccess("DELETED", "Class deleted successfully");

            }

        }

    });

};

// ================= FORM =================
const refreshClassMasterForm = () => {

    classMaster = {};

    document.querySelector("#formClassMaster").reset();

    classStatusEl.value = "ACTIVE";
    classMaster.status = "ACTIVE";

    generatedNameEl.value = "";

    divButtonClassMasterUpdate.style.display = "none";
    divButtonClassMasterSubmit.style.display = "block";

};

// ================= CLEAR =================
const buttonClassMasterClear = async () => {

    const confirmed = await confirmAction({

        title: "Clear Form?"

    });

    if (confirmed)
        refreshClassMasterForm();

};