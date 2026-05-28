const state = {
    userId: localStorage.getItem("accountBookUserId"),
    username: localStorage.getItem("accountBookUsername"),
    nickname: localStorage.getItem("accountBookNickname"),
    token: localStorage.getItem("accountBookToken"),
    categories: [],
    bills: [],
    billPage: {
        current: 1,
        pages: 0,
        total: 0,
        size: 10
    },
    editingCategoryId: null,
    editingBillId: null
};

const $ = (selector) => document.querySelector(selector);
const $$ = (selector) => Array.from(document.querySelectorAll(selector));

const typeText = {
    income: "收入",
    expense: "支出"
};

const paymentText = {
    cash: "现金",
    wechat: "微信",
    alipay: "支付宝",
    bank_card: "银行卡"
};

const iconText = {
    tag: "标",
    wallet: "钱",
    utensils: "餐",
    car: "行",
    book: "学",
    card: "卡"
};

function showToast(message, success = true) {
    const toast = $("#toast");
    toast.textContent = message;
    toast.style.background = success ? "#1f2933" : "#b42318";
    toast.classList.add("show");
    clearTimeout(showToast.timer);
    showToast.timer = setTimeout(() => toast.classList.remove("show"), 2600);
}

function setLoading(loading) {
    document.body.classList.toggle("loading", loading);
}

async function api(path, options = {}) {
    const headers = {
        ...(options.headers || {})
    };

    if (options.body && !headers["Content-Type"]) {
        headers["Content-Type"] = "application/json; charset=utf-8";
    }

    if (state.token) {
        headers.Authorization = `Bearer ${state.token}`;
    } else if (state.userId) {
        headers["X-User-Id"] = state.userId;
    }

    const response = await fetch(path, {
        ...options,
        headers
    });
    const payload = await response.json();
    if (payload.code !== 200) {
        if (payload.code === 401) {
            clearLogin(false);
        }
        throw new Error(payload.message || "请求失败");
    }
    return payload.data;
}

function updateLoginStatus() {
    const loggedIn = Boolean(state.token || state.userId);
    $("#loginDot").classList.toggle("active", loggedIn);
    $("#loginTitle").textContent = loggedIn ? `已登录：${state.nickname || state.username}` : "未登录";
    $("#loginText").textContent = loggedIn ? `用户 ID：${state.userId}` : "登录后可管理分类和账单";
}

function saveLogin(user) {
    state.userId = String(user.userId);
    state.username = user.username;
    state.nickname = user.nickname || user.username;
    state.token = user.token;
    localStorage.setItem("accountBookUserId", state.userId);
    localStorage.setItem("accountBookUsername", state.username);
    localStorage.setItem("accountBookNickname", state.nickname);
    localStorage.setItem("accountBookToken", state.token);
    updateLoginStatus();
}

function clearLogin(showMessage = true) {
    state.userId = null;
    state.username = null;
    state.nickname = null;
    state.token = null;
    localStorage.removeItem("accountBookUserId");
    localStorage.removeItem("accountBookUsername");
    localStorage.removeItem("accountBookNickname");
    localStorage.removeItem("accountBookToken");
    updateLoginStatus();
    if (showMessage) {
        showToast("已退出登录");
    }
}

function getFormData(form) {
    return Object.fromEntries(new FormData(form).entries());
}

function escapeHtml(value) {
    return String(value ?? "")
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll("\"", "&quot;")
        .replaceAll("'", "&#039;");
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

function renderCategoryChip(item) {
    const color = item.color || "#146c63";
    return `
        <span class="category-chip" style="--chip-color: ${escapeHtml(color)}">
            <span>${iconText[item.icon] || "类"}</span>
            ${escapeHtml(item.name)}
        </span>
    `;
}

function requireLogin() {
    if (!state.token && !state.userId) {
        showToast("请先登录", false);
        return false;
    }
    return true;
}

async function loadCategories() {
    if (!state.token && !state.userId) {
        renderCategories([]);
        updateCategorySelects();
        return;
    }

    const type = $("#categoryFilter").value;
    const params = new URLSearchParams();
    if (type) {
        params.set("type", type);
    }
    if ($("#includeDisabled").checked) {
        params.set("includeDisabled", "true");
    }
    state.categories = await api(`/categories${params.toString() ? `?${params}` : ""}`);
    renderCategories(state.categories);
    updateCategorySelects();
}

function renderCategories(categories) {
    const tbody = $("#categoryTable");
    if (!categories.length) {
        tbody.innerHTML = `<tr><td class="empty" colspan="6">暂无分类</td></tr>`;
        return;
    }

    tbody.innerHTML = categories.map((item) => `
        <tr class="${item.enabled ? "" : "disabled-row"}">
            <td>${item.id}</td>
            <td>${renderCategoryChip(item)}</td>
            <td>${renderTypeTag(item.type)}</td>
            <td>
                <span class="color-dot" style="background:${escapeHtml(item.color || "#146c63")}"></span>
                排序 ${item.sortOrder ?? 0}
            </td>
            <td>${item.enabled ? "启用" : "已停用"}</td>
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
    const enabledCategories = state.categories.filter((item) => item.enabled !== false);
    const allOptions = enabledCategories
        .map((item) => `<option value="${item.id}">${escapeHtml(item.name)}（${typeText[item.type]}）</option>`)
        .join("");
    const typedOptions = enabledCategories
        .filter((item) => item.type === billType)
        .map((item) => `<option value="${item.id}">${escapeHtml(item.name)}</option>`)
        .join("");

    billCategorySelect.innerHTML = typedOptions || `<option value="">暂无可用分类</option>`;
    queryCategorySelect.innerHTML = `<option value="">全部分类</option>${allOptions}`;
}

function resetCategoryForm() {
    state.editingCategoryId = null;
    $("#categoryForm").reset();
    $("#categoryForm input[name='color']").value = "#146c63";
    $("#categoryForm input[name='sortOrder']").value = "0";
    $("#categorySubmitBtn").textContent = "新增分类";
    $("#categoryCancelBtn").classList.add("hidden");
}

async function loadBills(pageNum = state.billPage.current || 1) {
    if (!state.token && !state.userId) {
        renderBills([]);
        updatePager({ records: [], total: 0, current: 1, pages: 0, size: 10 });
        return;
    }

    const formData = getFormData($("#billQueryForm"));
    const params = new URLSearchParams({
        pageNum: String(pageNum),
        pageSize: formData.pageSize || "10"
    });
    Object.entries(formData).forEach(([key, value]) => {
        if (!value || key === "pageSize") {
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
    updatePager(page);
    renderBills(state.bills);
}

function updatePager(page) {
    state.billPage = {
        current: Number(page.current || 1),
        pages: Number(page.pages || 0),
        total: Number(page.total || 0),
        size: Number(page.size || 10)
    };
    $("#billPagerText").textContent = `第 ${state.billPage.current} / ${Math.max(state.billPage.pages, 1)} 页，共 ${state.billPage.total} 条`;
    $("#prevPageBtn").disabled = state.billPage.current <= 1;
    $("#nextPageBtn").disabled = state.billPage.pages === 0 || state.billPage.current >= state.billPage.pages;
    $("#selectAllBills").checked = false;
}

function renderBills(bills) {
    const tbody = $("#billTable");
    if (!bills.length) {
        tbody.innerHTML = `<tr><td class="empty" colspan="10">暂无账单</td></tr>`;
        return;
    }

    tbody.innerHTML = bills.map((item) => `
        <tr>
            <td><input class="bill-check" type="checkbox" value="${item.id}" aria-label="选择账单 ${item.id}"></td>
            <td>${item.id}</td>
            <td>${formatMoney(item.amount)}</td>
            <td>${renderTypeTag(item.type)}</td>
            <td>${renderCategoryChip({
                name: item.categoryName,
                icon: item.categoryIcon,
                color: item.categoryColor
            })}</td>
            <td>${paymentText[item.paymentMethod] || "未选择"}</td>
            <td>${escapeHtml(item.tags || "")}</td>
            <td>${escapeHtml(item.remark || "")}</td>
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
    const trendStats = await api("/statistics/trend?days=7");

    $("#incomeTotal").textContent = formatMoney(monthly.incomeTotal);
    $("#expenseTotal").textContent = formatMoney(monthly.expenseTotal);
    $("#balanceTotal").textContent = formatMoney(monthly.balance);
    renderCategoryStats(categoryStats);
    renderTrendChart(trendStats);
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
                <strong>${escapeHtml(item.categoryName)}</strong>
                <div class="bar-track"><div class="bar-fill" style="width: ${percent}%"></div></div>
                <span>${formatMoney(item.totalAmount)}</span>
            </div>
        `;
    }).join("");
}

function renderTrendChart(items) {
    const canvas = $("#trendChart");
    const ctx = canvas.getContext("2d");
    const width = canvas.width;
    const height = canvas.height;
    ctx.clearRect(0, 0, width, height);
    ctx.fillStyle = "#ffffff";
    ctx.fillRect(0, 0, width, height);

    const padding = 42;
    const chartWidth = width - padding * 2;
    const chartHeight = height - padding * 2;
    const max = Math.max(
        ...items.flatMap((item) => [Number(item.incomeTotal || 0), Number(item.expenseTotal || 0)]),
        1
    );

    ctx.strokeStyle = "#d7dee4";
    ctx.beginPath();
    ctx.moveTo(padding, padding);
    ctx.lineTo(padding, height - padding);
    ctx.lineTo(width - padding, height - padding);
    ctx.stroke();

    ctx.font = "13px Microsoft YaHei";
    ctx.fillStyle = "#667085";
    ctx.fillText(`最高 ${formatMoney(max)}`, padding, padding - 14);

    const groupWidth = chartWidth / Math.max(items.length, 1);
    const barWidth = Math.min(22, groupWidth / 4);
    items.forEach((item, index) => {
        const x = padding + groupWidth * index + groupWidth / 2;
        const incomeHeight = (Number(item.incomeTotal || 0) / max) * chartHeight;
        const expenseHeight = (Number(item.expenseTotal || 0) / max) * chartHeight;
        const baseY = height - padding;

        ctx.fillStyle = "#146c63";
        ctx.fillRect(x - barWidth - 3, baseY - incomeHeight, barWidth, incomeHeight);
        ctx.fillStyle = "#b45309";
        ctx.fillRect(x + 3, baseY - expenseHeight, barWidth, expenseHeight);

        ctx.fillStyle = "#667085";
        ctx.textAlign = "center";
        ctx.fillText(String(item.date).slice(5), x, height - 14);
    });

    ctx.textAlign = "left";
    ctx.fillStyle = "#146c63";
    ctx.fillText("收入", width - 120, 24);
    ctx.fillStyle = "#b45309";
    ctx.fillText("支出", width - 70, 24);
}

async function withLoading(task) {
    try {
        setLoading(true);
        await task();
    } catch (error) {
        showToast(error.message, false);
    } finally {
        setLoading(false);
    }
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

    $("#registerForm").addEventListener("submit", (event) => {
        event.preventDefault();
        withLoading(async () => {
            const data = getFormData(event.currentTarget);
            await api("/users/register", {
                method: "POST",
                body: JSON.stringify(data)
            });
            showToast("注册成功，请登录");
            event.currentTarget.reset();
        });
    });

    $("#loginForm").addEventListener("submit", (event) => {
        event.preventDefault();
        withLoading(async () => {
            const data = getFormData(event.currentTarget);
            const user = await api("/users/login", {
                method: "POST",
                body: JSON.stringify(data)
            });
            saveLogin(user);
            await loadCategories();
            await loadBills(1);
            await loadStatistics();
            showToast("登录成功");
        });
    });

    $("#logoutBtn").addEventListener("click", () => {
        withLoading(async () => {
            if (state.token) {
                await api("/users/logout", { method: "POST" }).catch(() => {});
            }
            clearLogin();
            state.categories = [];
            state.bills = [];
            renderCategories([]);
            renderBills([]);
            updatePager({ records: [], total: 0, current: 1, pages: 0, size: 10 });
            updateCategorySelects();
            renderTrendChart([]);
        });
    });

    $("#categoryForm").addEventListener("submit", (event) => {
        event.preventDefault();
        if (!requireLogin()) {
            return;
        }
        withLoading(async () => {
            const data = getFormData(event.currentTarget);
            data.sortOrder = Number(data.sortOrder || 0);
            const path = state.editingCategoryId ? `/categories/${state.editingCategoryId}` : "/categories";
            const method = state.editingCategoryId ? "PUT" : "POST";
            await api(path, {
                method,
                body: JSON.stringify(data)
            });
            resetCategoryForm();
            await loadCategories();
            showToast(method === "POST" ? "分类已新增" : "分类已更新");
        });
    });

    $("#categoryCancelBtn").addEventListener("click", resetCategoryForm);
    $("#categoryFilter").addEventListener("change", () => withLoading(loadCategories));
    $("#includeDisabled").addEventListener("change", () => withLoading(loadCategories));
    $("#refreshCategoriesBtn").addEventListener("click", () => withLoading(loadCategories));

    $("#categoryTable").addEventListener("click", (event) => {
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
            $("#categoryForm select[name='icon']").value = category.icon || "tag";
            $("#categoryForm input[name='color']").value = category.color || "#146c63";
            $("#categoryForm input[name='sortOrder']").value = category.sortOrder ?? 0;
            $("#categorySubmitBtn").textContent = "保存分类";
            $("#categoryCancelBtn").classList.remove("hidden");
        }
        if (deleteId && confirm("确定删除这个分类吗？已有账单的分类会被停用。")) {
            withLoading(async () => {
                await api(`/categories/${deleteId}`, { method: "DELETE" });
                await loadCategories();
                await loadBills(1);
                showToast("分类已处理");
            });
        }
    });

    $("#billForm select[name='type']").addEventListener("change", updateCategorySelects);

    $("#billForm").addEventListener("submit", (event) => {
        event.preventDefault();
        if (!requireLogin()) {
            return;
        }
        withLoading(async () => {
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
            await loadBills(state.billPage.current || 1);
            await loadStatistics();
            showToast(method === "POST" ? "账单已新增" : "账单已更新");
        });
    });

    $("#billCancelBtn").addEventListener("click", resetBillForm);
    $("#refreshBillsBtn").addEventListener("click", () => withLoading(() => loadBills(state.billPage.current || 1)));
    $("#billQueryForm").addEventListener("submit", (event) => {
        event.preventDefault();
        withLoading(() => loadBills(1));
    });
    $("#resetBillQueryBtn").addEventListener("click", () => {
        $("#billQueryForm").reset();
        withLoading(() => loadBills(1));
    });
    $("#prevPageBtn").addEventListener("click", () => {
        if (state.billPage.current > 1) {
            withLoading(() => loadBills(state.billPage.current - 1));
        }
    });
    $("#nextPageBtn").addEventListener("click", () => {
        if (state.billPage.current < state.billPage.pages) {
            withLoading(() => loadBills(state.billPage.current + 1));
        }
    });
    $("#selectAllBills").addEventListener("change", (event) => {
        $$(".bill-check").forEach((checkbox) => {
            checkbox.checked = event.target.checked;
        });
    });
    $("#batchDeleteBtn").addEventListener("click", () => {
        const ids = $$(".bill-check:checked").map((checkbox) => Number(checkbox.value));
        if (!ids.length) {
            showToast("请先选择账单", false);
            return;
        }
        if (confirm(`确定删除选中的 ${ids.length} 条账单吗？`)) {
            withLoading(async () => {
                await api("/bills", {
                    method: "DELETE",
                    body: JSON.stringify({ ids })
                });
                await loadBills(state.billPage.current || 1);
                await loadStatistics();
                showToast("账单已批量删除");
            });
        }
    });

    $("#billTable").addEventListener("click", (event) => {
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
            $("#billForm select[name='paymentMethod']").value = bill.paymentMethod || "";
            $("#billForm input[name='billTime']").value = bill.billTime.slice(0, 16);
            $("#billForm input[name='tags']").value = bill.tags || "";
            $("#billForm input[name='remark']").value = bill.remark || "";
            $("#billSubmitBtn").textContent = "保存账单";
            $("#billCancelBtn").classList.remove("hidden");
        }
        if (deleteId && confirm("确定删除这条账单吗？")) {
            withLoading(async () => {
                await api(`/bills/${deleteId}`, { method: "DELETE" });
                await loadBills(state.billPage.current || 1);
                await loadStatistics();
                showToast("账单已删除");
            });
        }
    });

    $("#statisticsForm").addEventListener("submit", (event) => {
        event.preventDefault();
        withLoading(loadStatistics);
    });
    $("#refreshTrendBtn").addEventListener("click", () => withLoading(loadStatistics));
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
    resetCategoryForm();
    initMonthForm();
    updatePager({ records: [], total: 0, current: 1, pages: 0, size: 10 });
    try {
        if (state.token || state.userId) {
            await loadCategories();
            await loadBills(1);
            await loadStatistics();
        } else {
            renderCategories([]);
            renderBills([]);
            updateCategorySelects();
            renderTrendChart([]);
        }
    } catch (error) {
        showToast(error.message, false);
    }
}

init();
