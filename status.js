/*status.js*/
const studentId = localStorage.getItem("studentId");
if (!studentId) location.href = "student_login.html";

fetch(`http://localhost:8080/getStudentComplaints?studentId=${studentId}`)
.then(res => res.json())
.then(data => {
    const table = document.getElementById("complaintTable");
    table.innerHTML = "";

    data.forEach(c => {
       let cls =
    c.status === "Pending" ? "status-pending" :
    c.status === "Approved" ? "status-approved" :
    c.status === "Resolved" ? "status-resolved" :
    "status-rejected";

        table.innerHTML += `
        <tr>
            <td>${c.title}</td>
            <td>${c.department}</td>
            <td>${c.date}</td>
            <td class="${cls}">${c.status}</td>
        </tr>`;
    });
});
