const $ = (id) => document.getElementById(id);

// Sends a request to the REST API and returns the JSON answer
async function api(path, method = "GET", body) {
  const response = await fetch("/api" + path, {
    method,
    headers: body ? { "Content-Type": "application/json" } : {},
    body: body ? JSON.stringify(body) : undefined,
  });
  if (!response.ok) {
    const data = await response.json().catch(() => ({}));
    throw new Error(data.error || "Request failed");
  }
  return response.status === 204 ? null : response.json();
}

function showMessage(text, isError = false) {
  $("message").textContent = text;
  $("message").classList.toggle("error", isError);
  $("message").hidden = false;
}

// Runs an action, then reloads the page data and reports the result
async function run(action, successText) {
  try {
    await action();
    await loadSchedule();
    if (successText) showMessage(successText);
  } catch (error) {
    showMessage(error.message, true);
  }
}

// textContent is used everywhere, so user input is never treated as HTML
function element(tag, className, text) {
  const node = document.createElement(tag);
  node.className = className;
  if (text !== undefined) node.textContent = text;
  return node;
}

function deleteButton(text, path, successText) {
  const button = element("button", "secondary", text);
  button.addEventListener("click", () => run(() => api(path, "DELETE"), successText));
  return button;
}

async function loadSchedule() {
  const date = $("scheduleDate").value;
  const [rooms, bookings] = await Promise.all([
    api("/rooms"),
    api("/bookings?date=" + date),
  ]);
  showRooms(rooms, bookings);
  fillRoomSelect(rooms);
}

function showRooms(rooms, bookings) {
  $("emptyMessage").hidden = rooms.length > 0;
  $("roomList").replaceChildren(...rooms.map((room) => {
    const card = element("article", "room");

    const head = element("div", "room-head");
    const title = element("div", "");
    title.append(element("h3", "", room.name), element("span", "muted", `Up to ${room.capacity} people`));
    head.append(title, deleteButton("Delete room", "/rooms/" + room.id, "Room deleted"));
    card.append(head);

    const roomBookings = bookings.filter((booking) => booking.room.id === room.id);
    if (roomBookings.length === 0) {
      card.append(element("p", "muted", "Free all day"));
    }
    for (const booking of roomBookings) {
      const row = element("div", "booking");
      const text = element("span", "");
      // "2027-01-15T10:00:00" -> "10:00"
      const start = booking.startTime.slice(11, 16);
      const end = booking.endTime.slice(11, 16);
      text.append(element("time", "", `${start}–${end}`), booking.customerName);
      row.append(text, deleteButton("Cancel", "/bookings/" + booking.id, "Booking cancelled"));
      card.append(row);
    }
    return card;
  }));
}

function fillRoomSelect(rooms) {
  const selected = $("bookingRoom").value;
  $("bookingRoom").replaceChildren(...rooms.map((room) => new Option(room.name, room.id)));
  if (rooms.some((room) => String(room.id) === selected)) {
    $("bookingRoom").value = selected;
  }
}

$("bookingForm").addEventListener("submit", (event) => {
  event.preventDefault();
  const date = $("bookingDate").value;
  run(async () => {
    await api("/bookings", "POST", {
      roomId: Number($("bookingRoom").value),
      customerName: $("customerName").value,
      startTime: `${date}T${$("startTime").value}`,
      endTime: `${date}T${$("endTime").value}`,
    });
    $("scheduleDate").value = date; // show the day that was just booked
  }, "Room booked");
});

$("roomForm").addEventListener("submit", (event) => {
  event.preventDefault();
  run(async () => {
    await api("/rooms", "POST", {
      name: $("roomName").value,
      capacity: Number($("roomCapacity").value),
    });
    $("roomName").value = "";
  }, "Room added");
});

$("scheduleDate").addEventListener("change", () => {
  if (!$("scheduleDate").value) return;
  $("bookingDate").value = $("scheduleDate").value;
  run(async () => {});
});

// Start with tomorrow, in the user's own time zone
const day = new Date();
day.setDate(day.getDate() + 1);
const pad = (number) => String(number).padStart(2, "0");
const tomorrow = `${day.getFullYear()}-${pad(day.getMonth() + 1)}-${pad(day.getDate())}`;
$("scheduleDate").value = tomorrow;
$("bookingDate").value = tomorrow;
run(async () => {});
