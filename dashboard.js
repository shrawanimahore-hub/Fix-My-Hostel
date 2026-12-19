/*dashboard.js*/
const studentId = localStorage.getItem("studentId");
const roomNo = localStorage.getItem("roomNo");

if (!studentId) {
    window.location.href = "student_login.html";
}

document.getElementById("welcomeText")
    .innerText = `Welcome, Student ${studentId} (Room ${roomNo})`;

fetch(`http://localhost:8080/dashboardCounts?studentId=${studentId}`)
.then(res => res.json())
.then(c => {
    const cards = document.querySelectorAll(".card p");
    cards[0].innerText = c.total;
    cards[1].innerText = c.pending;
    cards[2].innerText = c.resolved;
});
