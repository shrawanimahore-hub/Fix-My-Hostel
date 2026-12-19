function submitComplaint() {

    const studentId = localStorage.getItem("studentId");
    const roomNo = document.getElementById("roomNo").value.trim();
    const department = document.getElementById("department").value.trim();
    const title = document.getElementById("title").value.trim();
    const description = document.getElementById("description").value.trim();

    if (!studentId) {
        alert("Session expired. Please login again.");
        window.location.href = "student_login.html";
        return;
    }

    if (!roomNo || !department || !title || !description) {
        alert("Please fill all fields");
        return;
    }

    const payload =
        studentId + "," +
        roomNo + "," +
        department + "," +
        title + "," +
        description;

    fetch("http://localhost:8080/addComplaint", {
        method: "POST",
        headers: {
            "Content-Type": "text/plain"
        },
        body: payload
    })
    .then(res => {

        if (!res.ok) {
            throw new Error();
        }

        // SUCCESS POP-UP
        alert("Your complaint has been submitted successfully!");

        // Clear form
        document.getElementById("roomNo").value = "";
        document.getElementById("department").value = "";
        document.getElementById("title").value = "";
        document.getElementById("description").value = "";

    })
    .catch(() => {
        alert("Failed to submit complaint");
    });
}