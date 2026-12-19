/*auth.js*/
function studentLogin() {
    const studentId = document.getElementById("studentId").value.trim();
    const roomNo = document.getElementById("roomNo").value.trim();

    if (studentId === "" || roomNo === "") {
        alert("Please fill all fields");
        return;
    }

    // Simple auth using browser storage
    localStorage.setItem("studentId", studentId);
    localStorage.setItem("roomNo", roomNo);

    window.location.href = "student_dashboard.html";
}


