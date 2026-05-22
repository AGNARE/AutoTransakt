const state = {
    token: localStorage.getItem("autotransact.token") || "",
    role: localStorage.getItem("autotransact.role") || "",
    fullName: localStorage.getItem("autotransact.fullName") || ""
};

const page = document.body.dataset.page || "login";
const isLoginPage = page === "login";

const sampleRegistry = {
    mpcRegistryId: "MPC-2026-04-03-DEMO-WEB",
    registryDate: "2026-04-03",
    transactions: [
        { externalTransactionId: "TX-WEB-1001", deviceCode: "POS-001", operDateTime: "2026-04-03T10:10:00+06:00", curr: "KGS", amnt: 3200.00, cardNumber: "4405631234567890" },
        { externalTransactionId: "TX-WEB-1002", deviceCode: "POS-002", operDateTime: "2026-04-03T12:40:00+06:00", curr: "USD", amnt: 38.50, cardNumber: "5169361234568888" },
        { externalTransactionId: "TX-WEB-1003", deviceCode: "POS-003", operDateTime: "2026-04-03T14:00:00+06:00", curr: "EUR", amnt: 24.80, cardNumber: "5203123412341234" }
    ]
};

const els = {
    toast: document.getElementById("toast"),
    loginForm: document.getElementById("loginForm"),
    logoutBtn: document.getElementById("logoutBtn"),
    sessionRole: document.getElementById("sessionRole"),
    sessionName: document.getElementById("sessionName"),
    todayTransactions: document.getElementById("todayTransactions"),
    failedTransactions: document.getElementById("failedTransactions"),
    lastRegistry: document.getElementById("lastRegistry"),
    currencyCards: document.getElementById("currencyCards"),
    fetchDate: document.getElementById("fetchDate"),
    registryJson: document.getElementById("registryJson"),
    registriesTable: document.getElementById("registriesTable"),
    transactionsTable: document.getElementById("transactionsTable"),
    postingsTable: document.getElementById("postingsTable"),
    reportDate: document.getElementById("reportDate"),
    reportFrom: document.getElementById("reportFrom"),
    reportTo: document.getElementById("reportTo"),
    reportSummary: document.getElementById("reportSummary"),
    devicesTable: document.getElementById("devicesTable"),
    accountsTable: document.getElementById("accountsTable"),
    auditTable: document.getElementById("auditTable"),
    accountsPanel: document.getElementById("accountsPanel"),
    auditPanel: document.getElementById("auditPanel"),
    bindingPanel: document.getElementById("bindingPanel"),
    bindingForm: document.getElementById("bindingForm")
};

function showToast(message, isError = false) {
    if (!els.toast) {
        return;
    }
    els.toast.textContent = message;
    els.toast.style.background = isError ? "#7e2632" : "#0f2a45";
    els.toast.classList.remove("hidden");
    clearTimeout(showToast.timer);
    showToast.timer = setTimeout(() => els.toast.classList.add("hidden"), 3500);
}

function setSession(token, role, fullName) {
    state.token = token;
    state.role = role;
    state.fullName = fullName;
    localStorage.setItem("autotransact.token", token);
    localStorage.setItem("autotransact.role", role);
    localStorage.setItem("autotransact.fullName", fullName);
}

function clearSession() {
    state.token = "";
    state.role = "";
    state.fullName = "";
    localStorage.removeItem("autotransact.token");
    localStorage.removeItem("autotransact.role");
    localStorage.removeItem("autotransact.fullName");
}

function renderUser() {
    if (els.sessionRole) {
        els.sessionRole.textContent = state.role || "ROLE";
    }
    if (els.sessionName) {
        els.sessionName.textContent = state.fullName || "Пользователь";
    }
    if (els.accountsPanel) {
        els.accountsPanel.classList.toggle("hidden", state.role !== "ADMIN");
    }
    if (els.auditPanel) {
        els.auditPanel.classList.toggle("hidden", state.role !== "ADMIN");
    }
    if (els.bindingPanel) {
        els.bindingPanel.classList.toggle("hidden", state.role !== "ADMIN");
    }

    const isViewer = state.role === "VIEWER";
    document.querySelectorAll(".restricted").forEach(el => {
        el.classList.toggle("hidden", isViewer);
    });
}

function redirectToLogin() {
    if (!isLoginPage) {
        window.location.replace("/login.html");
    }
}

function redirectToDashboard() {
    if (isLoginPage) {
        window.location.replace("/dashboard.html");
    }
}

function requireAuth() {
    if (!state.token) {
        redirectToLogin();
        return false;
    }
    return true;
}

function statusTag(value) {
    const normalized = (value || "").toUpperCase();
    const cls = normalized.includes("FAIL") || normalized.includes("ERROR")
        ? "danger"
        : normalized.includes("PENDING") || normalized.includes("PROCESS")
            ? "warning"
            : "success";
    return `<span class="tag ${cls}">${value ?? "-"}</span>`;
}

function fmt(value) {
    return value === null || value === undefined || value === "" ? "-" : value;
}

function renderEmptyState(target, colSpan, message) {
    if (!target) {
        return;
    }
    target.innerHTML = `<tr><td colspan="${colSpan}">${message}</td></tr>`;
}

function showSpinner() {
    let div = document.getElementById('global-spinner');
    if (!div) {
        div = document.createElement('div');
        div.id = 'global-spinner';
        div.style.cssText = 'position:fixed; top:0; left:0; width:100%; height:100%; background:rgba(0,0,0,0.5); z-index:9999; display:flex; justify-content:center; align-items:center; color:white; font-size:24px; font-family:sans-serif;';
        div.innerHTML = 'Загрузка...';
        document.body.appendChild(div);
    }
    div.style.display = 'flex';
}

function hideSpinner() {
    const div = document.getElementById('global-spinner');
    if (div) div.style.display = 'none';
}

async function api(path, options = {}) {
    showSpinner();
    try {
        const headers = { ...(options.headers || {}) };
        if (state.token) {
            headers.Authorization = `Bearer ${state.token}`;
        }
        let response = await fetch(path, { ...options, headers });

        if (response.status === 401 && !path.includes("/auth/refresh") && state.token) {
            try {
                const refreshResponse = await fetch("/api/v1/auth/refresh", { 
                    method: "POST", 
                    headers: { "Authorization": `Bearer ${state.token}` } 
                });
                if (refreshResponse.ok) {
                    const refreshResult = await refreshResponse.json();
                    setSession(refreshResult.token, refreshResult.role, state.fullName);
                    headers.Authorization = `Bearer ${state.token}`;
                    response = await fetch(path, { ...options, headers });
                }
            } catch (e) {
                // ignore and let it fail with 401 below
            }
        }

        if (response.status === 401 || response.status === 403) {
            clearSession();
            redirectToLogin();
            throw new Error("Доступ запрещён. Выполните вход заново.");
        }

        if (!response.ok) {
            let message = `HTTP ${response.status}`;
            try {
                const body = await response.json();
                message = body.error || body.message || message;
            } catch (_) {
                // ignore
            }
            throw new Error(message);
        }

        const contentType = response.headers.get("content-type") || "";
        if (contentType.includes("application/json")) {
            return response.json();
        }
        return response.blob();
    } finally {
        hideSpinner();
    }
}

async function login(event) {
    event.preventDefault();
    try {
        const payload = {
            login: document.getElementById("login").value.trim(),
            password: document.getElementById("password").value
        };
        const result = await api("/api/v1/auth/login", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload)
        });
        setSession(result.token, result.role, result.fullName);
        showToast("Вход выполнен");
        setTimeout(() => redirectToDashboard(), 250);
    } catch (error) {
        showToast(error.message, true);
    }
}

async function loadDashboard() {
    if (!els.todayTransactions) {
        return;
    }
    const data = await api("/api/v1/dashboard/overview");
    els.todayTransactions.textContent = data.todayTransactions ?? 0;
    els.failedTransactions.textContent = data.failedTransactions ?? 0;
    els.lastRegistry.textContent = data.lastRegistry
        ? `${data.lastRegistry.mpcRegistryId} · ${data.lastRegistry.status}`
        : "-";

    const cards = Object.entries(data.sumsByCurrency || {});
    els.currencyCards.innerHTML = cards.length
        ? cards.map(([currency, amount]) => `
            <article class="currency-card">
                <span>Валюта</span>
                <strong>${currency}</strong>
                <span>Сумма</span>
                <strong>${amount}</strong>
            </article>
        `).join("")
        : `<article class="currency-card"><span>Нет данных</span><strong>-</strong></article>`;
}

async function loadRegistries() {
    if (!els.registriesTable) {
        return;
    }
    const data = await api("/api/v1/registries");
    if (!data.length) {
        renderEmptyState(els.registriesTable, 6, "Реестры пока не загружались.");
        return;
    }
    els.registriesTable.innerHTML = data.map((item) => `
        <tr>
            <td>${item.mpcRegistryId}</td>
            <td>${item.registryDate}</td>
            <td>${statusTag(item.status)}</td>
            <td>${item.totalRecords}</td>
            <td>${fmt(item.receivedAt)}</td>
            <td>${fmt(item.processedAt)}</td>
        </tr>
    `).join("");
}

async function loadTransactions() {
    if (!els.transactionsTable) {
        return;
    }
    const params = new URLSearchParams();
    const deviceCode = document.getElementById("filterDeviceCode").value.trim();
    const currency = document.getElementById("filterCurrency").value;
    const status = document.getElementById("filterStatus").value;
    if (deviceCode) params.set("deviceCode", deviceCode);
    if (currency) params.set("currency", currency);
    if (status) params.set("status", status);
    const query = params.toString();

    const data = await api(`/api/v1/transactions${query ? `?${query}` : ""}`);
    if (!data.length) {
        renderEmptyState(els.transactionsTable, 8, "По текущему фильтру транзакции не найдены.");
        return;
    }
    els.transactionsTable.innerHTML = data.map((item) => `
        <tr>
            <td>${item.id}</td>
            <td>${item.deviceCode}</td>
            <td>${item.operDateTime}</td>
            <td>${item.currency}</td>
            <td>${item.amount}</td>
            <td>${fmt(item.amountKgs)}</td>
            <td>${item.cardNumberMasked}</td>
            <td>${statusTag(item.status)}</td>
        </tr>
    `).join("");
}

async function loadPostings() {
    if (!els.postingsTable) {
        return;
    }
    const data = await api("/api/v1/postings");
    if (!data.length) {
        renderEmptyState(els.postingsTable, 8, "Проводки ещё не сформированы.");
        return;
    }
    els.postingsTable.innerHTML = data.map((item) => `
        <tr>
            <td>${item.id}</td>
            <td>${item.deviceCode}</td>
            <td>${item.currency}</td>
            <td>${item.totalAmount}</td>
            <td>${item.totalAmountKgs}</td>
            <td>${item.txCount}</td>
            <td>${statusTag(item.status)}</td>
            <td>${fmt(item.externalReference)}</td>
        </tr>
    `).join("");
}

async function buildReport(download = null) {
    if (!els.reportSummary) {
        return;
    }

    const params = new URLSearchParams({ type: document.getElementById("reportType").value });
    if (els.reportDate.value) {
        params.set("date", els.reportDate.value);
    }
    if (els.reportFrom.value) {
        params.set("from", els.reportFrom.value);
    }
    if (els.reportTo.value) {
        params.set("to", els.reportTo.value);
    }

    if (download) {
        const blob = await api(`/api/v1/reports/export/${download}?${params.toString()}`);
        const url = URL.createObjectURL(blob);
        const link = document.createElement("a");
        link.href = url;
        link.download = `autotransact-report.${download}`;
        link.click();
        URL.revokeObjectURL(url);
        return;
    }

    const report = await api(`/api/v1/reports/summary?${params.toString()}`);
    const currencies = report.currencies.length
        ? report.currencies.map((item) => `
            <tr>
                <td>${item.currency}</td>
                <td>${item.transactionCount}</td>
                <td>${item.totalAmount}</td>
                <td>${item.rateToKgs}</td>
                <td>${item.totalAmountKgs}</td>
            </tr>
        `).join("")
        : `<tr><td colspan="5">Нет данных по валютам.</td></tr>`;

    const devices = report.devices.length
        ? report.devices.map((item) => `
            <tr>
                <td>${item.deviceCode}</td>
                <td>${item.currency}</td>
                <td>${item.totalAmount}</td>
                <td>${item.totalAmountKgs}</td>
            </tr>
        `).join("")
        : `<tr><td colspan="4">Нет данных по устройствам.</td></tr>`;

    els.reportSummary.innerHTML = `
        <div class="report-block">
            <strong>Период:</strong> ${report.dateFrom} - ${report.dateTo}<br>
            <strong>Сформировал:</strong> ${report.generatedBy}<br>
            <strong>Итоговая сумма в KGS:</strong> ${report.grandTotalKgs}
        </div>
        <div class="report-block table-wrap">
            <table>
                <thead>
                <tr>
                    <th>Валюта</th>
                    <th>Транзакции</th>
                    <th>Сумма</th>
                    <th>Курс</th>
                    <th>KGS</th>
                </tr>
                </thead>
                <tbody>${currencies}</tbody>
            </table>
        </div>
        <div class="report-block table-wrap">
            <table>
                <thead>
                <tr>
                    <th>Устройство</th>
                    <th>Валюта</th>
                    <th>Сумма</th>
                    <th>KGS</th>
                </tr>
                </thead>
                <tbody>${devices}</tbody>
            </table>
        </div>
    `;
}

async function loadDevices() {
    if (!els.devicesTable) {
        return;
    }
    const data = await api("/api/v1/reference/devices");
    if (!data.length) {
        renderEmptyState(els.devicesTable, 4, "Справочник устройств пуст.");
        return;
    }
    els.devicesTable.innerHTML = data.map((item) => `
        <tr>
            <td>${item.deviceCode}</td>
            <td>${item.merchantName}</td>
            <td>${fmt(item.location)}</td>
            <td>${statusTag(item.status)}</td>
        </tr>
    `).join("");
}

async function loadAccounts() {
    if (!els.accountsTable) {
        return;
    }
    if (state.role !== "ADMIN") {
        renderEmptyState(els.accountsTable, 5, "Банковские счета доступны только администратору.");
        return;
    }
    const data = await api("/api/v1/reference/accounts");
    if (!data.length) {
        renderEmptyState(els.accountsTable, 5, "Счета не найдены.");
        return;
    }
    els.accountsTable.innerHTML = data.map((item) => `
        <tr>
            <td>${item.accountNumber}</td>
            <td>${item.accountName}</td>
            <td>${item.currency}</td>
            <td>${item.accountType}</td>
            <td>${item.active ? "Да" : "Нет"}</td>
        </tr>
    `).join("");
}

async function loadAudit() {
    if (!els.auditTable) {
        return;
    }
    if (state.role !== "ADMIN") {
        renderEmptyState(els.auditTable, 5, "Журнал аудита доступен только администратору.");
        return;
    }
    const data = await api("/api/v1/audit");
    if (!data.length) {
        renderEmptyState(els.auditTable, 5, "Журнал аудита пуст.");
        return;
    }
    els.auditTable.innerHTML = data.map((item) => `
        <tr>
            <td>${item.eventTime}</td>
            <td>${item.eventType}</td>
            <td>${fmt(item.entityType)} ${fmt(item.entityId)}</td>
            <td>${item.description}</td>
            <td>${statusTag(item.result)}</td>
        </tr>
    `).join("");
}

async function importRegistryFromEditor() {
    const body = JSON.parse(els.registryJson.value);
    await api("/api/v1/registries/import", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(body)
    });
}

function bindCommonEvents() {
    if (els.logoutBtn) {
        els.logoutBtn.addEventListener("click", () => {
            clearSession();
            redirectToLogin();
        });
    }
}

function bindPageEvents() {
    if (page === "dashboard") {
        document.getElementById("refreshDashboardBtn")?.addEventListener("click", async () => {
            try {
                await loadDashboard();
                showToast("Сводка обновлена");
            } catch (error) {
                showToast(error.message, true);
            }
        });
    }

    if (page === "registries") {
        document.getElementById("loadSampleBtn")?.addEventListener("click", () => {
            els.registryJson.value = JSON.stringify(sampleRegistry, null, 2);
        });
        document.getElementById("fetchRegistryBtn")?.addEventListener("click", async () => {
            try {
                if (!els.fetchDate.value) {
                    throw new Error("Укажите дату реестра.");
                }
                await api(`/api/v1/registries/fetch?date=${els.fetchDate.value}`, { method: "POST" });
                showToast("Реестр получен и обработан");
                await loadRegistries();
            } catch (error) {
                showToast(error.message, true);
            }
        });
        document.getElementById("importRegistryBtn")?.addEventListener("click", async () => {
            try {
                await importRegistryFromEditor();
                showToast("Реестр импортирован");
                await loadRegistries();
            } catch (error) {
                showToast(error.message, true);
            }
        });
        document.getElementById("refreshRegistriesBtn")?.addEventListener("click", async () => {
            try {
                await loadRegistries();
                showToast("Список реестров обновлён");
            } catch (error) {
                showToast(error.message, true);
            }
        });
    }

    if (page === "operations") {
        document.getElementById("loadTransactionsBtn")?.addEventListener("click", async () => {
            try {
                await loadTransactions();
            } catch (error) {
                showToast(error.message, true);
            }
        });
        document.getElementById("loadPostingsBtn")?.addEventListener("click", async () => {
            try {
                await loadPostings();
            } catch (error) {
                showToast(error.message, true);
            }
        });
    }

    if (page === "reports") {
        document.getElementById("buildReportBtn")?.addEventListener("click", async () => {
            try {
                await buildReport();
                showToast("Отчёт сформирован");
            } catch (error) {
                showToast(error.message, true);
            }
        });
        document.getElementById("downloadCsvBtn")?.addEventListener("click", async () => {
            try {
                await buildReport("csv");
                showToast("CSV выгружен");
            } catch (error) {
                showToast(error.message, true);
            }
        });
        document.getElementById("downloadPdfBtn")?.addEventListener("click", async () => {
            try {
                await buildReport("pdf");
                showToast("PDF выгружен");
            } catch (error) {
                showToast(error.message, true);
            }
        });
    }

    if (page === "reference") {
        document.getElementById("loadDevicesBtn")?.addEventListener("click", async () => {
            try {
                await loadDevices();
            } catch (error) {
                showToast(error.message, true);
            }
        });
        document.getElementById("loadAccountsBtn")?.addEventListener("click", async () => {
            try {
                await loadAccounts();
            } catch (error) {
                showToast(error.message, true);
            }
        });
        document.getElementById("loadAuditBtn")?.addEventListener("click", async () => {
            try {
                await loadAudit();
            } catch (error) {
                showToast(error.message, true);
            }
        });
        els.bindingForm?.addEventListener("submit", async (e) => {
            e.preventDefault();
            try {
                const payload = {
                    deviceCode: document.getElementById("bindDeviceCode").value.trim(),
                    bankAccountNumber: document.getElementById("bindAccountNumber").value.trim(),
                    currency: document.getElementById("bindCurrency").value,
                    validFrom: document.getElementById("bindValidFrom").value
                };
                await api("/api/v1/reference/device-bindings", {
                    method: "POST",
                    headers: { "Content-Type": "application/json" },
                    body: JSON.stringify(payload)
                });
                showToast("Привязка сохранена");
                els.bindingForm.reset();
            } catch (error) {
                showToast(error.message, true);
            }
        });
    }
}

async function bootPage() {
    if (isLoginPage) {
        if (state.token) {
            redirectToDashboard();
            return;
        }
        els.loginForm?.addEventListener("submit", login);
        return;
    }

    if (!requireAuth()) {
        return;
    }

    renderUser();
    bindCommonEvents();
    bindPageEvents();

    if (els.fetchDate) {
        els.fetchDate.value = new Date().toISOString().slice(0, 10);
    }
    if (els.reportDate) {
        els.reportDate.value = new Date().toISOString().slice(0, 10);
    }
    if (els.reportFrom) {
        els.reportFrom.value = new Date(Date.now() - 7 * 86400000).toISOString().slice(0, 10);
    }
    if (els.reportTo) {
        els.reportTo.value = new Date().toISOString().slice(0, 10);
    }
    if (els.registryJson) {
        els.registryJson.value = JSON.stringify(sampleRegistry, null, 2);
    }

    try {
        if (page === "dashboard") {
            await loadDashboard();
        }
        if (page === "registries") {
            await loadRegistries();
        }
        if (page === "operations") {
            await Promise.all([loadTransactions(), loadPostings()]);
        }
        if (page === "reports") {
            await buildReport();
        }
        if (page === "reference") {
            await Promise.all([loadDevices(), loadAccounts(), loadAudit()]);
        }
    } catch (error) {
        showToast(error.message, true);
    }
}

bootPage();
