const nameInput =
document.getElementById("nameInput");

const emailInput =
document.getElementById("emailInput");

const phoneInput =
document.getElementById("phoneInput");

const courseInput =
document.getElementById("courseInput");

const photoInput =
document.getElementById("photoInput");

nameInput.addEventListener("input",()=>{

document.getElementById("previewName").innerText=
nameInput.value;

});

emailInput.addEventListener("input",()=>{

document.getElementById("previewEmail").innerText=
emailInput.value;

});

phoneInput.addEventListener("input",()=>{

document.getElementById("previewPhone").innerText=
phoneInput.value;

});

courseInput.addEventListener("input",()=>{

document.getElementById("previewCourse").innerText=
courseInput.value;

});

let cropper;

const cropModal =
document.getElementById("cropModal");

const cropImage =
document.getElementById("cropImage");

const applyCropBtn =
document.getElementById("applyCropBtn");

photoInput.addEventListener("change",function(){

    const file =
    this.files[0];

    if(!file){
        return;
    }

    const reader =
    new FileReader();

    reader.onload = function(e){

        cropModal.style.display =
        "flex";

        cropImage.src =
        e.target.result;

        cropImage.onload = function(){

            if(cropper){
                cropper.destroy();
            }

            cropper =
            new Cropper(
                cropImage,
                {
                    aspectRatio:516/650,
                    viewMode:1,
                    dragMode:"move",
                    movable:true,
                    zoomable:true,
                    scalable:false,
                    rotatable:false,
                    responsive:true
                }
            );

        };

    };

    reader.readAsDataURL(file);

});

applyCropBtn.addEventListener("click",function(){

    const canvas =
    cropper.getCroppedCanvas({

        width:516,

        height:650

    });

    const croppedImage =
    canvas.toDataURL("image/png");

    document.getElementById("previewPhoto").src =
    croppedImage;

    cropModal.style.display =
    "none";

    cropper.destroy();
    cropper = null;

});

document
.getElementById("downloadPngBtn")
.addEventListener("click",async()=>{

const canvas=
await html2canvas(
document.getElementById("idCard"),
{
scale:2,
useCORS:true
}
);

const link=
document.createElement("a");

link.download=
"sfj-id-card.png";

link.href=
canvas.toDataURL("image/png");

link.click();

});

document
.getElementById("downloadPdfBtn")
.addEventListener("click",async()=>{

const canvas=
await html2canvas(
document.getElementById("idCard"),
{
scale:2,
useCORS:true
}
);

const imgData=
canvas.toDataURL("image/png");

const { jsPDF }=
window.jspdf;

const pdf=
new jsPDF(
"portrait",
"px",
[870,1231]
);

pdf.addImage(
imgData,
"PNG",
0,
0,
870,
1231
);

pdf.save(
"sfj-id-card.pdf"
);

});