
const API = "/api/toolshare";

async function fetchData(endpoint) {
    const response = await fetch(`${API}${endpoint}`);

    if (!response.ok) {
        throw new Error(`Request failed: ${response.status}`);
    }

    return response.json();
}

function showMessage(elementId, message) {
    document.getElementById(elementId).textContent = message;
}

function createCard(title, lines, buttonText, onClick) {
    const card = document.createElement("article");
    card.className = "data-card";

    const heading = document.createElement("h3");
    heading.textContent = title;
    card.appendChild(heading);

    lines.forEach(line => {
        const paragraph = document.createElement("p");
        paragraph.textContent = line;
        card.appendChild(paragraph);
    });

    if (buttonText) {
        const button = document.createElement("button");
        button.textContent = buttonText;
        button.addEventListener("click", onClick);
        card.appendChild(button);
    }

    return card;
}

async function loadMembers() {
    const list = document.getElementById("member-list");
    showMessage("member-status", "Loading members...");

    try {
        const members = await fetchData("/members");
        document.getElementById("member-count").textContent = members.length;
        list.replaceChildren();

        if (members.length === 0) {
            showMessage("member-status", "No members found.");
            return;
        }

        showMessage("member-status", "");

        members.forEach(member => {
            const card = createCard(
                member.name,
                [
                    `Member ID: ${member.memberId}`,
                    `Phone: ${member.phone}`,
                    `Joined: ${member.membershipStartDate}`
                ],
                "View Details",
                () => loadMemberDetails(member.memberId)
            );

            list.appendChild(card);
        });
    } catch (error) {
        showMessage("member-status", "Unable to load members. Please try again.");
    }
}

async function loadMemberDetails(id) {
    const details = document.getElementById("member-details");
    details.textContent = "Loading member details...";

    try {
        const member = await fetchData(`/members/${id}`);
        details.replaceChildren();

        const heading = document.createElement("h3");
        heading.textContent = member.name;

        const info = document.createElement("p");
        info.textContent =
            `Member ID: ${member.memberId} | Phone: ${member.phone} | Joined: ${member.membershipStartDate}`;

        details.append(heading, info);
    } catch (error) {
        details.textContent =
            error.message.includes("404")
                ? "Member not found."
                : "Unable to load member details.";
    }
}

async function loadTools() {
    const list = document.getElementById("tool-list");
    showMessage("tool-status", "Loading tools...");

    try {
        const tools = await fetchData("/tools");
        document.getElementById("tool-count").textContent = tools.length;
        list.replaceChildren();

        if (tools.length === 0) {
            showMessage("tool-status", "No tools found.");
            return;
        }

        showMessage("tool-status", "");

        tools.forEach(tool => {
            const card = createCard(
                tool.name,
                [
                    `Tool ID: ${tool.toolId}`,
                    `Category: ${tool.category}`,
                    `Location: ${tool.locationCode}`,
                    `Purchased: ${tool.purchaseDate}`
                ],
                "View Details",
                () => loadToolDetails(tool.toolId)
            );

            list.appendChild(card);
        });
    } catch (error) {
        showMessage("tool-status", "Unable to load tools. Please try again.");
    }
}

async function loadToolDetails(id) {
    const details = document.getElementById("tool-details");
    details.textContent = "Loading tool details...";

    try {
        const tool = await fetchData(`/tools/${id}`);
        details.replaceChildren();

        const heading = document.createElement("h3");
        heading.textContent = tool.name;

        const info = document.createElement("p");
        info.textContent =
            `Tool ID: ${tool.toolId} | Category: ${tool.category} | Location: ${tool.locationCode} | Purchased: ${tool.purchaseDate}`;

        details.append(heading, info);
    } catch (error) {
        details.textContent =
            error.message.includes("404")
                ? "Tool not found."
                : "Unable to load tool details.";
    }
}

async function loadBorrowings() {
    const list = document.getElementById("borrowing-list");
    showMessage("borrowing-status", "Loading borrowing records...");

    try {
        const borrowings = await fetchData("/borrowings");
        document.getElementById("borrowing-count").textContent = borrowings.length;
        list.replaceChildren();

        if (borrowings.length === 0) {
            showMessage("borrowing-status", "No borrowing records found.");
            return;
        }

        showMessage("borrowing-status", "");

        borrowings.forEach(record => {
            const card = createCard(
                `Borrowing: Member ${record.id.memberId}`,
                [
                    `Tool ID: ${record.id.toolId}`,
                    `Borrow Date: ${record.id.borrowDate}`,
                    `Return Date: ${record.returnDate || "Not yet returned"}`
                ]
            );

            list.appendChild(card);
        });
    } catch (error) {
        showMessage("borrowing-status", "Unable to load borrowing records.");
    }
}

loadMembers();
loadTools();
loadBorrowings();
