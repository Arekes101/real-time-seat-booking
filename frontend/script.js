const API = "http://localhost:8080";

const seatGrid = document.getElementById("seatGrid");
const userIdInput = document.getElementById("userId");
const message = document.getElementById("message");

async function loadSeats() {

    try {

        const response = await fetch(`${API}/seats`);
        const seats = await response.json();

        seatGrid.innerHTML = "";

        let available = 0;
        let booked = 0;

        seats.forEach(seat => {

            const div = document.createElement("div");

            div.classList.add("seat");

            if (seat.status === "AVAILABLE") {

                available++;

                div.classList.add("available");

                div.innerHTML = `
                    <span class="seat-id">${seat.seatId}</span>
                    <span class="seat-status">Available</span>
                `;

                div.onclick = () => bookSeat(seat.seatId);

            } else {

                booked++;

                div.classList.add("booked");

                div.innerHTML = `
                    <span class="seat-id">${seat.seatId}</span>
                    <span class="seat-status">Booked</span>
                `;
            }

            seatGrid.appendChild(div);
        });

        document.getElementById("totalSeats").textContent =
            seats.length;

        document.getElementById("availableSeats").textContent =
            available;

        document.getElementById("bookedSeats").textContent =
            booked;

    } catch (error) {

        message.textContent =
            "Could not connect to backend.";

        console.error(error);
    }
}


async function bookSeat(seatId) {

    const userId = userIdInput.value.trim();

    if (!userId) {

        message.textContent =
            "Enter a user ID first.";

        return;
    }

    message.textContent =
        `Booking seat ${seatId}...`;

    try {

        const response = await fetch(`${API}/book`, {

            method: "POST",

            headers: {
                "Content-Type": "application/json"
            },

            body: JSON.stringify({
                seatId: seatId,
                userId: userId
            })
        });

        if (response.ok) {

            message.textContent =
                `Booking request sent for ${seatId}.`;

            setTimeout(() => {
                loadSeats();
                loadStats();
            }, 1000);

        } else {

            message.textContent =
                "Booking request failed.";
        }

    } catch (error) {

        message.textContent =
            "Backend is not running.";

        console.error(error);
    }
}


async function loadStats() {

    try {

        const response =
            await fetch(`${API}/book/stats`);

        const stats =
            await response.json();

        document.getElementById(
            "successfulBookings"
        ).textContent =
            stats.totalBookings;

        document.getElementById(
            "failedBookings"
        ).textContent =
            stats.failedBookings;

    } catch (error) {

        console.error(error);
    }
}


loadSeats();
loadStats();

setInterval(() => {
    loadSeats();
    loadStats();
}, 3000);