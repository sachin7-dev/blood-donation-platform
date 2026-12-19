const BLOOD_GROUPS = ["A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"];

const COMPATIBILITY_MAP = {
    "O-": ["O-"],
    "O+": ["O-", "O+"],
    "A-": ["O-", "A-"],
    "A+": ["O-", "O+", "A-", "A+"],
    "B-": ["O-", "B-"],
    "B+": ["O-", "O+", "B-", "B+"],
    "AB-": ["O-", "A-", "B-", "AB-"],
    "AB+": ["O-", "O+", "A-", "A+", "B-", "B+", "AB-", "AB+"]
};

const COMPATIBLE_RECIPIENTS_MAP = BLOOD_GROUPS.reduce((acc, donorGroup) => {
    acc[donorGroup] = BLOOD_GROUPS.filter(recipient =>
        (COMPATIBILITY_MAP[recipient] || []).includes(donorGroup)
    );
    return acc;
}, {});

const NAV_ITEMS = [
    { href: "index.html", label: "Home" },
    { href: "donor.html", label: "Donate Blood" },
    { href: "donors.html", label: "Find a Donor" },
    { href: "request.html", label: "Need Blood" },
    { href: "inventory.html", label: "Blood Stock" },
    { href: "dashboard.html", label: "Overview" }
];

function el(tag, className, text) {
    const node = document.createElement(tag);
    if (className) {
        node.className = className;
    }
    if (text !== undefined && text !== null) {
        node.textContent = String(text);
    }
    return node;
}

function createBadge(text, variant) {
    return el("span", "badge badge-" + (variant || "muted"), text);
}

function createTextParagraph(text, className) {
    return el("p", className || "", text);
}

function createBrandLogoSvg() {
    const ns = "http://www.w3.org/2000/svg";
    const svg = document.createElementNS(ns, "svg");
    svg.setAttribute("viewBox", "0 0 24 24");
    svg.setAttribute("fill", "none");
    svg.setAttribute("stroke", "currentColor");
    svg.setAttribute("stroke-width", "2.2");
    svg.setAttribute("stroke-linecap", "round");
    svg.setAttribute("stroke-linejoin", "round");

    const drop = document.createElementNS(ns, "path");
    drop.setAttribute("d", "M12 2.5C12 2.5 6 9.3 6 14a6 6 0 0 0 12 0c0-4.7-6-11.5-6-11.5z");

    const cross = document.createElementNS(ns, "path");
    cross.setAttribute("d", "M12 11v6M9 14h6");

    svg.appendChild(drop);
    svg.appendChild(cross);
    return svg;
}

function applySavedTheme() {
    const storageKey = "bdn_theme";
    const saved = window.localStorage ? localStorage.getItem(storageKey) : null;
    const initialTheme = saved === "dark" ? "dark" : "light";
    document.documentElement.dataset.theme = initialTheme;
    return initialTheme;
}

function applySavedTextSize() {
    const storageKey = "bdn_text_size";
    const saved = window.localStorage ? localStorage.getItem(storageKey) : null;
    const initialSize = saved === "large" ? "large" : "normal";
    document.documentElement.dataset.textSize = initialSize;
    return initialSize;
}

function renderSkipLink() {
    if (document.querySelector(".skip-link")) {
        return;
    }
    const main = document.querySelector("main");
    if (main && !main.id) {
        main.id = "mainContent";
    }
    const skip = el("a", "skip-link", "Skip to main content");
    skip.href = "#" + (main ? main.id : "mainContent");
    document.body.prepend(skip);
}

function renderSiteHeader() {
    const header = document.getElementById("siteHeader");
    if (!header) {
        return;
    }

    const activeHref = header.dataset.active || "index.html";
    const currentTheme = applySavedTheme();
    const currentTextSize = applySavedTextSize();

    const inner = el("div", "header-inner");

    const brand = el("a", "brand");
    brand.href = "index.html";
    const mark = el("span", "brand-mark");
    mark.setAttribute("aria-hidden", "true");
    mark.appendChild(createBrandLogoSvg());

    const brandText = el("span");
    brandText.appendChild(el("span", "brand-title", "Blood Donation Network"));
    brandText.appendChild(el("span", "brand-subtitle", "Connecting Donors & Patients"));
    brand.appendChild(mark);
    brand.appendChild(brandText);

    const nav = el("nav", "navbar");
    nav.id = "mainNavbar";
    nav.setAttribute("aria-label", "Main navigation");
    NAV_ITEMS.forEach(item => {
        const isCurrent = item.href === activeHref;
        const link = el("a", isCurrent ? "active" : "", item.label);
        link.href = item.href;
        if (isCurrent) {
            link.setAttribute("aria-current", "page");
        }
        nav.appendChild(link);
    });

    const actions = el("div", "header-actions");

    const cmdBtn = el("button", "cmd-trigger");
    cmdBtn.type = "button";
    cmdBtn.title = "Quick search (Ctrl+K or Cmd+K)";
    cmdBtn.setAttribute("aria-label", "Open quick search");
    cmdBtn.appendChild(el("span", "", "Search"));
    cmdBtn.addEventListener("click", openCommandPalette);

    const textSizeBtn = el(
        "button",
        "theme-toggle",
        currentTextSize === "large" ? "A Normal" : "A+ Larger"
    );
    textSizeBtn.id = "textSizeToggleBtn";
    textSizeBtn.type = "button";
    textSizeBtn.title = "Switch between standard and larger text size";
    textSizeBtn.setAttribute("aria-pressed", String(currentTextSize === "large"));
    textSizeBtn.addEventListener("click", () => {
        const next = document.documentElement.dataset.textSize === "large" ? "normal" : "large";
        document.documentElement.dataset.textSize = next;
        if (window.localStorage) {
            localStorage.setItem("bdn_text_size", next);
        }
        textSizeBtn.textContent = next === "large" ? "A Normal" : "A+ Larger";
        textSizeBtn.setAttribute("aria-pressed", String(next === "large"));
    });

    const themeBtn = el(
        "button",
        "theme-toggle",
        currentTheme === "dark" ? "Light" : "Dark"
    );
    themeBtn.id = "themeToggleBtn";
    themeBtn.type = "button";
    themeBtn.title = "Switch between light and dark display";
    themeBtn.setAttribute("aria-pressed", String(currentTheme === "dark"));
    themeBtn.addEventListener("click", () => {
        const next = document.documentElement.dataset.theme === "dark" ? "light" : "dark";
        document.documentElement.dataset.theme = next;
        if (window.localStorage) {
            localStorage.setItem("bdn_theme", next);
        }
        themeBtn.textContent = next === "dark" ? "Light" : "Dark";
        themeBtn.setAttribute("aria-pressed", String(next === "dark"));
    });

    const statusBadge = el("span", "api-status");
    statusBadge.id = "apiStatus";
    statusBadge.setAttribute("role", "status");
    statusBadge.setAttribute("aria-live", "polite");
    statusBadge.appendChild(el("span", "status-dot"));
    statusBadge.appendChild(document.createTextNode("Connecting..."));

    const menuBtn = el("button", "mobile-menu-btn", "Menu");
    menuBtn.type = "button";
    menuBtn.setAttribute("aria-expanded", "false");
    menuBtn.setAttribute("aria-controls", "mainNavbar");
    menuBtn.addEventListener("click", () => {
        const isOpen = nav.classList.toggle("open");
        menuBtn.setAttribute("aria-expanded", String(isOpen));
    });

    actions.appendChild(cmdBtn);
    actions.appendChild(textSizeBtn);
    actions.appendChild(themeBtn);
    actions.appendChild(statusBadge);
    actions.appendChild(menuBtn);

    inner.appendChild(brand);
    inner.appendChild(nav);
    inner.appendChild(actions);
    header.replaceChildren(inner);
}

function buildCommandPaletteEntries() {
    const entries = [
        { title: "Home & Blood Compatibility Guide", hint: "Start Here", href: "index.html" },
        { title: "Donate Blood (Register as a Donor)", hint: "Volunteer", href: "donor.html" },
        { title: "Find a Donor Near You", hint: "Directory", href: "donors.html" },
        { title: "Need Blood Urgently (Request Help)", hint: "Emergency", href: "request.html" },
        { title: "Blood Stock & Donor Follow-Ups", hint: "Inventory", href: "inventory.html" },
        { title: "Live Network Overview", hint: "Summary", href: "dashboard.html" }
    ];

    BLOOD_GROUPS.forEach(group => {
        entries.push({
            title: "Find " + group + " Donors",
            hint: "Donor Search",
            href: "donors.html?bloodGroup=" + encodeURIComponent(group)
        });
        entries.push({
            title: "Request Blood Type " + group,
            hint: "Need Blood",
            href: "request.html?bloodGroup=" + encodeURIComponent(group)
        });
    });

    return entries;
}

function openCommandPalette() {
    let backdrop = document.getElementById("cmdPaletteBackdrop");
    if (!backdrop) {
        backdrop = el("div", "modal-backdrop");
        backdrop.id = "cmdPaletteBackdrop";

        const modal = el("div", "modal");
        modal.setAttribute("role", "dialog");
        modal.setAttribute("aria-modal", "true");
        modal.setAttribute("aria-label", "Quick navigation search");

        const header = el("div", "modal-header");
        header.appendChild(el("h2", "", "Quick Search"));
        const closeBtn = el("button", "btn btn-sm btn-outline", "Close");
        closeBtn.type = "button";
        closeBtn.addEventListener("click", () => {
            backdrop.hidden = true;
        });
        header.appendChild(closeBtn);

        const searchInput = document.createElement("input");
        searchInput.type = "search";
        searchInput.id = "cmdSearchInput";
        searchInput.placeholder = "Type a page or blood type (e.g. O-, donate, urgent)...";

        const list = el("div", "cmd-list");
        list.id = "cmdResultsList";

        const allEntries = buildCommandPaletteEntries();
        const renderEntries = (query) => {
            const q = (query || "").trim().toLowerCase();
            const matches = allEntries
                .filter(entry => !q || entry.title.toLowerCase().includes(q) || entry.hint.toLowerCase().includes(q))
                .slice(0, 10);

            if (matches.length === 0) {
                list.replaceChildren(el("div", "empty-state", "No matching shortcuts."));
                return;
            }

            list.replaceChildren(
                ...matches.map(item => {
                    const link = el("a", "cmd-item");
                    link.href = item.href;
                    link.appendChild(el("span", "", item.title));
                    link.appendChild(el("span", "", item.hint));
                    return link;
                })
            );
        };

        searchInput.addEventListener("input", () => renderEntries(searchInput.value));
        searchInput.addEventListener("keydown", event => {
            if (event.key === "Enter") {
                const first = list.querySelector("a.cmd-item");
                if (first) {
                    window.location.href = first.href;
                }
            }
        });

        backdrop.addEventListener("click", event => {
            if (event.target === backdrop) {
                backdrop.hidden = true;
            }
        });

        modal.appendChild(header);
        modal.appendChild(searchInput);
        modal.appendChild(list);
        backdrop.appendChild(modal);
        document.body.appendChild(backdrop);
        renderEntries("");
    }

    backdrop.hidden = false;
    const input = document.getElementById("cmdSearchInput");
    input.value = "";
    input.dispatchEvent(new Event("input"));
    input.focus();
}

function showToast(text, variant) {
    let container = document.getElementById("toastContainer");
    if (!container) {
        container = el("div", "toast-container");
        container.id = "toastContainer";
        container.setAttribute("aria-live", "polite");
        document.body.appendChild(container);
    }

    const toast = el("div", "toast " + (variant || "info"));
    toast.appendChild(el("span", "", text));
    const closeBtn = el("button", "toast-close", "×");
    closeBtn.type = "button";
    closeBtn.setAttribute("aria-label", "Dismiss notification");
    closeBtn.addEventListener("click", () => toast.remove());
    toast.appendChild(closeBtn);
    container.appendChild(toast);

    window.setTimeout(() => {
        if (toast.isConnected) {
            toast.remove();
        }
    }, 3800);
}

function createSkeletonGrid(count) {
    const grid = el("div", "cards-grid");
    const total = count || 3;
    for (let i = 0; i < total; i++) {
        const card = el("div", "skeleton-card");
        card.appendChild(el("div", "skeleton-line medium"));
        card.appendChild(el("div", "skeleton-line short"));
        card.appendChild(el("div", "skeleton-line"));
        card.appendChild(el("div", "skeleton-line medium"));
        grid.appendChild(card);
    }
    return grid;
}

function createPhoneWithCopy(phone) {
    const raw = String(phone || "").trim();
    const sanitized = raw.replace(/[^+\d]/g, "");
    const wrapper = el("span", "inline-actions");

    if (!sanitized) {
        wrapper.appendChild(el("span", "", raw || "N/A"));
        return wrapper;
    }

    const link = document.createElement("a");
    link.className = "phone-link";
    link.href = "tel:" + sanitized;
    link.textContent = raw;
    wrapper.appendChild(link);

    if (navigator.clipboard && navigator.clipboard.writeText) {
        const copyBtn = el("button", "copy-btn", "Copy");
        copyBtn.type = "button";
        copyBtn.addEventListener("click", async () => {
            try {
                await navigator.clipboard.writeText(raw);
                showToast("Copied " + raw, "info");
            } catch (_) {
                showToast("Unable to copy phone number.", "error");
            }
        });
        wrapper.appendChild(copyBtn);
    }

    return wrapper;
}

function createFieldRow(label, valueOrNode) {
    const p = document.createElement("p");
    const strong = document.createElement("strong");
    strong.textContent = label + ": ";
    p.appendChild(strong);
    if (valueOrNode instanceof Node) {
        p.appendChild(valueOrNode);
    } else {
        p.appendChild(document.createTextNode(valueOrNode ?? ""));
    }
    return p;
}

function escapeCsvCell(value) {
    let text = value === null || value === undefined ? "" : String(value);
    if (/^[=+\-@\t\r]/.test(text)) {
        text = "'" + text;
    }
    if (/[",\r\n]/.test(text)) {
        return '"' + text.replace(/"/g, '""') + '"';
    }
    return text;
}

function exportCsv(filename, headers, rows) {
    const lines = [
        headers.map(escapeCsvCell).join(","),
        ...rows.map(row => row.map(escapeCsvCell).join(","))
    ];
    const blob = new Blob([lines.join("\n")], { type: "text/csv;charset=utf-8;" });
    const url = URL.createObjectURL(blob);
    const link = document.createElement("a");
    link.href = url;
    link.download = filename;
    document.body.appendChild(link);
    link.click();
    link.remove();
    URL.revokeObjectURL(url);
}

async function apiRequest(path, options) {
    let response;
    try {
        response = await fetch(API_URL + path, options);
    } catch (_) {
        throw new Error(
            "Unable to reach the blood donation service right now. Please make sure the server is running and try again."
        );
    }

    if (!response.ok) {
        let detail = "Request could not be completed (status " + response.status + ").";
        try {
            const payload = await response.json();
            if (payload && (payload.message || payload.detail)) {
                detail = payload.message || payload.detail;
            }
        } catch (_) {
            // Fall back to status message when error body is not JSON.
        }
        throw new Error(detail);
    }

    if (response.status === 204) {
        return null;
    }

    const contentType = response.headers.get("content-type") || "";
    if (contentType.includes("application/json")) {
        return response.json();
    }
    return response.text();
}

async function checkApiStatusAndAlerts() {
    const badge = document.getElementById("apiStatus");

    try {
        await apiRequest("/api/health");
        if (badge) {
            badge.className = "api-status online";
            badge.replaceChildren(
                el("span", "status-dot"),
                document.createTextNode("Service Ready")
            );
        }
        await refreshUrgentBanner();
    } catch (_) {
        if (badge) {
            badge.className = "api-status offline";
            badge.replaceChildren(
                el("span", "status-dot"),
                document.createTextNode("Offline")
            );
        }
    }
}

async function refreshUrgentBanner() {
    const shell = document.querySelector(".app-shell");
    if (!shell) {
        return;
    }

    try {
        const data = await apiRequest("/api/dashboard");
        const urgentCount = Number(data.urgentOpenRequests || 0);
        let banner = document.getElementById("emergencyBanner");

        if (urgentCount <= 0) {
            if (banner) {
                banner.hidden = true;
            }
            return;
        }

        if (!banner) {
            banner = el("div", "emergency-banner");
            banner.id = "emergencyBanner";
            banner.setAttribute("role", "alert");
            shell.prepend(banner);
        }

        banner.hidden = false;
        const label = urgentCount === 1
            ? "Urgent Need: 1 patient currently needs blood right away."
            : "Urgent Need: " + urgentCount + " patients currently need blood right away.";
        const cta = el("a", "", "See Urgent Needs →");
        cta.href = "request.html";

        banner.replaceChildren(el("span", "", label), cta);
    } catch (_) {
        // Non-critical status banner; ignore transient failures.
    }
}

function renderSharedFooter() {
    if (document.getElementById("siteFooter")) {
        return;
    }

    const footer = el("footer", "site-footer");
    footer.id = "siteFooter";

    const inner = el("div", "footer-inner");

    const brandCol = el("div", "footer-col");
    brandCol.appendChild(el("h3", "", "Blood Donation Network"));
    brandCol.appendChild(
        el(
            "p",
            "",
            "Free community platform helping families and hospitals connect quickly with safe, compatible blood donors."
        )
    );

    const portalCol = el("div", "footer-col");
    portalCol.appendChild(el("h3", "", "For Visitors"));
    const portalLinks = el("div", "footer-links");
    [
        ["Home & Blood Guide", "index.html"],
        ["Donate Blood", "donor.html"],
        ["Find a Donor", "donors.html"]
    ].forEach(([label, href]) => {
        const a = el("a", "", label);
        a.href = href;
        portalLinks.appendChild(a);
    });
    portalCol.appendChild(portalLinks);

    const opsCol = el("div", "footer-col");
    opsCol.appendChild(el("h3", "", "For Hospitals & Staff"));
    const opsLinks = el("div", "footer-links");
    [
        ["Need Blood / Requests", "request.html"],
        ["Blood Stock", "inventory.html"],
        ["Network Overview", "dashboard.html"]
    ].forEach(([label, href]) => {
        const a = el("a", "", label);
        a.href = href;
        opsLinks.appendChild(a);
    });
    opsCol.appendChild(opsLinks);

    const clinicalCol = el("div", "footer-col");
    clinicalCol.appendChild(el("h3", "", "Donor Safety First"));
    clinicalCol.appendChild(
        el(
            "p",
            "",
            "Standard 56-day rest period between whole-blood donations. Hospitals always perform a quick lab safety check before transfusion."
        )
    );

    inner.appendChild(brandCol);
    inner.appendChild(portalCol);
    inner.appendChild(opsCol);
    inner.appendChild(clinicalCol);

    const bottom = el("div", "footer-bottom");
    bottom.appendChild(el("span", "", "Blood Donation Network • Built for Everyday Donors & Patients"));
    bottom.appendChild(el("span", "", "Accessible text & contrast controls available in the top bar"));

    footer.appendChild(inner);
    footer.appendChild(bottom);
    document.body.appendChild(footer);
}

function buildDonorActionButtons(donor, opts) {
    const actions = [];

    if (opts.onDispatch) {
        const dispatchBtn = el("button", "btn btn-sm btn-primary", "Contact & Assign");
        dispatchBtn.type = "button";
        dispatchBtn.addEventListener("click", () => opts.onDispatch(donor, dispatchBtn));
        actions.push(dispatchBtn);
    }

    if (opts.onToggleAvailability) {
        const toggleBtn = el(
            "button",
            "btn btn-sm " + (donor.available ? "btn-outline" : "btn-success-outline"),
            donor.available ? "Set as Away" : "Set Available"
        );
        toggleBtn.type = "button";
        toggleBtn.addEventListener("click", () => opts.onToggleAvailability(donor, toggleBtn));
        actions.push(toggleBtn);
    }

    if (opts.onRecordDonation) {
        const donateBtn = el("button", "btn btn-sm btn-outline", "Record Donation");
        donateBtn.type = "button";
        donateBtn.addEventListener("click", () => opts.onRecordDonation(donor, donateBtn));
        actions.push(donateBtn);
    }

    if (opts.onEdit) {
        const editBtn = el("button", "btn btn-sm btn-outline", "Edit Details");
        editBtn.type = "button";
        editBtn.addEventListener("click", () => opts.onEdit(donor));
        actions.push(editBtn);
    }

    if (opts.onDelete) {
        const deleteBtn = el("button", "btn btn-sm btn-danger-outline", "Remove");
        deleteBtn.type = "button";
        deleteBtn.addEventListener("click", () => opts.onDelete(donor, deleteBtn));
        actions.push(deleteBtn);
    }

    return actions;
}

function createDonorCard(donor, options) {
    const opts = options || {};
    const card = el("article", "donor-card");

    const header = el("div", "card-header");
    const titleGroup = el("div", "card-title-group");
    titleGroup.appendChild(el("h3", "", donor.name ?? ""));

    const badges = el("div", "card-badges");
    badges.appendChild(
        createBadge(
            donor.available ? "Available" : "Away",
            donor.available ? "success" : "muted"
        )
    );

    const eligible = donor.eligibleToDonate !== false && Number(donor.daysUntilEligible || 0) === 0;
    if (eligible) {
        badges.appendChild(createBadge("Ready to Donate", "info"));
    } else {
        badges.appendChild(createBadge("Rest Period: " + donor.daysUntilEligible + "d left", "warning"));
    }

    if (opts.matchCity && donor.city &&
            donor.city.trim().toLowerCase() === opts.matchCity.trim().toLowerCase()) {
        badges.appendChild(createBadge("Nearby (Same City)", "info"));
    }

    if (opts.matchBloodGroup && donor.bloodGroup) {
        const isExact = donor.bloodGroup.trim().toUpperCase() === opts.matchBloodGroup.trim().toUpperCase();
        badges.appendChild(createBadge(isExact ? "Exact Blood Type" : "Safe Match", isExact ? "success" : "warning"));
    }

    titleGroup.appendChild(badges);
    header.appendChild(titleGroup);
    header.appendChild(el("span", "blood-badge", donor.bloodGroup ?? ""));
    card.appendChild(header);

    const meta = el("div", "card-meta");
    meta.appendChild(createFieldRow("City", donor.city ?? ""));
    meta.appendChild(createFieldRow("Phone", createPhoneWithCopy(donor.phone)));

    const donationCount = Number(donor.donationCount || 0);
    const historyText = donor.lastDonationDate
        ? donationCount + " logged (last: " + donor.lastDonationDate + ")"
        : donationCount + " logged";
    meta.appendChild(createFieldRow("Donations", historyText));
    card.appendChild(meta);

    const buttons = buildDonorActionButtons(donor, opts);
    if (buttons.length > 0) {
        const actions = el("div", "card-actions");
        buttons.forEach(btn => actions.appendChild(btn));
        card.appendChild(actions);
    }

    return card;
}

function renderDonorTable(container, donors, emptyMessage, options) {
    const opts = options || {};
    if (!Array.isArray(donors) || donors.length === 0) {
        container.replaceChildren(el("div", "empty-state", emptyMessage));
        return;
    }

    const wrap = el("div", "table-wrap");
    const table = el("table", "data-table");

    const thead = document.createElement("thead");
    const headRow = document.createElement("tr");
    ["Donor", "Blood", "City", "Phone", "Readiness", "Donations", "Actions"].forEach(col => {
        headRow.appendChild(el("th", "", col));
    });
    thead.appendChild(headRow);
    table.appendChild(thead);

    const tbody = document.createElement("tbody");
    donors.forEach(donor => {
        const tr = document.createElement("tr");
        tr.appendChild(el("td", "", donor.name ?? ""));

        const bloodTd = document.createElement("td");
        bloodTd.appendChild(el("span", "blood-badge", donor.bloodGroup ?? ""));
        tr.appendChild(bloodTd);

        tr.appendChild(el("td", "", donor.city ?? ""));

        const phoneTd = document.createElement("td");
        phoneTd.appendChild(createPhoneWithCopy(donor.phone));
        tr.appendChild(phoneTd);

        const readyTd = document.createElement("td");
        const badgeStack = el("div", "card-badges");
        readyTd.appendChild(
            createBadge(donor.available ? "Available" : "Away", donor.available ? "success" : "muted")
        );
        const eligible = donor.eligibleToDonate !== false && Number(donor.daysUntilEligible || 0) === 0;
        badgeStack.appendChild(
            eligible
                ? createBadge("Ready", "info")
                : createBadge("Rest: " + donor.daysUntilEligible + "d", "warning")
        );
        readyTd.appendChild(badgeStack);
        tr.appendChild(readyTd);

        const donationTd = document.createElement("td");
        const count = Number(donor.donationCount || 0);
        donationTd.textContent = donor.lastDonationDate
            ? count + " (" + donor.lastDonationDate + ")"
            : String(count);
        tr.appendChild(donationTd);

        const actionsTd = document.createElement("td");
        const actionRow = el("div", "inline-actions");
        buildDonorActionButtons(donor, opts).forEach(btn => actionRow.appendChild(btn));
        actionsTd.appendChild(actionRow);
        tr.appendChild(actionsTd);

        tbody.appendChild(tr);
    });

    table.appendChild(tbody);
    wrap.appendChild(table);
    container.replaceChildren(wrap);
}

function renderDonorCards(container, donors, emptyMessage, headingText, options) {
    const nodes = [];

    if (headingText) {
        nodes.push(el("h2", "", headingText));
    }

    if (!Array.isArray(donors) || donors.length === 0) {
        nodes.push(el("div", "empty-state", emptyMessage));
    } else if (options && options.viewMode === "table") {
        const wrap = el("div");
        renderDonorTable(wrap, donors, emptyMessage, options);
        nodes.push(wrap.firstChild);
    } else {
        const grid = el("div", "cards-grid");
        donors.forEach(donor => grid.appendChild(createDonorCard(donor, options)));
        nodes.push(grid);
    }

    container.replaceChildren(...nodes);
}

function urgencyBadgeVariant(urgency) {
    if (urgency === "HIGH") {
        return "danger";
    }
    if (urgency === "MEDIUM") {
        return "warning";
    }
    return "muted";
}

function statusBadgeVariant(status) {
    if (status === "FULFILLED") {
        return "success";
    }
    if (status === "CANCELLED") {
        return "muted";
    }
    return "info";
}

function urgencyLabel(urgency) {
    if (urgency === "HIGH") {
        return "Urgent";
    }
    if (urgency === "MEDIUM") {
        return "Moderate";
    }
    return "Standard";
}

function requestStatusLabel(status) {
    if (status === "FULFILLED") {
        return "Fulfilled";
    }
    if (status === "CANCELLED") {
        return "Cancelled";
    }
    return "Needs Blood";
}

function createRequestCard(req, options) {
    const opts = options || {};
    const status = (req.status || "OPEN").toUpperCase();
    const urgency = (req.urgency || "LOW").toUpperCase();
    const unitsNeeded = Math.max(1, Number(req.unitsNeeded || 1));
    const unitsFulfilled = Math.max(0, Number(req.unitsFulfilled || 0));
    const pct = Math.min(100, Math.round((unitsFulfilled / unitsNeeded) * 100));

    const card = el(
        "article",
        "request-card urgency-" + urgency.toLowerCase() + (status === "FULFILLED" ? " status-fulfilled" : "")
    );

    const header = el("div", "card-header");
    const titleGroup = el("div", "card-title-group");
    titleGroup.appendChild(el("h3", "", req.patientName ?? ""));

    const badges = el("div", "card-badges");
    badges.appendChild(createBadge(urgencyLabel(urgency), urgencyBadgeVariant(urgency)));
    badges.appendChild(createBadge(requestStatusLabel(status), statusBadgeVariant(status)));
    titleGroup.appendChild(badges);

    header.appendChild(titleGroup);
    header.appendChild(el("span", "blood-badge", req.bloodGroup ?? ""));
    card.appendChild(header);

    const meta = el("div", "card-meta");
    meta.appendChild(createFieldRow("Hospital", req.hospital ?? ""));
    meta.appendChild(createFieldRow("City", req.city ?? ""));
    if (req.contactPhone) {
        meta.appendChild(createFieldRow("Contact", createPhoneWithCopy(req.contactPhone)));
    }
    card.appendChild(meta);

    const progressWrap = el("div", "progress-wrap");
    const progressHeader = el("div", "progress-header");
    progressHeader.appendChild(el("span", "", "Units Collected"));
    progressHeader.appendChild(el("span", "", unitsFulfilled + " / " + unitsNeeded + " (" + pct + "%)"));
    const progressTrack = el("div", "progress-track");
    const progressFill = el("div", "progress-fill" + (unitsFulfilled >= unitsNeeded ? " complete" : ""));
    progressFill.style.width = pct + "%";
    progressTrack.appendChild(progressFill);
    progressWrap.appendChild(progressHeader);
    progressWrap.appendChild(progressTrack);
    card.appendChild(progressWrap);

    if (req.notes) {
        card.appendChild(el("div", "notes-box", req.notes));
    }

    if (opts.onFindMatches || opts.onFulfillUnit || opts.onUseBankUnit || opts.onUpdateStatus || opts.onDelete) {
        const actions = el("div", "card-actions");

        if (opts.onFindMatches) {
            const matchBtn = el("button", "btn btn-sm btn-outline", "Find Donors");
            matchBtn.type = "button";
            matchBtn.addEventListener("click", () => opts.onFindMatches(req, matchBtn));
            actions.appendChild(matchBtn);
        }

        if (opts.onFulfillUnit && status === "OPEN" && unitsFulfilled < unitsNeeded) {
            const unitBtn = el("button", "btn btn-sm btn-success-outline", "+1 Unit Received");
            unitBtn.type = "button";
            unitBtn.addEventListener("click", () => opts.onFulfillUnit(req, unitBtn));
            actions.appendChild(unitBtn);
        }

        if (opts.onUseBankUnit && status === "OPEN" && unitsFulfilled < unitsNeeded) {
            const bankBtn = el("button", "btn btn-sm btn-outline", "Use Blood Stock");
            bankBtn.type = "button";
            bankBtn.addEventListener("click", () => opts.onUseBankUnit(req, bankBtn));
            actions.appendChild(bankBtn);
        }

        if (opts.onUpdateStatus) {
            if (status === "OPEN") {
                const fulfillBtn = el("button", "btn btn-sm btn-outline", "Mark Fulfilled");
                fulfillBtn.type = "button";
                fulfillBtn.addEventListener("click", () => opts.onUpdateStatus(req, "FULFILLED", fulfillBtn));
                actions.appendChild(fulfillBtn);

                const cancelBtn = el("button", "btn btn-sm btn-outline", "Cancel");
                cancelBtn.type = "button";
                cancelBtn.addEventListener("click", () => opts.onUpdateStatus(req, "CANCELLED", cancelBtn));
                actions.appendChild(cancelBtn);
            } else {
                const reopenBtn = el("button", "btn btn-sm btn-outline", "Reopen");
                reopenBtn.type = "button";
                reopenBtn.addEventListener("click", () => opts.onUpdateStatus(req, "OPEN", reopenBtn));
                actions.appendChild(reopenBtn);
            }
        }

        if (opts.onDelete) {
            const deleteBtn = el("button", "btn btn-sm btn-danger-outline", "Delete");
            deleteBtn.type = "button";
            deleteBtn.addEventListener("click", () => opts.onDelete(req, deleteBtn));
            actions.appendChild(deleteBtn);
        }

        card.appendChild(actions);
    }

    return card;
}

function renderRequestCards(container, requests, emptyMessage, options) {
    if (!Array.isArray(requests) || requests.length === 0) {
        container.replaceChildren(el("div", "empty-state", emptyMessage));
        return;
    }
    const grid = el("div", "cards-grid");
    requests.forEach(req => grid.appendChild(createRequestCard(req, options)));
    container.replaceChildren(grid);
}

function dispatchBadgeVariant(status) {
    if (status === "COMPLETED") {
        return "success";
    }
    if (status === "CONFIRMED") {
        return "info";
    }
    if (status === "DECLINED") {
        return "danger";
    }
    return "warning";
}

function createDispatchTimeline(status) {
    const row = el("div", "timeline-steps");
    if (status === "DECLINED") {
        row.appendChild(el("span", "step-chip done", "Reached Out"));
        row.appendChild(el("span", "step-chip declined", "Unable to Donate"));
        return row;
    }

    const stages = ["CONTACTED", "CONFIRMED", "COMPLETED"];
    const labels = ["Reached Out", "Confirmed", "Donated"];
    const currentIdx = stages.indexOf(status);

    stages.forEach((stage, idx) => {
        let cls = "step-chip";
        if (idx < currentIdx || status === "COMPLETED") {
            cls += " done";
        } else if (idx === currentIdx) {
            cls += " current";
        }
        row.appendChild(el("span", cls, labels[idx]));
    });
    return row;
}

function dispatchStatusLabel(status) {
    if (status === "COMPLETED") {
        return "Donated";
    }
    if (status === "CONFIRMED") {
        return "Confirmed";
    }
    if (status === "DECLINED") {
        return "Unable to Donate";
    }
    return "Reached Out";
}

function createDispatchCard(log, options) {
    const opts = options || {};
    const status = (log.status || "CONTACTED").toUpperCase();

    const card = el("article", "request-card");
    const header = el("div", "card-header");
    const titleGroup = el("div", "card-title-group");
    titleGroup.appendChild(el("h3", "", (log.donorName || "Donor") + " → " + (log.patientName || "Patient")));

    const badges = el("div", "card-badges");
    badges.appendChild(createBadge(dispatchStatusLabel(status), dispatchBadgeVariant(status)));
    if (log.requestedBloodGroup) {
        badges.appendChild(createBadge("For " + log.requestedBloodGroup, "muted"));
    }
    titleGroup.appendChild(badges);

    header.appendChild(titleGroup);
    header.appendChild(el("span", "blood-badge", log.donorBloodGroup ?? ""));
    card.appendChild(header);

    const meta = el("div", "card-meta");
    meta.appendChild(createFieldRow("Hospital", log.hospital ?? ""));
    if (log.donorPhone) {
        meta.appendChild(createFieldRow("Donor Phone", createPhoneWithCopy(log.donorPhone)));
    }
    card.appendChild(meta);
    card.appendChild(createDispatchTimeline(status));

    if (opts.onUpdateStatus || opts.onDelete) {
        const actions = el("div", "card-actions");

        if (opts.onUpdateStatus) {
            if (status === "CONTACTED") {
                const confirmBtn = el("button", "btn btn-sm btn-outline", "Confirm");
                confirmBtn.type = "button";
                confirmBtn.addEventListener("click", () => opts.onUpdateStatus(log, "CONFIRMED", confirmBtn));
                actions.appendChild(confirmBtn);
            }
            if (status === "CONTACTED" || status === "CONFIRMED") {
                const completeBtn = el("button", "btn btn-sm btn-success-outline", "Complete Donation");
                completeBtn.type = "button";
                completeBtn.addEventListener("click", () => opts.onUpdateStatus(log, "COMPLETED", completeBtn));
                actions.appendChild(completeBtn);

                const declineBtn = el("button", "btn btn-sm btn-outline", "Decline");
                declineBtn.type = "button";
                declineBtn.addEventListener("click", () => opts.onUpdateStatus(log, "DECLINED", declineBtn));
                actions.appendChild(declineBtn);
            }
        }

        if (opts.onDelete) {
            const deleteBtn = el("button", "btn btn-sm btn-danger-outline", "Delete");
            deleteBtn.type = "button";
            deleteBtn.addEventListener("click", () => opts.onDelete(log, deleteBtn));
            actions.appendChild(deleteBtn);
        }

        if (actions.childElementCount > 0) {
            card.appendChild(actions);
        }
    }

    return card;
}

function renderDispatchCards(container, dispatches, emptyMessage, options) {
    if (!Array.isArray(dispatches) || dispatches.length === 0) {
        container.replaceChildren(el("div", "empty-state", emptyMessage));
        return;
    }
    const grid = el("div", "cards-grid");
    dispatches.forEach(item => grid.appendChild(createDispatchCard(item, options)));
    container.replaceChildren(grid);
}

const donorForm = document.getElementById("donorForm");
const message = document.getElementById("message");

if (donorForm && message) {
    const lastDonationInput = document.getElementById("lastDonationDate");
    if (lastDonationInput) {
        lastDonationInput.max = new Date().toISOString().split("T")[0];
    }

    donorForm.addEventListener("submit", async function (event) {
        event.preventDefault();

        message.textContent = "Registering donor...";
        message.className = "alert info";

        const availableInput = document.getElementById("available");
        const donor = {
            name: document.getElementById("name").value.trim(),
            bloodGroup: document.getElementById("bloodGroup").value.trim().toUpperCase(),
            phone: document.getElementById("phone").value.trim(),
            city: document.getElementById("city").value.trim(),
            available: availableInput ? availableInput.checked : true
        };

        if (lastDonationInput && lastDonationInput.value) {
            donor.lastDonationDate = lastDonationInput.value;
        }

        try {
            const saved = await apiRequest("/api/donors", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify(donor)
            });

            const link = el("a", "phone-link", "See your profile in Find a Donor →");
            link.href = "donors.html?bloodGroup=" + encodeURIComponent(saved.bloodGroup);

            message.className = "alert success";
            message.replaceChildren(
                document.createTextNode("Thank you for registering! "),
                link
            );

            showToast("Thank you, " + saved.name + "! You are registered.", "success");
            donorForm.reset();
            if (availableInput) {
                availableInput.checked = true;
            }
        } catch (error) {
            console.error("Donor registration error:", error);
            message.textContent = error.message || "Unable to register donor. Please check the backend.";
            message.className = "alert error";
        }
    });
}

document.addEventListener("keydown", event => {
    if ((event.metaKey || event.ctrlKey) && event.key.toLowerCase() === "k") {
        event.preventDefault();
        openCommandPalette();
    } else if (event.key === "Escape") {
        const cmdBackdrop = document.getElementById("cmdPaletteBackdrop");
        if (cmdBackdrop && !cmdBackdrop.hidden) {
            cmdBackdrop.hidden = true;
        }
    }
});

renderSkipLink();
renderSiteHeader();
renderSharedFooter();
checkApiStatusAndAlerts();
