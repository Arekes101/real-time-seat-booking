const POLL_MS = 3000;
const RESULT_ATTEMPTS = 20;

const seatGrid = document.getElementById("seatGrid");
const userIdInput = document.getElementById("userId");
const message = document.getElementById("message");

const setText = (id, value) => {
    document.getElementById(id).textContent = value;
};

const wait = (ms) => new Promise((resolve) => setTimeout(resolve, ms));

async function getJson(path) {
    const response = await fetch(path);
    if (!response.ok) {
        throw new Error(`${path} answered ${response.status}`);
    }
    return response.json();
}

function seatButton(seat) {
    const free = seat.status === "AVAILABLE";
    const button = document.createElement("button");
    button.type = "button";
    button.className = `seat ${free ? "available" : "booked"}`;
    button.disabled = !free;
    button.dataset.seat = seat.seatId;

    const id = document.createElement("span");
    id.className = "seat-id";
    id.textContent = seat.seatId;
    const status = document.createElement("span");
    status.className = "seat-status";
    status.textContent = free ? "Available" : "Booked";
    button.append(id, status);

    button.addEventListener("click", () => bookSeat(seat.seatId));
    return button;
}

async function refresh() {
    try {
        const [seats, stats] = await Promise.all([getJson("/seats"), getJson("/book/stats")]);
        const focused = document.activeElement?.dataset?.seat;
        seatGrid.replaceChildren(...seats.map(seatButton));
        if (focused) {
            seatGrid.querySelector(`[data-seat="${focused}"]`)?.focus();
        }

        const available = seats.filter((seat) => seat.status === "AVAILABLE").length;
        setText("totalSeats", seats.length);
        setText("availableSeats", available);
        setText("bookedSeats", seats.length - available);
        setText("successfulBookings", stats.totalBookings);
        setText("failedBookings", stats.failedBookings);
    } catch (error) {
        message.textContent = "Could not reach the server. Trying again.";
        console.error(error);
    }
}

/** The server answers 404 until the booking has been processed. */
async function waitForResult(bookingId) {
    for (let attempt = 0; attempt < RESULT_ATTEMPTS; attempt++) {
        const response = await fetch(`/book/${bookingId}`);
        if (response.ok) {
            return (await response.json()).status;
        }
        await wait(300);
    }
    return "UNKNOWN";
}

async function bookSeat(seatId) {
    const userId = userIdInput.value.trim();
    if (!userId) {
        message.textContent = "Enter your user ID first.";
        userIdInput.focus();
        return;
    }

    message.textContent = `Booking seat ${seatId}…`;
    try {
        const response = await fetch("/book", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ seatId, userId }),
        });
        if (!response.ok) {
            throw new Error(`Booking answered ${response.status}`);
        }
        const { bookingId } = await response.json();
        const outcome = await waitForResult(bookingId);
        message.textContent = {
            SUCCESS: `Seat ${seatId} is yours.`,
            FAILED: `Someone else booked seat ${seatId} first. Pick another one.`,
        }[outcome] ?? `Seat ${seatId} is still being processed. The seat list will update.`;
    } catch (error) {
        message.textContent = "The booking could not be sent. Try again.";
        console.error(error);
    }
    await refresh();
}

document.getElementById("refresh").addEventListener("click", refresh);
refresh();
setInterval(refresh, POLL_MS);
