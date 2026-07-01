console.log("photo-editor.js loaded");

let cropper = null;

const photoInput =
    document.getElementById("photoInput");

const image =
    document.getElementById("photoPreview");

photoInput.addEventListener(
    "change",
    function (event) {

        console.log("File selected");

        const file =
            event.target.files[0];

        if (!file) {
            return;
        }

        const reader =
            new FileReader();

        reader.onload =
            function (e) {

                image.src =
                    e.target.result;

                console.log("Image Loaded");

                if (cropper) {

                    cropper.destroy();
                }

                console.log("Creating Cropper");

                cropper =
                    new Cropper(image, {

                        aspectRatio: 516 / 650,

                        viewMode: 1,

                        dragMode: "move",

                        movable: true,

                        zoomable: true,

                        scalable: true,

                        rotatable: false,

                        cropBoxMovable: false,

                        cropBoxResizable: false,

                        autoCropArea: 1

                    });
            };

        reader.readAsDataURL(file);
    }
);

document
    .getElementById("downloadBtn")
    .addEventListener(
        "click",
        function () {

            if (!cropper) {

                alert(
                    "Please Select Photo First"
                );

                return;
            }

            const canvas =
                cropper.getCroppedCanvas({

                    width: 516,

                    height: 650

                });

            const croppedImage =
                canvas.toDataURL(
                    "image/png"
                );

            const requestData = {

                company:
                    document.getElementById(
                        "company"
                    ).value,

                employeeId:
                    document.getElementById(
                        "employeeId"
                    ).value,

                employeeName:
                    document.getElementById(
                        "employeeName"
                    ).value,

                designation:
                    document.getElementById(
                        "designation"
                    ).value,

                bloodGroup:
                    document.getElementById(
                        "bloodGroup"
                    ).value,

                emergencyName:
                    document.getElementById(
                        "emergencyName"
                    ).value,

                emergencyRelation:
                    document.getElementById(
                        "emergencyRelation"
                    ).value,

                emergencyContact:
                    document.getElementById(
                        "emergencyContact"
                    ).value,

                croppedImage:
                    croppedImage
            };

            fetch(
                "/api/generate-card",
                {

                    method: "POST",

                    headers: {

                        "Content-Type":
                            "application/json"
                    },

                    body:
                        JSON.stringify(
                            requestData
                        )
                }
            )
            .then(
                response =>
                    response.text()
            )
            .then(
                data => {

                    console.log(
                        data
                    );

                    window.location.href =
                        "/api/download-zip";
                }
            )
            .catch(
                error => {

                    console.error(
                        error
                    );

                    alert(
                        "Generation Failed"
                    );
                }
            );
        }
    );

    document
    .getElementById("downloadPdfBtn")
    .addEventListener(
        "click",
        function () {

            if (!cropper) {

                alert(
                    "Please Select Photo First"
                );

                return;
            }

            const canvas =
                cropper.getCroppedCanvas({

                    width: 516,

                    height: 650

                });

            const croppedImage =
                canvas.toDataURL(
                    "image/png"
                );

            const requestData = {

                company:
                    document.getElementById(
                        "company"
                    ).value,

                employeeId:
                    document.getElementById(
                        "employeeId"
                    ).value,

                employeeName:
                    document.getElementById(
                        "employeeName"
                    ).value,

                designation:
                    document.getElementById(
                        "designation"
                    ).value,

                bloodGroup:
                    document.getElementById(
                        "bloodGroup"
                    ).value,

                emergencyName:
                    document.getElementById(
                        "emergencyName"
                    ).value,

                emergencyRelation:
                    document.getElementById(
                        "emergencyRelation"
                    ).value,

                emergencyContact:
                    document.getElementById(
                        "emergencyContact"
                    ).value,

                croppedImage:
                    croppedImage
            };

            fetch(
                "/api/generate-card",
                {

                    method: "POST",

                    headers: {

                        "Content-Type":
                            "application/json"
                    },

                    body:
                        JSON.stringify(
                            requestData
                        )
                }
            )
            .then(
                response =>
                    response.text()
            )
            .then(
                data => {

                    window.location.href =
                        "/api/download-pdf";
                }
            );
        }
    );