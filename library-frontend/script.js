const API_BASE = "http://localhost:8080/api";
const BOOKS_URL = `${API_BASE}/books`;
const AUTH_URL = `${API_BASE}/auth`;

const authForm = document.getElementById("authForm");
const authUsername = document.getElementById("authUsername");
const authPassword = document.getElementById("authPassword");
const loginBtn = document.getElementById("loginBtn");
const registerBtn = document.getElementById("registerBtn");
const logoutBtn = document.getElementById("logoutBtn");
const authStatus = document.getElementById("authStatus");
const formPanel = document.getElementById("formPanel");

const bookForm = document.getElementById("bookForm");
const bookIdField = document.getElementById("bookId");
const titleField = document.getElementById("title");
const authorField = document.getElementById("author");
const isbnField = document.getElementById("isbn");
const categoryField = document.getElementById("category");
const quantityField = document.getElementById("quantity");
const priceField = document.getElementById("price");

const formTitle = document.getElementById("formTitle");
const submitBtn = document.getElementById("submitBtn");
const cancelBtn = document.getElementById("cancelBtn");
const searchInput = document.getElementById("searchInput");
const tableBody = document.getElementById("booksTableBody");
const emptyState = document.getElementById("emptyState");

let allBooks = [];
let authToken = null;

// ---------- Auth ----------
authForm.addEventListener("submit", (e) => {
    e.preventDefault();
    login();
});

registerBtn.addEventListener("click", async () => {
    const username = authUsername.value.trim();
    const password = authPassword.value;

    if (!username || password.length < 6) {
        showToast("Password must be at least 6 characters", true);
        return;
    }

    try {
        const res = await fetch(`${AUTH_URL}/register`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ username, password })
        });
        if (!res.ok) {
            const err = await res.json();
            throw new Error(err.message || "Registration failed");
        }
        showToast("Registered! Now click Login.");
    } catch (err) {
        showToast(err.message, true);
    }
});

async function login() {
    const username = authUsername.value.trim();
    const password = authPassword.value;

    try {
        const res = await fetch(`${AUTH_URL}/login`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ username, password })
        });
        if (!res.ok) throw new Error("Invalid credentials");

        const data = await res.json();
        authToken = data.token;

        authStatus.textContent = `Logged in as ${data.username} (${data.role})`;
        loginBtn.style.display = "none";
        registerBtn.style.display = "none";
        logoutBtn.style.display = "inline-block";
        authUsername.disabled = true;
        authPassword.disabled = true;
        formPanel.style.display = "block";

        showToast("Login successful");
    } catch (err) {
        showToast(err.message, true);
    }
}

logoutBtn.addEventListener("click", () => {
    authToken = null;
    authStatus.textContent = "";
    loginBtn.style.display = "inline-block";
    registerBtn.style.display = "inline-block";
    logoutBtn.style.display = "none";
    authUsername.disabled = false;
    authPassword.disabled = false;
    authForm.reset();
    formPanel.style.display = "none";
    showToast("Logged out");
});

function authHeaders() {
    return authToken
        ? { "Content-Type": "application/json", "Authorization": `Bearer ${authToken}` }
        : { "Content-Type": "application/json" };
}

// ---------- Fetch & render books ----------
async function fetchBooks() {
    try {
        const res = await fetch(BOOKS_URL);
        if (!res.ok) throw new Error("Failed to fetch books");
        allBooks = await res.json();
        renderBooks(allBooks);
        updateStats(allBooks);
    } catch (err) {
        showToast("Could not load books. Is the backend running?", true);
        console.error(err);
    }
}

function renderBooks(books) {
    tableBody.innerHTML = "";

    if (books.length === 0) {
        emptyState.style.display = "block";
        return;
    }
    emptyState.style.display = "none";

    books.forEach(book => {
        const row = document.createElement("tr");
        const lowStock = book.quantity <= 2;

        row.innerHTML = `
            <td>${escapeHtml(book.title)}</td>
            <td>${escapeHtml(book.author)}</td>
            <td>${escapeHtml(book.isbn)}</td>
            <td>${escapeHtml(book.category || "-")}</td>
            <td class="${lowStock ? 'qty-low' : ''}">${book.quantity}</td>
            <td>₹${Number(book.price).toFixed(2)}</td>
            <td>
                <div class="actions-cell">
                    <button class="icon-btn edit" data-id="${book.id}">Edit</button>
                    <button class="icon-btn delete" data-id="${book.id}">Delete</button>
                </div>
            </td>
        `;
        tableBody.appendChild(row);
    });

    document.querySelectorAll(".edit").forEach(btn =>
        btn.addEventListener("click", () => startEdit(btn.dataset.id))
    );
    document.querySelectorAll(".delete").forEach(btn =>
        btn.addEventListener("click", () => deleteBook(btn.dataset.id))
    );
}

function updateStats(books) {
    const totalTitles = books.length;
    const totalCopies = books.reduce((sum, b) => sum + b.quantity, 0);
    const totalValue = books.reduce((sum, b) => sum + b.quantity * b.price, 0);

    document.getElementById("totalBooks").textContent = totalTitles;
    document.getElementById("totalCopies").textContent = totalCopies;
    document.getElementById("totalValue").textContent = "₹" + totalValue.toFixed(2);
}

// ---------- Form submit (Add / Update) ----------
bookForm.addEventListener("submit", async (e) => {
    e.preventDefault();

    if (!authToken) {
        showToast("Please login first", true);
        return;
    }

    const book = {
        title: titleField.value.trim(),
        author: authorField.value.trim(),
        isbn: isbnField.value.trim(),
        category: categoryField.value.trim(),
        quantity: parseInt(quantityField.value, 10),
        price: parseFloat(priceField.value)
    };

    const id = bookIdField.value;
    const isEdit = Boolean(id);

    try {
        const res = await fetch(isEdit ? `${BOOKS_URL}/${id}` : BOOKS_URL, {
            method: isEdit ? "PUT" : "POST",
            headers: authHeaders(),
            body: JSON.stringify(book)
        });

        if (!res.ok) {
            const err = await res.json();
            throw new Error(err.details ? err.details.join(", ") : (err.message || "Request failed"));
        }

        showToast(isEdit ? "Book updated" : "Book added");
        resetForm();
        fetchBooks();
    } catch (err) {
        showToast(err.message, true);
        console.error(err);
    }
});

// ---------- Edit ----------
function startEdit(id) {
    const book = allBooks.find(b => b.id == id);
    if (!book) return;

    bookIdField.value = book.id;
    titleField.value = book.title;
    authorField.value = book.author;
    isbnField.value = book.isbn;
    categoryField.value = book.category || "";
    quantityField.value = book.quantity;
    priceField.value = book.price;

    formTitle.textContent = "Edit Book";
    submitBtn.textContent = "Update Book";
    cancelBtn.style.display = "inline-block";

    window.scrollTo({ top: 0, behavior: "smooth" });
}

cancelBtn.addEventListener("click", resetForm);

function resetForm() {
    bookForm.reset();
    bookIdField.value = "";
    formTitle.textContent = "Add New Book";
    submitBtn.textContent = "Add Book";
    cancelBtn.style.display = "none";
}

// ---------- Delete ----------
async function deleteBook(id) {
    if (!authToken) {
        showToast("Please login first", true);
        return;
    }
    if (!confirm("Delete this book? This can't be undone.")) return;

    try {
        const res = await fetch(`${BOOKS_URL}/${id}`, {
            method: "DELETE",
            headers: authHeaders()
        });
        if (!res.ok) throw new Error("Delete failed");

        showToast("Book deleted");
        fetchBooks();
    } catch (err) {
        showToast("Could not delete book", true);
        console.error(err);
    }
}

// ---------- Search ----------
searchInput.addEventListener("input", () => {
    const q = searchInput.value.toLowerCase();
    const filtered = allBooks.filter(b =>
        b.title.toLowerCase().includes(q) ||
        b.author.toLowerCase().includes(q) ||
        (b.category || "").toLowerCase().includes(q)
    );
    renderBooks(filtered);
});

// ---------- Utilities ----------
function escapeHtml(str) {
    const div = document.createElement("div");
    div.textContent = str;
    return div.innerHTML;
}

let toastTimeout;
function showToast(message, isError = false) {
    const toast = document.getElementById("toast");
    toast.textContent = message;
    toast.classList.toggle("error", isError);
    toast.classList.add("show");

    clearTimeout(toastTimeout);
    toastTimeout = setTimeout(() => toast.classList.remove("show"), 2500);
}

// ---------- Init ----------
fetchBooks();