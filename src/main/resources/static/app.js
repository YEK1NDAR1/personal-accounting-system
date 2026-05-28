const state = {
    userId: localStorage.getItem("accountBookUserId"),
    username: localStorage.getItem("accountBookUsername"),
    nickname: localStorage.getItem("accountBookNickname"),
    categories: [],
    bills: [],
    editingCategoryId: null,
    editingBillId: null
};

const $ = (selector) => document.querySelector(selector);
const $$ = (selector) => Array.from(document.querySelectorAll(selector));

const typeText = {
    income: "收入",
    expense: "支出"
};

function showToast(message, success = true) {
    const toast = $("#toast");
    toast.textContent = message;
    toast.style.background = success ? "#1f2933" : "#b42318";
    toast.classList.add("show");
    clearTimeout(showToast.timer);
    showToast.timer = setTimeout(() => toast.classList.remove("show"), 2600);
}

async function api(path, options = {}) {
    const headers = {
        ...(options.headers || {})
    };

    if (options.body && !headers["Content-Type"]) {
        headers["Content-Type"] = "application/json; charset=utf-8";
    }

    if (state.userId) {
        headers["X-User-Id"] = state.userId;
    }

    const response = await fetch(path, {
        ...options,
        headers
    });
    const payload = await response.json();
    if (payload.code !== 200) {
        throw new Error(payload.message || "请求失败");
    }
    return payload.data;
}

function updateLoginStatus() {
    const loggedIn = Boolean(state.userId);
    $("#loginDot").classList.toggle("active", loggedIn);
    $("#loginTitle").textContent = loggedIn ? `已登录：${state.nickname || state.username}` : "未登录";
    $("#loginText").textContent = loggedIn ? `用户 ID：${state.userId}` : "登录后可管理分类和账单";
}

function saveLogin(user) {
    state.userId = String(user.userId);
    state.username = user.username;
    state.nickname = user.nickname || user.username;
    localStorage.setItem("accountBookUserId", state.userId);
    localStorage.setItem("accountBookUsername", state.username);
    localStorage.setItem("accountBookNickname", state.nickname);
    updateLoginStatus();
}

function clearLogin() {
    state.userId = null;
    state.username = null;
    state.nickname = null;
    localStorage.removeItem("accountBookUserId");
    localStorage.removeItem("accountBookUsername");
    localStorage.removeItem("accountBookNickname");
    updateLoginStatus();
}

function getFormData(form) {
    return Object.fromEntries(new FormData(form).entries());
}

function formatMoney(value) {
    return Number(value || 0).toFixed(2);
}

function formatTime(value) {
    if (!value) {
        return "";
    }
    return value.replace("T", " ").slice(0, 19);
}

function nowForInput() {
    const date = new Date();
    date.setMinutes(date.getMinutes() - date.getTimezoneOffset());
    return date.toISOString().slice(0, 16);
}

function toBodyTime(value) {
    return value && value.length === 16 ? `${value}:00` : value;
}

function toQueryTime(value) {
    return value ? toBodyTime(value).replace("T", " ") : "";
}

function renderTypeTag(type) {
    return `<span class="tag ${type}">${typeText[type] || type}</span>`;
}

function categoryName(id) {
    const category = state.categories.find((item) => String(item.id) === String(id));
    return category ? category.name : `分类 ${id}`;
}

function requireLogin() {
    if (!state.userId) {
        showToast("请先登录", false);
        return false;
    }
    return true;
}

async function loadCategories() {
    if (!state.userId) {
        renderCategories([]);
        updateCategorySelects();
        return;
    }

    const type = $("#categoryFilter").value;
    const params = new URLSearchParams();
    if (type) {
        params.set("type", type);
    }
    state.categories = await api(`/categories${params.toString() ? `?${params}` : ""}`);
    renderCategories(state.categories);
    updateCategorySelects();
}

function renderCategories(categories) {
    const tbody = $("#categoryTable");
    if (!categories.length) {
        tbody.innerHTML = `<tr><td class="empty" colspan="5">暂无分类</td></tr>`;
        return;
    }

    tbody.innerHTML = categories.map((item) => `
        <tr>
            <td>${item.id}</td>
            <td>${item.name}</td>
            <td>${renderTypeTag(item.type)}</td>
            <td>${formatTime(item.createTime)}</td>
            <td>
                <div class="table-actions">
                    <button class="ghost-btn" type="button" data-edit-category="${item.id}">编辑</button>
                    <button class="danger-btn" type="button" data-delete-category="${item.id}">删除</button>
                </div>
            </td>
        </tr>
    `).join("");
}

function updateCategorySelects() {
    const billType = $("#billForm select[name='type']").value;
    const billCategorySelect = $("#billForm select[name='categoryId']");
    const queryCategorySelect = $("#billQueryForm select[name='categoryId']");
    const allOptions = state.categories
        .map((item) => `<option value="${item.id}">${item.name}（${typeText[item.type]}）</option>`)
        .join("");
    const typedOptions = state.categories
        .filter((item) => item.type === billType)
        .map((item) => `<option value="${item.id}">${item.name}</option>`)
        .join("");

    billCategorySelect.innerHTML = typedOptions || `<option value="">暂无可用分类</option>`;
    queryCategorySelect.innerHTML = `<option value="">全部分类</option>${allOptions}`;
}

function resetCategoryForm() {
    state.editingCategoryId = null;
    $("#categoryForm").reset();
    $("#categorySubmitBtn").textContent = "新增分类";
    $("#categoryCancelBtn").classList.add("hidden");
}

async function loadBills() {
    if (!state.userId) {
        renderBills([]);
        return;
    }

    const formData = getFormData($("#billQueryForm"));
    const params = new URLSearchParams({
        pageNum: "1",
        pageSize: "20"
    });
    Object.entries(formData).forEach(([key, value]) => {
        if (!value) {
            return;
        }
        if (key === "startTime" || key === "endTime") {
            params.set(key, toQueryTime(value));
        } else {
            params.set(key, value);
        }
    });

    const page = await api(`/bills?${params}`);
    state.bills = page.records || [];
    renderBills(state.bills);
}

function renderBills(bills) {
    const tbody = $("#billTable");
    if (!bills.length) {
        tbody.innerHTML = `<tr><td class="empty" colspan="7">暂无账单</td></tr>`;
        return;
    }

    tbody.innerHTML = bills.map((item) => `
        <tr>
            <td>${item.id}</td>
            <td>${formatMoney(item.amount)}</td>
            <td>${renderTypeTag(item.type)}</td>
            <td>${categoryName(item.categoryId)}</td>
            <td>${item.remark || ""}</td>
            <td>${formatTime(item.billTime)}</td>
            <td>
                <div class="table-actions">
                    <button class="ghost-btn" type="button" data-edit-bill="${item.id}">编辑</button>
                    <button class="danger-btn" type="button" data-delete-bill="${item.id}">删除</button>
                </div>
            </td>
        </tr>
    `).join("");
}

function resetBillForm() {
    state.editingBillId = null;
    $("#billForm").reset();
    $("#billForm input[name='billTime']").value = nowForInput();
    $("#billSubmitBtn").textContent = "新增账单";
    $("#billCancelBtn").classList.add("hidden");
    updateCategorySelects();
}

async function loadStatistics() {
    if (!requireLogin()) {
        return;
    }

    const data = getFormData($("#statisticsForm"));
    const params = new URLSearchParams({
        year: data.year,
        month: data.month
    });
    const monthly = await api(`/statistics/monthly?${params}`);
    const categoryStats = await api(`/statistics/category?${params}`);

    $("#incomeTotal").textContent = formatMoney(monthly.incomeTotal);
    $("#expenseTotal").textContent = formatMoney(monthly.expenseTotal);
    $("#balanceTotal").textContent = formatMoney(monthly.balance);
    renderCategoryStats(categoryStats);
}

function renderCategoryStats(items) {
    const container = $("#categoryStats");
    if (!items.length) {
        container.innerHTML = `<div class="empty">暂无支出统计</div>`;
        return;
    }

    const max = Math.max(...items.map((item) => Number(item.totalAmount || 0)), 1);
    container.innerHTML = items.map((item) => {
        const percent = Math.round((Number(item.totalAmount || 0) / max) * 100);
        return `
            <div class="stat-row">
                <strong>${item.categoryName}</strong>
                <div class="bar-track"><div class="bar-fill" style="width: ${percent}%"></div></div>
                <span>${formatMoney(item.totalAmount)}</span>
            </div>
        `;
    }).join("");
}

function bindEvents() {
    $$(".tab-btn").forEach((button) => {
        button.addEventListener("click", () => {
            $$(".tab-btn").forEach((item) => item.classList.remove("active"));
            $$(".panel").forEach((item) => item.classList.remove("active"));
            button.classList.add("active");
            $(`#${button.dataset.panel}`).classList.add("active");
        });
    });

    $("#registerForm").addEventListener("submit", async (event) => {
        event.preventDefault();
        try {
            const data = getFormData(event.currentTarget);
            await api("/users/register", {
                method: "POST",
                body: JSON.stringify(data)
            });
            showToast("注册成功");
            event.currentTarget.reset();
        } catch (error) {
            showToast(error.message, false);
        }
    });

    $("#loginForm").addEventListener("submit", async (event) => {
        event.preventDefault();
        try {
            const data = getFormData(event.currentTarget);
            const user = await api("/users/login", {
                method: "POST",
                body: JSON.stringify(data)
            });
            saveLogin(user);
            await loadCategories();
            await loadBills();
            showToast("登录成功");
        } catch (error) {
            showToast(error.message, false);
        }
    });

    $("#logoutBtn").addEventListener("click", () => {
        clearLogin();
        state.categories = [];
        state.bills = [];
        renderCategories([]);
        renderBills([]);
        updateCategorySelects();
        showToast("已退出登录");
    });

    $("#categoryForm").addEventListener("submit", async (event) => {
        event.preventDefault();
        if (!requireLogin()) {
            return;
        }
        try {
            const data = getFormData(event.currentTarget);
            const path = state.editingCategoryId ? `/categories/${state.editingCategoryId}` : "/categories";
            const method = state.editingCategoryId ? "PUT" : "POST";
            await api(path, {
                method,
                body: JSON.stringify(data)
            });
            resetCategoryForm();
            await loadCategories();
            showToast(method === "POST" ? "分类已新增" : "分类已更新");
        } catch (error) {
            showToast(error.message, false);
        }
    });

    $("#categoryCancelBtn").addEventListener("click", resetCategoryForm);
    $("#categoryFilter").addEventListener("change", () => loadCategories().catch((error) => showToast(error.message, false)));
    $("#refreshCategoriesBtn").addEventListener("click", () => loadCategories().catch((error) => showToast(error.message, false)));

    $("#categoryTable").addEventListener("click", async (event) => {
        const editId = event.target.dataset.editCategory;
        const deleteId = event.target.dataset.deleteCategory;
        if (editId) {
            const category = state.categories.find((item) => String(item.id) === editId);
            if (!category) {
                return;
            }
            state.editingCategoryId = editId;
            $("#categoryForm input[name='name']").value = category.name;
            $("#categoryForm select[name='type']").value = category.type;
            $("#categorySubmitBtn").textContent = "保存分类";
            $("#categoryCancelBtn").classList.remove("hidden");
        }
        if (deleteId && confirm("确定删除这个分类吗？")) {
            try {
                await api(`/categories/${deleteId}`, { method: "DELETE" });
                await loadCategories();
                await loadBills();
                showToast("分类已删除");
            } catch (error) {
                showToast(error.message, false);
            }
        }
    });

    $("#billForm select[name='type']").addEventListener("change", updateCategorySelects);

    $("#billForm").addEventListener("submit", async (event) => {
        event.preventDefault();
        if (!requireLogin()) {
            return;
        }
        try {
            const data = getFormData(event.currentTarget);
            data.amount = Number(data.amount);
            data.categoryId = Number(data.categoryId);
            data.billTime = toBodyTime(data.billTime);
            const path = state.editingBillId ? `/bills/${state.editingBillId}` : "/bills";
            const method = state.editingBillId ? "PUT" : "POST";
            await api(path, {
                method,
                body: JSON.stringify(data)
            });
            resetBillForm();
            await loadBills();
            await loadStatistics();
            showToast(method === "POST" ? "账单已新增" : "账单已更新");
        } catch (error) {
            showToast(error.message, false);
        }
    });

    $("#billCancelBtn").addEventListener("click", resetBillForm);
    $("#refreshBillsBtn").addEventListener("click", () => loadBills().catch((error) => showToast(error.message, false)));
    $("#billQueryForm").addEventListener("submit", (event) => {
        event.preventDefault();
        loadBills().catch((error) => showToast(error.message, false));
    });

    $("#billTable").addEventListener("click", async (event) => {
        const editId = event.target.dataset.editBill;
        const deleteId = event.target.dataset.deleteBill;
        if (editId) {
            const bill = state.bills.find((item) => String(item.id) === editId);
            if (!bill) {
                return;
            }
            state.editingBillId = editId;
            $("#billForm input[name='amount']").value = bill.amount;
            $("#billForm select[name='type']").value = bill.type;
            updateCategorySelects();
            $("#billForm select[name='categoryId']").value = bill.categoryId;
            $("#billForm input[name='billTime']").value = bill.billTime.slice(0, 16);
            $("#billForm input[name='remark']").value = bill.remark || "";
            $("#billSubmitBtn").textContent = "保存账单";
            $("#billCancelBtn").classList.remove("hidden");
        }
        if (deleteId && confirm("确定删除这条账单吗？")) {
            try {
                await api(`/bills/${deleteId}`, { method: "DELETE" });
                await loadBills();
                await loadStatistics();
                showToast("账单已删除");
            } catch (error) {
                showToast(error.message, false);
            }
        }
    });

    $("#statisticsForm").addEventListener("submit", (event) => {
        event.preventDefault();
        loadStatistics().catch((error) => showToast(error.message, false));
    });
}

function initMonthForm() {
    const now = new Date();
    $("#statisticsForm input[name='year']").value = now.getFullYear();
    $("#statisticsForm input[name='month']").value = now.getMonth() + 1;
}

async function init() {
    bindEvents();
    updateLoginStatus();
    resetBillForm();
    initMonthForm();
    try {
        if (state.userId) {
            await loadCategories();
            await loadBills();
            await loadStatistics();
        } else {
            renderCategories([]);
            renderBills([]);
            updateCategorySelects();
        }
    } catch (error) {
        showToast(error.message, false);
    }
}

init();
