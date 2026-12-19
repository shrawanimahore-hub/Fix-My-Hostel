/*admin.js*/
document.addEventListener("DOMContentLoaded", () => {

    const tableBody = document.getElementById("adminComplaintTable");

    fetch("http://localhost:8080/getAllComplaints")
        .then(res => res.json())
        .then(data => {

            tableBody.innerHTML = "";

            if (data.length === 0) {
                tableBody.innerHTML =
                    `<tr><td colspan="7">No complaints found</td></tr>`;
                return;
            }

            data.forEach(c => {

                const shortDesc =
                    c.description.length > 30
                        ? c.description.substring(0, 30) + "..."
                        : c.description;

                const row = document.createElement("tr");

                row.innerHTML = `
                    <td>${c.student_id}</td>
                    <td>${c.room_no}</td>
                    <td>${c.title}</td>
                    <td>
                        ${shortDesc}
                        <button onclick="viewDescription('${escapeText(c.description)}')">
                            View
                        </button>
                    </td>
                    <td>${c.date}</td>
                    <td class="status-${c.status.toLowerCase()}">${c.status}</td>
                    <td>
                        <select onchange="updateStatus(${c.id}, this.value)">
                            <option value="Pending" ${c.status === "Pending" ? "selected" : ""}>Pending</option>
                            <option value="Approved" ${c.status === "Approved" ? "selected" : ""}>Approved</option>
                            <option value="Rejected" ${c.status === "Rejected" ? "selected" : ""}>Rejected</option>
                        </select>
                    </td>
                `;

                tableBody.appendChild(row);
            });
        })
        .catch(() => {
            alert("Failed to load complaints");
        });
});

/* STATUS UPDATE */
function updateStatus(id, status) {
    fetch("http://localhost:8080/updateStatus", {
        method: "POST",
        headers: { "Content-Type": "text/plain" },
        body: id + "," + status
    }).then(() => location.reload());
}

/* MODAL HANDLING */
function viewDescription(desc) {
    document.getElementById("fullDescription").innerText = desc;
    document.getElementById("descModal").style.display = "flex";
}

function closeModal() {
    document.getElementById("descModal").style.display = "none";
}

/* SAFETY: escape quotes */
function escapeText(text) {
    return text.replace(/'/g, "\\'");
}
