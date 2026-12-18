"use strict";

const elements = {
  forumWorkspace: document.querySelector("#forum-workspace"),
  authRequiredBox: document.querySelector("#auth-required-box"),
  studentBadge: document.querySelector("#student-user-badge"),
  switchStudentLink: document.querySelector("#switch-student-link"),
  signoutButton: document.querySelector("#signout-button"),
  refreshButton: document.querySelector("#refresh-button"),
  questionForm: document.querySelector("#question-form"),
  questionTitle: document.querySelector("#question-title"),
  questionBody: document.querySelector("#question-body"),
  questionCategory: document.querySelector("#question-category"),
  bodyCount: document.querySelector("#body-count"),
  myQuestionList: document.querySelector("#my-question-list"),
  publicQuestionList: document.querySelector("#public-question-list"),
  pageError: document.querySelector("#page-error"),
  pageSuccess: document.querySelector("#page-success"),
};

const state = {
  token: localStorage.getItem("jwt") || "",
  user: null,
  loading: false,
};

try {
  state.user = JSON.parse(localStorage.getItem("user") || "null");
} catch (_) {}

function escapeHtml(value) {
  return String(value ?? "").replace(/[&<>"']/g, (character) => ({
    "&": "&amp;",
    "<": "&lt;",
    ">": "&gt;",
    '"': "&quot;",
    "'": "&#39;",
  })[character]);
}

function formatDate(value) {
  if (!value) return "";
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) return "";
  return new Intl.DateTimeFormat(undefined, { dateStyle: "medium", timeStyle: "short" }).format(date);
}

function categoryClass(category) {
  const normalized = (category || "").toLowerCase();
  if (normalized === "internships") return "category-internships";
  if (normalized === "higher studies" || normalized === "higher_studies") return "category-higher-studies";
  if (normalized === "placement") return "category-placement";
  return "category-academics";
}

function showError(message) {
  elements.pageError.textContent = message;
  elements.pageError.hidden = !message;
  if (message) elements.pageSuccess.hidden = true;
}

function showSuccess(message) {
  elements.pageSuccess.textContent = message;
  elements.pageSuccess.hidden = !message;
  if (message) elements.pageError.hidden = true;
}

function renderEmpty(title, description) {
  return `<div class="empty-state">
    <span class="empty-icon" aria-hidden="true">✦</span>
    <h3>${escapeHtml(title)}</h3>
    <p>${escapeHtml(description)}</p>
  </div>`;
}

async function apiRequest(url, options = {}) {
  const headers = new Headers(options.headers ?? {});
  headers.set("Accept", "application/json");
  if (options.body) headers.set("Content-Type", "application/json");
  if (state.token) headers.set("Authorization", "Bearer " + state.token);

  const response = await fetch(url, { ...options, headers });
  if (response.status === 401) {
    localStorage.removeItem("jwt");
    localStorage.removeItem("user");
    showAuthRequired();
    throw new Error("Please sign in with your Student account.");
  }

  const json = await response.json().catch(() => null);
  if (!response.ok) {
    throw new Error(json?.message || "Something went wrong. Please try again.");
  }
  return json?.data !== undefined ? json.data : json;
}

function showAuthRequired() {
  elements.forumWorkspace.hidden = true;
  elements.authRequiredBox.hidden = false;
  elements.studentBadge.hidden = true;
  elements.refreshButton.hidden = true;
  elements.switchStudentLink.hidden = true;
  elements.signoutButton.hidden = true;
}

function showForumWorkspace() {
  elements.authRequiredBox.hidden = true;
  elements.forumWorkspace.hidden = false;
  elements.studentBadge.hidden = false;
  elements.refreshButton.hidden = false;
  elements.switchStudentLink.hidden = false;
  elements.signoutButton.hidden = false;

  if (state.user) {
    elements.studentBadge.textContent = `${state.user.name} (${state.user.regNo || "Student"})`;
  }
}

function renderMyQuestions(questions) {
  if (!questions || questions.length === 0) {
    elements.myQuestionList.innerHTML = renderEmpty(
      "No sent questions yet",
      "Send a question publicly above. When a fellow student answers, the reply will arrive here exclusively for you."
    );
    return;
  }

  elements.myQuestionList.innerHTML = questions.map((q) => {
    const answered = q.status === "ANSWERED" && q.answers && q.answers.length > 0;
    const ans = answered ? q.answers[0] : null;

    return `<article class="question-card">
      <div class="question-card-heading">
        <h3>${escapeHtml(q.title)}</h3>
        <span class="status-badge ${answered ? "status-answered" : "status-open"}">
          ${answered ? "Reply Delivered" : "Public · Waiting for Reply"}
        </span>
      </div>
      <p class="question-body">${escapeHtml(q.questionBody)}</p>
      <div class="question-meta">
        <span class="category-tag ${categoryClass(q.category)}">${escapeHtml(q.category || "Placement")}</span>
        <span>${escapeHtml(formatDate(q.createdAt))}</span>
        ${!answered ? `<button type="button" class="text-button" data-delete-id="${q.questionId}">Delete</button>` : ""}
      </div>
      ${ans ? `<div class="answer-panel">
        <h3>Delivered Reply</h3>
        <p>${escapeHtml(ans.answerBody)}</p>
        <span class="answer-byline">From ${escapeHtml(ans.authorName)} (${escapeHtml(ans.authorRegNo || "Student")})${ans.createdAt ? ` · ${escapeHtml(formatDate(ans.createdAt))}` : ""}</span>
      </div>` : ""}
    </article>`;
  }).join("");
}

function renderPublicQuestions(questions) {
  if (!questions || questions.length === 0) {
    elements.publicQuestionList.innerHTML = renderEmpty(
      "No open public questions right now",
      "Questions posted by other students appear here until one student answers them."
    );
    return;
  }

  const openForm = elements.publicQuestionList.querySelector(".answer-form:not([hidden])");
  const hadFocus = openForm?.elements.answerBody === document.activeElement;
  const draft = openForm
    ? { questionId: openForm.dataset.questionId, answerBody: openForm.elements.answerBody.value }
    : null;

  elements.publicQuestionList.innerHTML = questions.map((q) => {
    return `<article class="question-card peer-question-card" data-question-id="${q.questionId}">
      <div class="question-meta">
        <span class="category-tag ${categoryClass(q.category)}">${escapeHtml(q.category || "Placement")}</span>
        <span>Asked by <strong>${escapeHtml(q.authorName)}</strong> (${escapeHtml(q.authorRegNo || "Student")})</span>
        <span>${escapeHtml(formatDate(q.createdAt))}</span>
      </div>
      <h3 class="peer-question-title">${escapeHtml(q.title)}</h3>
      <p class="question-body">${escapeHtml(q.questionBody)}</p>
      <button class="button button-primary answer-toggle" type="button" data-action="toggle-answer">
        Answer Student
      </button>
      <form class="answer-form" data-question-id="${q.questionId}" data-author-name="${escapeHtml(q.authorName)}" hidden novalidate>
        <label class="field-label" for="answer-${q.questionId}">Your Reply to ${escapeHtml(q.authorName)}</label>
        <textarea class="text-input textarea-input" id="answer-${q.questionId}" name="answerBody"
                  maxlength="10000" rows="3" placeholder="Write a helpful answer..." required></textarea>
        <div class="answer-form-actions">
          <span>Answering sends reply to ${escapeHtml(q.authorName)} and hides this question from all others.</span>
          <div style="display:flex;gap:0.5rem;">
            <button class="button button-secondary" type="button" data-action="cancel-answer">Cancel</button>
            <button class="button button-primary" type="submit">
              <span class="button-label">Send Reply</span><span aria-hidden="true">→</span>
            </button>
          </div>
        </div>
      </form>
    </article>`;
  }).join("");

  if (draft) {
    const restoredForm = elements.publicQuestionList.querySelector(
      `.answer-form[data-question-id="${CSS.escape(draft.questionId)}"]`
    );
    if (restoredForm) {
      restoredForm.hidden = false;
      restoredForm.elements.answerBody.value = draft.answerBody;
      restoredForm.parentElement.querySelector('[data-action="toggle-answer"]').hidden = true;
      if (hadFocus) {
        restoredForm.elements.answerBody.focus({ preventScroll: true });
        restoredForm.elements.answerBody.setSelectionRange(draft.answerBody.length, draft.answerBody.length);
      }
    }
  }
}

async function loadQuestions() {
  if (!state.token || state.loading || document.hidden) return;
  state.loading = true;
  try {
    const [mine, pub] = await Promise.all([
      apiRequest("/api/v1/questions/mine"),
      apiRequest("/api/v1/questions/public")
    ]);
    renderMyQuestions(mine);
    renderPublicQuestions(pub);
    showError("");
  } catch (error) {
    showError(error.message);
  } finally {
    state.loading = false;
  }
}

elements.questionBody.addEventListener("input", () => {
  elements.bodyCount.textContent = `${elements.questionBody.value.length} / 10000`;
});

elements.questionForm.addEventListener("submit", async (event) => {
  event.preventDefault();
  showError("");
  showSuccess("");

  const title = elements.questionTitle.value.trim();
  const questionBody = elements.questionBody.value.trim();
  if (!title) {
    elements.questionTitle.focus();
    showError("Please enter a question title.");
    return;
  }
  if (!questionBody) {
    elements.questionBody.focus();
    showError("Please write your question details.");
    return;
  }

  const button = elements.questionForm.querySelector('button[type="submit"]');
  const label = button.querySelector(".button-label");
  button.disabled = true;
  label.textContent = "Sending…";

  try {
    await apiRequest("/api/v1/questions", {
      method: "POST",
      body: JSON.stringify({
        title,
        questionBody,
        category: elements.questionCategory.value,
      }),
    });
    elements.questionForm.reset();
    elements.bodyCount.textContent = "0 / 10000";
    await loadQuestions();
    showSuccess("Your question is now public to other students! You will receive the reply privately once a student answers.");
  } catch (error) {
    showError(error.message);
  } finally {
    button.disabled = false;
    label.textContent = "Send Question Publicly";
  }
});

elements.myQuestionList.addEventListener("click", async (event) => {
  const delBtn = event.target.closest("[data-delete-id]");
  if (!delBtn) return;
  try {
    await apiRequest(`/api/v1/questions/${delBtn.dataset.deleteId}`, { method: "DELETE" });
    await loadQuestions();
    showSuccess("Question deleted.");
  } catch (err) {
    showError(err.message);
  }
});

elements.publicQuestionList.addEventListener("click", (event) => {
  const cancelButton = event.target.closest('[data-action="cancel-answer"]');
  if (cancelButton) {
    const form = cancelButton.closest(".answer-form");
    form.reset();
    form.hidden = true;
    form.parentElement.querySelector('[data-action="toggle-answer"]').hidden = false;
    return;
  }

  const toggleButton = event.target.closest('[data-action="toggle-answer"]');
  if (!toggleButton) return;
  const form = toggleButton.closest(".peer-question-card").querySelector(".answer-form");
  form.hidden = false;
  toggleButton.hidden = true;
  form.querySelector("textarea").focus();
});

elements.publicQuestionList.addEventListener("submit", async (event) => {
  const form = event.target.closest(".answer-form");
  if (!form) return;
  event.preventDefault();
  showError("");
  showSuccess("");

  const textarea = form.elements.answerBody;
  const answerBody = textarea.value.trim();
  if (!answerBody) {
    textarea.focus();
    showError("Please write an answer before sending.");
    return;
  }

  const button = form.querySelector('button[type="submit"]');
  const label = button.querySelector(".button-label");
  button.disabled = true;
  label.textContent = "Delivering…";

  try {
    await apiRequest(`/api/v1/questions/${form.dataset.questionId}/answers`, {
      method: "POST",
      body: JSON.stringify({ answerBody }),
    });
    await loadQuestions();
    showSuccess(`Reply delivered to ${form.dataset.authorName}! The question has been removed from all other students.`);
  } catch (error) {
    showError(error.message);
    await loadQuestions();
  } finally {
    if (form.isConnected) {
      button.disabled = false;
      label.textContent = "Send Reply";
    }
  }
});

elements.refreshButton.addEventListener("click", loadQuestions);
elements.signoutButton.addEventListener("click", () => {
  localStorage.removeItem("jwt");
  localStorage.removeItem("user");
  window.location.href = "/login.html";
});

document.addEventListener("visibilitychange", () => {
  if (!document.hidden && state.token) loadQuestions();
});

if (!state.token || !state.user) {
  showAuthRequired();
} else {
  showForumWorkspace();
  loadQuestions();
  window.setInterval(loadQuestions, 5000);
}
