const escapeHtml = (value) => String(value ?? "").replace(/[&<>"']/g, (char) => ({
    "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;"
}[char]));

const dateText = (value) => new Date(value).toLocaleString("pt-BR", {
    dateStyle: "short", timeStyle: "short"
});

let csrfToken;

async function getCsrfToken() {
    if (!csrfToken) {
        const response = await fetch("/api/csrf");
        if (!response.ok) throw new Error("Não foi possível iniciar a sessão.");
        csrfToken = (await response.json()).token;
    }
    return csrfToken;
}

async function api(url, options = {}) {
    const method = (options.method || "GET").toUpperCase();
    const headers = { Accept: "application/json", ...(options.headers || {}) };
    if (options.body && !(options.body instanceof URLSearchParams)) {
        headers["Content-Type"] = "application/json";
    }
    if (!["GET", "HEAD", "OPTIONS"].includes(method)) {
        headers["X-XSRF-TOKEN"] = await getCsrfToken();
    }
    const response = await fetch(url, { ...options, method, headers });
    if (!response.ok) {
        let message = `Algo deu errado (${response.status}).`;
        try {
            const body = await response.json();
            message = body.detail || body.message || message;
        } catch {
            if (response.status === 401) message = "Confira seu nome de usuário e senha.";
        }
        throw new Error(message);
    }
    if (response.status === 204) return null;
    const responseText = await response.text();
    return responseText ? JSON.parse(responseText) : null;
}

function showMessage(message, type = "error") {
    const target = document.querySelector("#form-message");
    if (!target) return;
    target.textContent = message;
    target.classList.remove("hidden", "bg-red-50", "text-red-800", "bg-green-50", "text-green-800");
    target.classList.add(type === "success" ? "bg-green-50" : "bg-red-50",
        type === "success" ? "text-green-800" : "text-red-800");
}

function threadCard(thread) {
    return `<article class="rounded-xl border border-stone-200 bg-white p-5">
        <div class="flex items-center gap-3 text-xs text-slate-500">
            <a class="rounded-full bg-emerald-50 px-3 py-1 font-semibold text-emerald-800" href="/?categoria=${encodeURIComponent(thread.categorySlug)}">${escapeHtml(thread.categoryName)}</a>
            <span>${dateText(thread.createdAt)}</span>
        </div>
        <h3 class="mt-3 text-xl font-bold"><a class="hover:text-emerald-800" href="/thread.html?id=${thread.id}">${escapeHtml(thread.title)}</a></h3>
        <p class="mt-2 text-sm text-slate-600">${escapeHtml(thread.content.length > 170 ? `${thread.content.slice(0, 167)}...` : thread.content)}</p>
        <div class="mt-4 flex justify-between border-t border-stone-100 pt-3 text-sm">
            <a class="font-semibold text-slate-600 hover:text-emerald-800" href="/profile.html?username=${encodeURIComponent(thread.username)}">${escapeHtml(thread.username)}</a>
            <a class="font-semibold text-emerald-800" href="/thread.html?id=${thread.id}">Abrir conversa →</a>
        </div>
    </article>`;
}

function replyCard(reply, canEdit) {
    const edited = reply.updatedAt !== reply.createdAt;
    return `<article data-reply-id="${reply.id}" class="rounded-xl border border-stone-200 bg-white p-5">
        <div class="flex items-center gap-2"><span class="flex size-8 items-center justify-center rounded-full bg-emerald-50 text-sm font-bold text-emerald-800">${escapeHtml(reply.authorName.slice(0, 1).toUpperCase())}</span><strong class="text-sm">${escapeHtml(reply.authorName)}</strong><time class="ml-auto text-xs text-slate-500">${dateText(reply.updatedAt)}${edited ? " · editada" : ""}</time></div>
        <p data-reply-content class="ml-10 mt-3 whitespace-pre-wrap break-words text-sm">${escapeHtml(reply.content)}</p>
        ${canEdit ? `<div class="ml-10 mt-3 flex gap-4 text-sm">
            <button type="button" data-edit-reply class="font-semibold text-emerald-800 hover:underline">Editar</button>
            <button type="button" data-delete-reply class="font-semibold text-red-700 hover:underline">Excluir</button>
        </div>` : ""}
    </article>`;
}

async function loadHeader() {
    const header = document.querySelector("#site-header");
    if (!header) return;
    const result = await api("/api/me");
    const user = result.authenticated ? result.user : null;
    header.innerHTML = `<nav class="flex min-h-16 items-center justify-between border-b border-stone-200 bg-white px-5 md:px-10">
        <a class="text-lg font-extrabold tracking-tight" href="/">Ponto de Encontro<span class="text-amber-700">.</span></a>
        <div class="flex items-center gap-3 text-sm font-semibold">
            <a class="hidden hover:text-emerald-800 sm:inline" href="/">Discussões</a>
            ${user
                ? `<a class="rounded-lg bg-emerald-800 px-3 py-2 text-white hover:bg-emerald-900" href="/thread-form.html">Nova discussão</a>
                   <a class="hover:text-emerald-800" href="/profile.html?username=${encodeURIComponent(user.username)}">${escapeHtml(user.username)}</a>
                   <button id="logout-button" class="hover:text-emerald-800">Sair</button>`
                : `<a class="hover:text-emerald-800" href="/login.html">Entrar</a>
                   <a class="rounded-lg bg-emerald-800 px-3 py-2 text-white hover:bg-emerald-900" href="/register.html">Criar conta</a>`}
    </nav>`;
    document.querySelector("#logout-button")?.addEventListener("click", async () => {
        try {
            await api("/api/auth/logout", { method: "POST" });
            location.href = "/";
        } catch (error) {
            showMessage(error.message);
        }
    });
    const startLink = document.querySelector("#start-link");
    if (startLink && user) {
        startLink.href = "/thread-form.html";
        startLink.textContent = "Começar uma discussão";
    }
    document.querySelector("#new-thread-link")?.classList.toggle("hidden", !user);
}

async function loadHome() {
    const params = new URLSearchParams(location.search);
    const category = params.get("categoria");
    const searchTerm = params.get("busca") || "";
    const query = new URLSearchParams();
    if (category) query.set("categoria", category);
    if (searchTerm.trim()) query.set("busca", searchTerm.trim());
    const queryText = query.toString();
    const [threads, categories] = await Promise.all([
        api(`/api/threads${queryText ? `?${queryText}` : ""}`),
        api("/api/categories")
    ]);
    const threadList = document.querySelector("#thread-list");
    threadList.innerHTML = threads.length
        ? threads.map(threadCard).join("")
        : `<p class="rounded-xl border border-dashed border-stone-300 p-7 text-center text-slate-500">${searchTerm.trim() ? "Nenhuma discussão encontrou esse termo. Tente outras palavras." : "Ainda não tem nenhuma discussão por aqui. Seja a primeira pessoa a começar uma!"}</p>`;
    document.querySelector("#search-input").value = searchTerm;
    document.querySelector("#search-category").value = category || "";
    document.querySelector("#clear-search").href = category
        ? `/?categoria=${encodeURIComponent(category)}`
        : "/";
    if (searchTerm.trim()) {
        document.querySelector("#search-heading").textContent = "Resultados da busca";
    }
    const categoryList = document.querySelector("#category-list");
    const searchQuery = searchTerm.trim() ? `&busca=${encodeURIComponent(searchTerm.trim())}` : "";
    categoryList.innerHTML = `<a class="block rounded-lg px-3 py-2 ${!category ? "bg-emerald-50 text-emerald-800" : "hover:bg-stone-50"}" href="/${searchTerm.trim() ? `?busca=${encodeURIComponent(searchTerm.trim())}` : ""}">Todas as conversas</a>`
        + categories.map(item => `<a class="flex justify-between rounded-lg px-3 py-2 ${category === item.slug ? "bg-emerald-50 text-emerald-800" : "hover:bg-stone-50"}" href="/?categoria=${encodeURIComponent(item.slug)}${searchQuery}"><span>${escapeHtml(item.name)}</span><span>→</span></a>`).join("");
}

async function loadThread() {
    const id = new URLSearchParams(location.search).get("id");
    if (!id || !/^\d+$/.test(id)) throw new Error("Discussão não encontrada.");
    const [thread, replies, session] = await Promise.all([
        api(`/api/threads/${id}`), api(`/api/threads/${id}/replies`), api("/api/me")
    ]);
    document.title = `${thread.title} · Ponto de Encontro`;
    const currentUser = session.authenticated ? session.user : null;
    const isOwner = currentUser && currentUser.id === thread.userId;
    document.querySelector("#thread-detail").innerHTML = `<article class="rounded-xl border border-stone-200 bg-white p-6 md:p-8">
        <div class="flex items-center gap-3 text-xs text-slate-500">
            <a class="rounded-full bg-emerald-50 px-3 py-1 font-semibold text-emerald-800" href="/?categoria=${encodeURIComponent(thread.categorySlug)}">${escapeHtml(thread.categoryName)}</a>
            <span>${dateText(thread.createdAt)}</span>
        </div>
        <h1 class="mt-5 text-3xl font-bold tracking-tight">${escapeHtml(thread.title)}</h1>
        <div class="mt-4 flex items-center gap-2"><span class="flex size-9 items-center justify-center rounded-full bg-emerald-50 font-bold text-emerald-800">${escapeHtml(thread.username.slice(0, 1).toUpperCase())}</span>
            <a class="font-semibold hover:text-emerald-800" href="/profile.html?username=${encodeURIComponent(thread.username)}">${escapeHtml(thread.username)}</a>
        </div>
        <p class="mt-6 whitespace-pre-wrap break-words">${escapeHtml(thread.content)}</p>
        ${isOwner ? `<div class="mt-5 flex justify-end gap-4 border-t border-stone-100 pt-4"><a class="font-semibold text-emerald-800" href="/thread-form.html?id=${thread.id}">Editar</a><button id="delete-thread" class="font-semibold text-red-700">Excluir</button></div>` : ""}
    </article>`;
    document.querySelector("#reply-count").textContent = `(${replies.length})`;
    document.querySelector("#reply-list").innerHTML = replies.length
        ? replies.map(reply => replyCard(reply, currentUser && reply.userId === currentUser.id)).join("")
        : `<p class="rounded-xl border border-dashed border-stone-300 p-5 text-center text-slate-500">Ainda não tem respostas. Que tal começar?</p>`;
    document.querySelector("#reply-as").textContent = currentUser
        ? `Respondendo como ${currentUser.username}.`
        : "Você está participando anonimamente. Seu número continuará igual nesta sessão.";
    document.querySelector("#delete-thread")?.addEventListener("click", async () => {
        if (!confirm("Excluir esta discussão?")) return;
        try {
            await api(`/api/threads/${id}`, { method: "DELETE" });
            location.href = "/";
        } catch (error) {
            showMessage(error.message);
        }
    });
    document.querySelectorAll("[data-edit-reply]").forEach(button => {
        button.addEventListener("click", () => {
            const article = button.closest("[data-reply-id]");
            const content = article.querySelector("[data-reply-content]");
            const form = document.createElement("form");
            form.className = "ml-10 mt-3";
            form.innerHTML = `<textarea name="content" rows="3" maxlength="2000" required class="w-full rounded-lg border border-stone-300 px-3 py-2">${escapeHtml(content.textContent)}</textarea>
                <div class="mt-2 flex gap-3 text-sm">
                    <button class="rounded-lg bg-emerald-800 px-3 py-1.5 font-semibold text-white">Salvar</button>
                    <button type="button" data-cancel-edit class="font-semibold text-slate-600">Cancelar</button>
                </div>`;
            content.hidden = true;
            content.insertAdjacentElement("afterend", form);
            form.addEventListener("submit", async (event) => {
                event.preventDefault();
                try {
                    await api(`/api/threads/${id}/replies/${article.dataset.replyId}`, {
                        method: "PUT",
                        body: JSON.stringify({ content: form.elements.content.value })
                    });
                    location.reload();
                } catch (error) {
                    showMessage(error.message);
                }
            });
            form.querySelector("[data-cancel-edit]").addEventListener("click", () => {
                form.remove();
                content.hidden = false;
            });
        });
    });
    document.querySelectorAll("[data-delete-reply]").forEach(button => {
        button.addEventListener("click", async () => {
            if (!confirm("Excluir esta resposta?")) return;
            const article = button.closest("[data-reply-id]");
            try {
                await api(`/api/threads/${id}/replies/${article.dataset.replyId}`, { method: "DELETE" });
                location.reload();
            } catch (error) {
                showMessage(error.message);
            }
        });
    });
    document.querySelector("#reply-form").addEventListener("submit", async (event) => {
        event.preventDefault();
        const content = new FormData(event.currentTarget).get("content");
        try {
            await api(`/api/threads/${id}/replies`, { method: "POST", body: JSON.stringify({ content }) });
            location.reload();
        } catch (error) {
            showMessage(error.message);
        }
    });
}

async function loadThreadForm() {
    const form = document.querySelector("#thread-form");
    const id = new URLSearchParams(location.search).get("id");
    const [categories, session] = await Promise.all([api("/api/categories"), api("/api/me")]);
    if (!session.authenticated) {
        location.href = "/login.html";
        return;
    }
    form.elements.categoryId.innerHTML = `<option value="">Escolha uma categoria</option>`
        + categories.map(category => `<option value="${category.id}">${escapeHtml(category.name)}</option>`).join("");
    if (id) {
        const thread = await api(`/api/threads/${id}`);
        if (thread.userId !== session.user.id) throw new Error("Você só pode editar suas próprias discussões.");
        form.elements.title.value = thread.title;
        form.elements.content.value = thread.content;
        form.elements.categoryId.value = thread.categoryId;
        document.querySelector("#page-title").textContent = "Editar discussão";
        document.title = "Editar discussão · Ponto de Encontro";
    }
    form.addEventListener("submit", async (event) => {
        event.preventDefault();
        const body = JSON.stringify({
            title: form.elements.title.value,
            content: form.elements.content.value,
            categoryId: Number(form.elements.categoryId.value)
        });
        try {
            const result = await api(id ? `/api/threads/${id}` : "/api/threads", {
                method: id ? "PUT" : "POST", body
            });
            location.href = `/thread.html?id=${result.id}`;
        } catch (error) {
            showMessage(error.message);
        }
    });
}

async function loadProfile() {
    const username = new URLSearchParams(location.search).get("username");
    if (!username) throw new Error("Perfil não encontrado.");
    const profile = await api(`/api/users/${encodeURIComponent(username)}`);
    document.title = `${profile.user.username} · Perfil`;
    document.querySelector("#profile-content").innerHTML = `<section class="mb-8 flex items-center gap-5 rounded-xl border border-stone-200 bg-white p-6">
        <span class="flex size-16 items-center justify-center rounded-full bg-emerald-50 text-2xl font-bold text-emerald-800">${escapeHtml(profile.user.username.slice(0, 1).toUpperCase())}</span>
        <div><p class="text-xs font-bold uppercase tracking-widest text-emerald-700">Perfil da comunidade</p><h1 class="mt-1 text-3xl font-bold">${escapeHtml(profile.user.username)}</h1><p class="text-sm text-slate-500">Membro desde ${new Date(profile.user.createdAt).toLocaleDateString("pt-BR")}</p></div>
    </section>
    <h2 class="mb-4 text-2xl font-bold">Discussões de ${escapeHtml(profile.user.username)}</h2>
    <div class="space-y-4">${profile.threads.length ? profile.threads.map(threadCard).join("") : `<p class="rounded-xl border border-dashed border-stone-300 p-7 text-center text-slate-500">Este perfil ainda não começou nenhuma discussão.</p>`}</div>`;
}

async function setupLogin() {
    if (new URLSearchParams(location.search).has("registered")) {
        document.querySelector("#registered-message").classList.remove("hidden");
    }
    document.querySelector("#login-form").addEventListener("submit", async (event) => {
        event.preventDefault();
        const data = new FormData(event.currentTarget);
        const body = new URLSearchParams({ username: data.get("username"), password: data.get("password") });
        try {
            await api("/api/auth/login", { method: "POST", body });
            location.href = "/";
        } catch (error) {
            showMessage(error.message);
        }
    });
}

async function setupRegister() {
    document.querySelector("#register-form").addEventListener("submit", async (event) => {
        event.preventDefault();
        const data = Object.fromEntries(new FormData(event.currentTarget));
        try {
            await api("/api/auth/register", { method: "POST", body: JSON.stringify(data) });
            location.href = "/login.html?registered";
        } catch (error) {
            showMessage(error.message);
        }
    });
}

async function start() {
    try {
        await loadHeader();
        const page = document.body.dataset.page;
        if (page === "home") await loadHome();
        if (page === "thread") await loadThread();
        if (page === "thread-form") await loadThreadForm();
        if (page === "profile") await loadProfile();
        if (page === "login") await setupLogin();
        if (page === "register") await setupRegister();
    } catch (error) {
        if (document.querySelector("#form-message")) showMessage(error.message);
        else document.querySelector("main").innerHTML = `<p class="rounded-xl bg-red-50 p-5 text-red-800">${escapeHtml(error.message)}</p>`;
    }
}

document.addEventListener("DOMContentLoaded", start);
