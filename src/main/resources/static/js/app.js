/* ═══════════════════════════════════════════════════════════════
   ElevateX Placement OS — Student Workspace Application Logic
   ═══════════════════════════════════════════════════════════════ */
(function () {
  const TOPICS = [
    { key: "ARRAYS_STRINGS", label: "Arrays & Strings" },
    { key: "BINARY_SEARCH_SLIDING_WINDOW", label: "Binary Search & Sliding Window" },
    { key: "LINKED_LIST", label: "Linked Lists" },
    { key: "STACKS_QUEUES", label: "Stacks & Queues" },
    { key: "TREES_BST", label: "Trees & BST" },
    { key: "HEAPS_TRIES", label: "Heaps & Tries" },
    { key: "GRAPHS", label: "Graphs & BFS/DFS" },
    { key: "DYNAMIC_PROGRAMMING", label: "Dynamic Programming" },
    { key: "GREEDY_BACKTRACKING", label: "Greedy & Backtracking" },
    { key: "BIT_MATH", label: "Bit Manipulation & Math" }
  ];

  const state = {
    view: "dashboard",
    user: null,
    dashboard: null,
    problems: [],
    projects: [],
    skills: [],
    mocks: [],
    aptitudes: [],
    goals: [],
    roadmaps: [],
    activeRoadmapId: null,
    playbooks: [],
    myQuestions: [],
    publicQuestions: [],
    profile: null,
    aiChatHistory: [],
    dsaFilter: { topic: "", difficulty: "", status: "", needsRevision: false, search: "" },
    mentorshipFilter: "ALL"
  };

  try {
    state.user = JSON.parse(localStorage.getItem("user") || "null");
  } catch (_) {}

  const mainContent = document.getElementById("main-content");
  const toastContainer = document.getElementById("toast-container");
  const sidebarButtons = document.querySelectorAll(".sidebar__item");

  // ─── HTTP & Helpers ───
  function authHeaders(extra) {
    const token = localStorage.getItem("jwt");
    const h = { "Content-Type": "application/json", ...(extra || {}) };
    if (token) h["Authorization"] = "Bearer " + token;
    return h;
  }

  async function api(url, options) {
    const res = await fetch(url, {
      ...(options || {}),
      headers: authHeaders(options && options.headers)
    });
    if (res.status === 401) {
      localStorage.removeItem("jwt");
      localStorage.removeItem("user");
      window.location.href = "/login.html";
      throw new Error("Unauthorized");
    }
    const json = await res.json().catch(() => ({}));
    if (!res.ok) {
      throw new Error(json.message || `Request failed (${res.status})`);
    }
    return json.data !== undefined ? json.data : json;
  }

  function esc(val) {
    return String(val ?? "").replace(/[&<>"']/g, (c) => ({
      "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;"
    })[c]);
  }

  function todayIso() {
    return new Date().toISOString().slice(0, 10);
  }

  function showToast(msg) {
    const el = document.createElement("div");
    el.className = "toast";
    el.setAttribute("role", "status");
    el.textContent = msg;
    toastContainer.appendChild(el);
    setTimeout(() => el.remove(), 3400);
  }

  function badgeClassForTier(tier) {
    if (tier === "PLACEMENT_READY") return "tag--green";
    if (tier === "COMPETITIVE") return "tag--blue";
    if (tier === "BUILDING_MOMENTUM") return "tag--amber";
    return "tag--red";
  }

  function labelForTier(tier) {
    const map = {
      PLACEMENT_READY: "Placement Ready",
      COMPETITIVE: "Competitive",
      BUILDING_MOMENTUM: "Building Momentum",
      FOUNDATION_STAGE: "Foundation Stage"
    };
    return map[tier] || "Evaluating";
  }

  // ─── Dialog Light-Dismiss Fallback (Baseline support) ───
  function setupDialogs() {
    if (!("closedBy" in HTMLDialogElement.prototype)) {
      const outside = (e, dialog) => {
        const r = dialog.getBoundingClientRect();
        return e.clientX < r.left || e.clientX > r.right || e.clientY < r.top || e.clientY > r.bottom;
      };
      for (const dialog of document.querySelectorAll('dialog[closedby="any"]')) {
        let pressedOutside = false;
        dialog.addEventListener("pointerdown", (e) => { pressedOutside = outside(e, dialog); });
        dialog.addEventListener("pointerup", (e) => { if (pressedOutside && outside(e, dialog)) dialog.close(); });
      }
    }

    document.querySelectorAll("[data-close-dialog]").forEach((btn) => {
      btn.addEventListener("click", () => {
        const dlg = document.getElementById(btn.getAttribute("data-close-dialog"));
        if (dlg) dlg.close();
      });
    });

    // Populate DSA topic options
    const dsaTopicSel = document.getElementById("dsa-topic");
    if (dsaTopicSel) {
      dsaTopicSel.innerHTML = TOPICS.map((t) => `<option value="${t.key}">${esc(t.label)}</option>`).join("");
    }
  }

  function updateChrome() {
    const nameEl = document.getElementById("user-display-name");
    const initEl = document.getElementById("user-avatar-initials");
    if (state.user) {
      if (nameEl) nameEl.textContent = `${state.user.name} (${state.user.regNo || "Student"})`;
      if (initEl) {
        initEl.textContent = state.user.name.split(" ").map((w) => w[0]).join("").slice(0, 2).toUpperCase();
      }
    }
    if (state.dashboard) {
      const pri = state.dashboard.placementReadinessIndex;
      const pill = document.getElementById("header-pri-pill");
      const sbVal = document.getElementById("sidebar-pri-val");
      const sbBar = document.getElementById("sidebar-pri-bar");
      const sbStreak = document.getElementById("sidebar-streak-text");
      const revBadge = document.getElementById("nav-rev-badge");
      if (pill) {
        pill.textContent = `PRI: ${pri} / 100`;
        pill.className = "tag " + badgeClassForTier(state.dashboard.readinessTier);
      }
      if (sbVal) sbVal.textContent = `${pri}%`;
      if (sbBar) sbBar.style.width = `${pri}%`;
      if (sbStreak) sbStreak.textContent = `Streak: ${state.dashboard.currentStreakDays} day(s) · ${state.dashboard.activeDaysLast14}/14d active`;
      if (revBadge) revBadge.textContent = state.dashboard.revisionQueueCount;
    }
  }

  // ─── Data Loaders ───
  async function refreshDashboard() {
    state.dashboard = await api("/api/v1/analytics/dashboard");
    try {
      const pub = await api("/api/v1/questions/public");
      state.publicQuestions = Array.isArray(pub) ? pub : [];
      const qaBadge = document.getElementById("nav-qa-badge");
      if (qaBadge) qaBadge.textContent = state.publicQuestions.length;
    } catch (_) {}
    updateChrome();
  }

  async function switchView(viewName) {
    state.view = viewName;
    sidebarButtons.forEach((btn) => {
      const active = btn.getAttribute("data-view") === viewName;
      btn.classList.toggle("sidebar__item--active", active);
      if (active) btn.setAttribute("aria-current", "page");
      else btn.removeAttribute("aria-current");
    });
    closeMobileSidebar();

    mainContent.innerHTML = `<div class="card"><p class="card__sub">Loading ${esc(viewName)}...</p></div>`;
    try {
      await refreshDashboard();
      switch (viewName) {
        case "dashboard":
          renderDashboardView();
          break;
        case "dsa":
          await loadAndRenderDsaView();
          break;
        case "projects":
          await loadAndRenderProjectsView();
          break;
        case "mocks":
          await loadAndRenderMocksView();
          break;
        case "aptitude":
          await loadAndRenderAptitudeView();
          break;
        case "goals":
          await loadAndRenderGoalsView();
          break;
        case "mentorship":
        case "community":
          await loadAndRenderCommunityView();
          break;
        case "profile":
          await loadAndRenderProfileView();
          break;
        default:
          renderDashboardView();
      }
    } catch (err) {
      mainContent.innerHTML = `<div class="card"><p style="color:#991b1b;font-weight:700;">Error: ${esc(err.message)}</p></div>`;
    }
  }

  // ═══════════════════════════════════════════════════════════════
  // 1. ANALYTICS DASHBOARD VIEW
  // ═══════════════════════════════════════════════════════════════
  function renderDashboardView() {
    const d = state.dashboard;
    const pillars = [
      { label: "DSA Rigor & Streak (30%)", val: d.dsaComponentScore, color: "#2563eb" },
      { label: "Topic Breadth Mastery (15%)", val: d.topicBreadthScore, color: "#0ea5e9" },
      { label: "Projects & Skills (20%)", val: d.projectSkillsScore, color: "#10b981" },
      { label: "Mock Interview Rubrics (20%)", val: d.mockInterviewScore, color: "#f59e0b" },
      { label: "Aptitude & OA Accuracy (15%)", val: d.aptitudeScore, color: "#6366f1" }
    ];

    const targetSummary = d.targetRole
      ? `Target: <strong>${esc(d.targetRole)}</strong>${d.targetCompanies ? " · " + esc(d.targetCompanies) : ""}`
      : `Target: <strong>Not set yet</strong> — <button type="button" class="btn btn-soft btn-sm" id="btn-dash-fill-profile" style="margin-left:0.35rem;">Fill Placement Profile →</button>`;

    const missingModules = [];
    if (d.totalDsaSolved === 0) missingModules.push("DSA Problems");
    if (d.totalProjectsCount === 0 || d.skillsCount === 0) missingModules.push("Projects & Technical Skills");
    if (d.mockCount === 0) missingModules.push("Mock Interviews");
    if (d.aptitudeTestsCount === 0) missingModules.push("Aptitude & OAs");

    let onboardingBanner = "";
    if (!d.profileCompleted) {
      onboardingBanner = `
        <article class="card" style="margin-bottom:1.25rem;border-left:4px solid var(--primary);background:#f8fbff;">
          <div style="display:flex;justify-content:space-between;align-items:center;gap:1rem;flex-wrap:wrap;">
            <div>
              <h2 class="card__title" style="margin-bottom:0.2rem;">Step 1: Fill Your Student Placement Profile</h2>
              <p class="card__sub">Complete your department, semester, CGPA, target role, and coding links first — then add your DSA, Projects &amp; Skills, Mock Interviews, and Aptitude scores.</p>
            </div>
            <button type="button" class="btn btn-primary btn-sm" id="btn-banner-profile">Fill Placement Profile →</button>
          </div>
        </article>
      `;
    } else if (missingModules.length > 0) {
      onboardingBanner = `
        <article class="card" style="margin-bottom:1.25rem;border-left:4px solid #10b981;background:#f0fdf4;">
          <div style="display:flex;justify-content:space-between;align-items:center;gap:1rem;flex-wrap:wrap;">
            <div>
              <h2 class="card__title" style="margin-bottom:0.2rem;color:#166534;">Profile Saved — Next, Fill Your Preparation Data</h2>
              <p class="card__sub" style="color:#15803d;">To build your Readiness Index from the base <strong>25</strong> score, please fill in: <strong>${esc(missingModules.join(", "))}</strong>.</p>
            </div>
            <div class="action-row">
              <button type="button" class="btn btn-primary btn-sm" id="btn-next-dsa">Log DSA →</button>
              <button type="button" class="btn btn-soft btn-sm" id="btn-next-proj">Projects &amp; Skills →</button>
              <button type="button" class="btn btn-ghost btn-sm" id="btn-next-mock">Mock Interviews →</button>
            </div>
          </div>
        </article>
      `;
    }

    mainContent.innerHTML = `
      <div class="view-top">
        <div>
          <h1 class="view-heading">Placement Analytics &amp; Readiness</h1>
          <p class="view-subtitle">${targetSummary}</p>
        </div>
        <div class="action-row">
          <button type="button" class="btn btn-soft btn-sm" id="btn-ai-overall">AI Performance Insights</button>
          <button type="button" class="btn btn-primary btn-sm" id="qa-log-dsa">+ Log DSA</button>
          <button type="button" class="btn btn-soft btn-sm" id="qa-log-mock">+ Log Mock</button>
          <button type="button" class="btn btn-ghost btn-sm" id="qa-log-apt">+ Log Aptitude</button>
          <button type="button" class="btn btn-ghost btn-sm" id="qa-add-goal">+ Goal</button>
        </div>
      </div>

      ${onboardingBanner}

      <section class="grid-kpi" aria-label="Key metrics">
        <article class="kpi-card">
          <div class="kpi-card__label">DSA Problems Solved</div>
          <div class="kpi-card__value">${d.totalDsaSolved}</div>
          <div class="kpi-card__foot">${d.dsaEasyCount}E · ${d.dsaMediumCount}M · ${d.dsaHardCount}H · <strong>${d.revisionQueueCount} revision</strong></div>
        </article>
        <article class="kpi-card">
          <div class="kpi-card__label">Mock Interview Avg</div>
          <div class="kpi-card__value">${d.avgMockScore}%</div>
          <div class="kpi-card__foot">Trajectory: <strong style="color:${d.mockTrendDelta >= 0 ? '#059669' : '#dc2626'}">${d.mockTrendDelta >= 0 ? '+' : ''}${d.mockTrendDelta}%</strong> vs first mock</div>
        </article>
        <article class="kpi-card">
          <div class="kpi-card__label">Aptitude OA Accuracy</div>
          <div class="kpi-card__value">${d.avgAptitudeAccuracy}%</div>
          <div class="kpi-card__foot">Speed: ${d.avgAptitudeQpm} Q/min · Cutoff 75%</div>
        </article>
        <article class="kpi-card">
          <div class="kpi-card__label">Projects &amp; Goals</div>
          <div class="kpi-card__value">${d.avgProjectReadiness}%</div>
          <div class="kpi-card__foot">${d.completedProjectsCount}/${d.totalProjectsCount} shipped · ${d.completedGoalsCount}/${d.completedGoalsCount + d.activeGoalsCount} goals done</div>
        </article>
      </section>

      <section class="grid-dashboard-hero">
        <article class="card" style="text-align:center;">
          <div class="card__header" style="justify-content:center;margin-bottom:0.4rem;">
            <h2 class="card__title">Placement Readiness Index</h2>
          </div>
          <div id="chart-pri-gauge"></div>
          <div style="font-size:0.78rem;color:var(--muted);margin-top:0.25rem;">
            Base Readiness: <strong>${d.basePriScore ?? 25}</strong> + Prep Earned: <strong>+${d.earnedPriScore ?? Math.max(0, d.placementReadinessIndex - 25)}</strong> = <strong>${d.placementReadinessIndex} / 100</strong>
          </div>
          <div style="margin-top:0.85rem;text-align:left;display:grid;gap:0.55rem;">
            ${pillars.map((p) => `
              <div>
                <div style="display:flex;justify-content:space-between;font-size:0.78rem;font-weight:600;margin-bottom:0.2rem;">
                  <span>${esc(p.label)}</span><span>${p.val}%</span>
                </div>
                <div class="progress-track"><div class="progress-fill" style="width:${p.val}%;background:${p.color};"></div></div>
              </div>
            `).join("")}
          </div>
        </article>

        <article class="card">
          <div class="card__header">
            <div>
              <h2 class="card__title">14-Day Preparation Momentum</h2>
              <p class="card__sub">Daily DSA solves (blue), Aptitude drills (sky), and Mock Interviews (green)</p>
            </div>
            <span class="tag tag--green">${d.currentStreakDays}-Day Streak</span>
          </div>
          <div id="chart-activity-14d"></div>
          <div style="margin-top:1rem;border-top:1px solid var(--border);padding-top:0.9rem;">
            <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:0.5rem;">
              <strong style="font-size:0.86rem;">Topic Mastery Snapshot (Weakest First)</strong>
              <button type="button" class="btn btn-ghost btn-sm" id="btn-open-topics">View All 10 Topics →</button>
            </div>
            <div style="display:grid;grid-template-columns:repeat(2,minmax(0,1fr));gap:0.6rem;">
              ${[...d.topicProgress].sort((a, b) => a.masteryPct - b.masteryPct).slice(0, 4).map((t) => `
                <div style="background:var(--bg);border:1px solid var(--border);border-radius:8px;padding:0.55rem 0.7rem;">
                  <div style="display:flex;justify-content:space-between;font-size:0.78rem;font-weight:700;margin-bottom:0.25rem;">
                    <span>${esc(t.displayName)}</span>
                    <span class="tag ${t.statusLabel === 'STRONG' ? 'tag--green' : (t.statusLabel === 'DEVELOPING' ? 'tag--amber' : 'tag--red')}">${t.masteryPct}%</span>
                  </div>
                  <div class="progress-track"><div class="progress-fill ${t.statusLabel === 'STRONG' ? 'progress-fill--green' : (t.statusLabel === 'DEVELOPING' ? 'progress-fill--amber' : 'progress-fill--red')}" style="width:${t.masteryPct}%"></div></div>
                </div>
              `).join("")}
            </div>
          </div>
        </article>
      </section>

      <section class="grid-2">
        <article class="card">
          <div class="card__header">
            <div>
              <h2 class="card__title">Closed-Loop Weak-Area Diagnostic Advisor</h2>
              <p class="card__sub">Connects your live performance bottlenecks directly to Peer Study Guides &amp; Public Student Q&amp;A</p>
            </div>
          </div>
          <div class="diag-list" id="diag-list">
            ${d.weakAreaDiagnostics.map((rec, idx) => `
              <div class="diag-item diag-item--${esc(rec.severity)}">
                <div class="diag-item__head">
                  <span class="diag-item__title">${esc(rec.title)}</span>
                  <span class="tag ${rec.severity === 'HIGH' ? 'tag--red' : (rec.severity === 'MEDIUM' ? 'tag--amber' : 'tag--green')}">${esc(rec.severity)} · ${esc(rec.domain)}</span>
                </div>
                <p class="diag-item__finding">${esc(rec.finding)}</p>
                <p class="diag-item__action"><strong>Next Step:</strong> ${esc(rec.actionStep)}</p>
                <div class="action-row">
                  ${rec.matchedPlaybookId ? `<button type="button" class="btn btn-soft btn-sm" data-read-pb="${rec.matchedPlaybookId}">Read: ${esc(rec.matchedPlaybookTitle)}</button>` : ""}
                  <button type="button" class="btn btn-primary btn-sm" data-ask-diag="${idx}">Ask Students Publicly</button>
                </div>
              </div>
            `).join("")}
          </div>
        </article>

        <article class="card">
          <div class="card__header">
            <div>
              <h2 class="card__title">Mock Interview 4-Axis Rubric Radar</h2>
              <p class="card__sub">Dashed ring marks the 75% Tier-1 benchmark across interview signals</p>
            </div>
          </div>
          <div id="chart-rubric-radar"></div>
          <div style="margin-top:0.85rem;border-top:1px solid var(--border);padding-top:0.85rem;">
            <div class="card__header" style="margin-bottom:0.4rem;">
              <strong style="font-size:0.86rem;">Aptitude Accuracy vs 75% Cutoff</strong>
              <button type="button" class="btn btn-ghost btn-sm" id="btn-open-apt">Details →</button>
            </div>
            <div id="chart-dash-apt"></div>
          </div>
        </article>
      </section>
    `;

    EduCharts.renderReadinessGauge(document.getElementById("chart-pri-gauge"), d.placementReadinessIndex, labelForTier(d.readinessTier));
    EduCharts.renderActivityChart(document.getElementById("chart-activity-14d"), d.dailyActivity);
    EduCharts.renderRubricRadar(document.getElementById("chart-rubric-radar"), d.mockRubricAverages);
    EduCharts.renderAptitudeBarChart(document.getElementById("chart-dash-apt"), d.aptitudeByCategory);

    document.getElementById("qa-log-dsa").addEventListener("click", () => openDsaDialog());
    document.getElementById("btn-ai-overall").addEventListener("click", () =>
      openAiMentorWithPrompt("Review my overall ElevateX preparation data across DSA, skills, projects, mock interviews, aptitude and goals. Give me my top strengths, biggest gaps and three highest-impact next actions."));
    document.getElementById("qa-log-mock").addEventListener("click", () => openMockDialog());
    document.getElementById("qa-log-apt").addEventListener("click", () => openAptitudeDialog());
    document.getElementById("qa-add-goal").addEventListener("click", () => openGoalDialog());
    document.getElementById("btn-open-topics").addEventListener("click", () => switchView("dsa"));
    document.getElementById("btn-open-apt").addEventListener("click", () => switchView("aptitude"));

    const fillProfBtn = document.getElementById("btn-dash-fill-profile");
    if (fillProfBtn) fillProfBtn.addEventListener("click", () => switchView("profile"));
    const bannerProfBtn = document.getElementById("btn-banner-profile");
    if (bannerProfBtn) bannerProfBtn.addEventListener("click", () => switchView("profile"));
    const nextDsaBtn = document.getElementById("btn-next-dsa");
    if (nextDsaBtn) nextDsaBtn.addEventListener("click", () => switchView("dsa"));
    const nextProjBtn = document.getElementById("btn-next-proj");
    if (nextProjBtn) nextProjBtn.addEventListener("click", () => switchView("projects"));
    const nextMockBtn = document.getElementById("btn-next-mock");
    if (nextMockBtn) nextMockBtn.addEventListener("click", () => switchView("mocks"));

    document.querySelectorAll("[data-read-pb]").forEach((btn) => {
      btn.addEventListener("click", () => openPlaybookModal(btn.getAttribute("data-read-pb")));
    });
    document.querySelectorAll("[data-ask-diag]").forEach((btn) => {
      btn.addEventListener("click", () => {
        const rec = d.weakAreaDiagnostics[Number(btn.getAttribute("data-ask-diag"))];
        if (rec) openQuestionDialog(rec.suggestedQuestionTitle, rec.suggestedPlaybookCategory, rec.suggestedQuestionBody);
      });
    });
  }

  // ═══════════════════════════════════════════════════════════════
  // 2. DSA PROBLEM TRACKER & TOPIC MASTERY VIEW
  // ═══════════════════════════════════════════════════════════════
  async function loadAndRenderDsaView() {
    const f = state.dsaFilter;
    const params = new URLSearchParams();
    if (f.topic) params.set("topic", f.topic);
    if (f.difficulty) params.set("difficulty", f.difficulty);
    if (f.status) params.set("status", f.status);
    if (f.needsRevision) params.set("needsRevision", "true");
    if (f.search) params.set("search", f.search);

    state.problems = await api("/api/v1/dsa?" + params.toString());
    const topics = state.dashboard.topicProgress || [];

    mainContent.innerHTML = `
      <div class="view-top">
        <div>
          <h1 class="view-heading">DSA Problem-Solving &amp; Topic Progress</h1>
          <p class="view-subtitle">Monitor topic-wise coding mastery, solve speed, difficulty depth, and Spaced Revision queue.</p>
        </div>
        <div class="action-row">
          <button type="button" class="btn ${f.needsRevision ? 'btn-primary' : 'btn-soft'}" id="btn-toggle-rev-filter">
            🔁 Revision Queue (${state.dashboard.revisionQueueCount})
          </button>
          <button type="button" class="btn btn-ghost" id="btn-ai-dsa">AI DSA Analysis</button>
          <button type="button" class="btn btn-primary" id="btn-add-dsa">+ Log DSA Problem</button>
        </div>
      </div>

      <article class="card" style="margin-bottom:1.25rem;">
        <div class="card__header">
          <div>
            <h2 class="card__title">Topic-Wise Coding Progress Matrix (All 10 Core Topics)</h2>
            <p class="card__sub">Click any topic card to filter problems, or adjust your target count directly.</p>
          </div>
          ${f.topic ? `<button type="button" class="btn btn-ghost btn-sm" id="btn-clear-topic">Show All Topics</button>` : ""}
        </div>
        <div class="grid-3">
          ${topics.map((t) => {
            const selected = f.topic === t.topic;
            return `
              <article class="card" style="padding:0.9rem;border:${selected ? '2px solid var(--primary)' : '1px solid var(--border)'};background:${selected ? '#f8fbff' : 'var(--bg)'};">
                <div style="display:flex;justify-content:space-between;align-items:flex-start;gap:0.4rem;margin-bottom:0.4rem;">
                  <button type="button" data-filter-topic="${t.topic}" style="text-align:left;font-weight:700;font-size:0.88rem;color:var(--text);">
                    ${esc(t.displayName)}
                  </button>
                  <span class="tag ${t.statusLabel === 'STRONG' ? 'tag--green' : (t.statusLabel === 'DEVELOPING' ? 'tag--amber' : 'tag--red')}">${t.masteryPct}%</span>
                </div>
                <div class="progress-track" style="margin-bottom:0.45rem;">
                  <div class="progress-fill ${t.statusLabel === 'STRONG' ? 'progress-fill--green' : (t.statusLabel === 'DEVELOPING' ? 'progress-fill--amber' : 'progress-fill--red')}" style="width:${t.masteryPct}%"></div>
                </div>
                <div style="display:flex;justify-content:space-between;font-size:0.75rem;color:var(--muted);margin-bottom:0.45rem;">
                  <span>${t.solvedCount} / ${t.targetCount} solved (${t.easyCount}E/${t.mediumCount}M/${t.hardCount}H)</span>
                  <span>${t.avgSolveMinutes ? t.avgSolveMinutes + 'm avg' : '—'}</span>
                </div>
                <div style="display:flex;justify-content:space-between;align-items:center;gap:0.4rem;font-size:0.74rem;">
                  <span style="color:${t.revisionCount > 0 ? '#b45309' : 'var(--muted)'};font-weight:600;">${t.revisionCount} to revise</span>
                  <button type="button" class="btn btn-ghost btn-sm" style="padding:0.18rem 0.5rem;font-size:0.72rem;" data-edit-target="${t.topic}" data-current-target="${t.targetCount}">Target: ${t.targetCount}</button>
                </div>
              </article>
            `;
          }).join("")}
        </div>
      </article>

      <article class="card">
        <div class="card__header">
          <h2 class="card__title">Logged Problems (${state.problems.length})</h2>
        </div>
        <search>
          <form class="filter-bar" id="dsa-filter-form">
            <input type="search" id="f-dsa-search" placeholder="Search problem title or pattern..." value="${esc(f.search)}" style="flex:1;min-width:200px;">
            <select id="f-dsa-topic" aria-label="Filter by topic">
              <option value="">All Topics</option>
              ${TOPICS.map((t) => `<option value="${t.key}" ${f.topic === t.key ? "selected" : ""}>${esc(t.label)}</option>`).join("")}
            </select>
            <select id="f-dsa-diff" aria-label="Filter by difficulty">
              <option value="">All Difficulties</option>
              <option value="EASY" ${f.difficulty === "EASY" ? "selected" : ""}>Easy</option>
              <option value="MEDIUM" ${f.difficulty === "MEDIUM" ? "selected" : ""}>Medium</option>
              <option value="HARD" ${f.difficulty === "HARD" ? "selected" : ""}>Hard</option>
            </select>
            <select id="f-dsa-status" aria-label="Filter by status">
              <option value="">All Status</option>
              <option value="SOLVED" ${f.status === "SOLVED" ? "selected" : ""}>Solved</option>
              <option value="NEEDS_REVISION" ${f.status === "NEEDS_REVISION" ? "selected" : ""}>Needs Revision</option>
              <option value="IN_PROGRESS" ${f.status === "IN_PROGRESS" ? "selected" : ""}>In Progress</option>
            </select>
            <button type="submit" class="btn btn-soft btn-sm">Apply</button>
          </form>
        </search>

        <div class="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Problem &amp; Pattern Takeaway</th>
                <th>Topic</th>
                <th>Difficulty</th>
                <th>Speed &amp; Confidence</th>
                <th>Status</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              ${state.problems.length === 0
                ? `<tr><td colspan="6" style="text-align:center;color:var(--muted);padding:2rem;">No matching DSA problems found.</td></tr>`
                : state.problems.map((p) => `
                  <tr>
                    <td>
                      <div style="font-weight:700;">
                        ${p.problemUrl ? `<a href="${esc(p.problemUrl)}" target="_blank" rel="noopener" style="color:var(--primary);text-decoration:none;">${esc(p.title)} ↗</a>` : esc(p.title)}
                      </div>
                      <div style="font-size:0.78rem;color:var(--muted);margin-top:2px;">${esc(p.platform)} · ${esc(p.solvedDate)} ${p.keyTakeaway ? "· " + esc(p.keyTakeaway) : ""}</div>
                    </td>
                    <td><span class="tag tag--slate">${esc(p.topicDisplayName || p.topic)}</span></td>
                    <td><span class="tag ${p.difficulty === 'HARD' ? 'tag--red' : (p.difficulty === 'MEDIUM' ? 'tag--amber' : 'tag--green')}">${esc(p.difficulty)}</span></td>
                    <td>${p.solveTimeMinutes || 25} min · ${p.confidenceLevel || 4}/5 ★</td>
                    <td>
                      <span class="tag ${p.needsRevision ? 'tag--amber' : 'tag--green'}">
                        ${p.needsRevision ? '🔁 Needs Revision' : esc(p.status)}
                      </span>
                    </td>
                    <td>
                      <div class="action-row">
                        <button type="button" class="btn btn-ghost btn-sm" data-rev-id="${p.id}">${p.needsRevision ? "Mark Mastered" : "Revise"}</button>
                        <button type="button" class="btn btn-soft btn-sm" data-edit-dsa="${p.id}">Edit</button>
                        <button type="button" class="btn btn-danger-ghost btn-sm" data-del-dsa="${p.id}">Delete</button>
                      </div>
                    </td>
                  </tr>
                `).join("")}
            </tbody>
          </table>
        </div>
      </article>
    `;

    document.getElementById("btn-add-dsa").addEventListener("click", () => openDsaDialog());
    document.getElementById("btn-ai-dsa").addEventListener("click", () =>
      openAiMentorWithPrompt("Analyze my DSA topic progress, solved problems, confidence and revision queue. Identify my biggest gaps and give me a practical 7-day plan."));
    document.getElementById("btn-ai-dsa").addEventListener("click", () =>
      openAiMentorWithPrompt("Analyze my DSA topic progress, solved problems, confidence and revision queue. Identify my biggest gaps and give me a practical 7-day plan."));
    document.getElementById("btn-toggle-rev-filter").addEventListener("click", () => {
      state.dsaFilter.needsRevision = !state.dsaFilter.needsRevision;
      loadAndRenderDsaView();
    });
    const clearBtn = document.getElementById("btn-clear-topic");
    if (clearBtn) {
      clearBtn.addEventListener("click", () => { state.dsaFilter.topic = ""; loadAndRenderDsaView(); });
    }

    document.getElementById("dsa-filter-form").addEventListener("submit", (e) => {
      e.preventDefault();
      state.dsaFilter.search = document.getElementById("f-dsa-search").value.trim();
      state.dsaFilter.topic = document.getElementById("f-dsa-topic").value;
      state.dsaFilter.difficulty = document.getElementById("f-dsa-diff").value;
      state.dsaFilter.status = document.getElementById("f-dsa-status").value;
      loadAndRenderDsaView();
    });

    document.querySelectorAll("[data-filter-topic]").forEach((b) => {
      b.addEventListener("click", () => {
        const t = b.getAttribute("data-filter-topic");
        state.dsaFilter.topic = state.dsaFilter.topic === t ? "" : t;
        loadAndRenderDsaView();
      });
    });

    document.querySelectorAll("[data-edit-target]").forEach((b) => {
      b.addEventListener("click", async () => {
        const topic = b.getAttribute("data-edit-target");
        const cur = b.getAttribute("data-current-target");
        const nextVal = window.prompt(`Set target problem count for ${topic}:`, cur);
        if (nextVal && !Number.isNaN(Number(nextVal))) {
          await api(`/api/v1/dsa/topic-targets/${topic}`, { method: "PUT", body: JSON.stringify({ targetCount: Number(nextVal) }) });
          showToast("Topic target updated!");
          await refreshDashboard();
          loadAndRenderDsaView();
        }
      });
    });

    document.querySelectorAll("[data-rev-id]").forEach((b) => {
      b.addEventListener("click", async () => {
        await api(`/api/v1/dsa/${b.getAttribute("data-rev-id")}/revision`, { method: "PATCH" });
        showToast("Revision status toggled.");
        await refreshDashboard();
        loadAndRenderDsaView();
      });
    });

    document.querySelectorAll("[data-edit-dsa]").forEach((b) => {
      b.addEventListener("click", () => {
        const id = Number(b.getAttribute("data-edit-dsa"));
        const item = state.problems.find((x) => x.id === id);
        if (item) openDsaDialog(item);
      });
    });

    document.querySelectorAll("[data-del-dsa]").forEach((b) => {
      b.addEventListener("click", async () => {
        await api(`/api/v1/dsa/${b.getAttribute("data-del-dsa")}`, { method: "DELETE" });
        showToast("Problem deleted.");
        await refreshDashboard();
        loadAndRenderDsaView();
      });
    });
  }

  // ═══════════════════════════════════════════════════════════════
  // 3. PROJECTS & TECHNICAL SKILLS VIEW
  // ═══════════════════════════════════════════════════════════════
  async function loadAndRenderProjectsView() {
    const [projects, skills] = await Promise.all([api("/api/v1/projects"), api("/api/v1/skills")]);
    state.projects = projects;
    state.skills = skills;

    mainContent.innerHTML = `
      <div class="view-top">
        <div>
          <h1 class="view-heading">Projects &amp; Technical Skill Matrix</h1>
          <p class="view-subtitle">Projects are scored on engineering proof artifacts and automatically verify your Technical Skills.</p>
        </div>
        <div class="action-row">
          <button type="button" class="btn btn-ghost" id="btn-ai-skills">AI Skill-Gap Advice</button>
          <button type="button" class="btn btn-soft" id="btn-add-skill">+ Add Technical Skill</button>
          <button type="button" class="btn btn-primary" id="btn-add-project">+ Add Project</button>
        </div>
      </div>

      <article class="card" style="margin-bottom:1.25rem;">
        <div class="card__header">
          <h2 class="card__title">Portfolio Projects (${projects.length})</h2>
          <span class="card__sub">Avg Readiness: <strong>${state.dashboard.avgProjectReadiness}%</strong></span>
        </div>
        <div class="grid-3">
          ${projects.map((p) => `
            <article class="card" style="display:flex;flex-direction:column;justify-content:space-between;background:var(--bg);">
              <div>
                <div style="display:flex;justify-content:space-between;align-items:center;gap:0.4rem;margin-bottom:0.45rem;">
                  <span class="tag ${p.status === 'DEPLOYED' ? 'tag--green' : (p.status === 'COMPLETED' ? 'tag--blue' : 'tag--amber')}">${esc(p.status)}</span>
                  <span class="tag tag--indigo">Proof: ${p.readinessScore}%</span>
                </div>
                <h3 style="font-size:1rem;font-weight:800;margin-bottom:0.35rem;">${esc(p.title)}</h3>
                <p style="font-size:0.83rem;color:var(--text-secondary);margin-bottom:0.55rem;">${esc(p.summary || "")}</p>
                ${p.impactMetric ? `<p style="font-size:0.79rem;background:#ecfdf5;color:#065f46;padding:0.38rem 0.55rem;border-radius:6px;margin-bottom:0.55rem;"><strong>Impact:</strong> ${esc(p.impactMetric)}</p>` : ""}
                <div style="display:flex;flex-wrap:wrap;gap:0.3rem;margin-bottom:0.65rem;">
                  ${(p.techStack || "").split(",").filter((s) => s.trim()).map((s) => `<span class="tag tag--slate">${esc(s.trim())}</span>`).join("")}
                </div>
                <div style="display:grid;grid-template-columns:1fr 1fr;gap:0.25rem;font-size:0.75rem;color:var(--muted);margin-bottom:0.75rem;">
                  <span>${p.hasReadme ? "✅" : "⬜"} README</span>
                  <span>${p.isDeployed ? "✅" : "⬜"} Deployed</span>
                  <span>${p.hasTests ? "✅" : "⬜"} Tests</span>
                  <span>${p.hasArchitectureDoc ? "✅" : "⬜"} Arch Doc</span>
                </div>
              </div>
              <footer style="display:flex;justify-content:space-between;align-items:center;gap:0.4rem;border-top:1px solid var(--border);padding-top:0.65rem;">
                <div class="action-row">
                  ${p.githubUrl ? `<a class="btn btn-ghost btn-sm" href="${esc(p.githubUrl)}" target="_blank" rel="noopener">GitHub</a>` : ""}
                  ${p.liveUrl ? `<a class="btn btn-soft btn-sm" href="${esc(p.liveUrl)}" target="_blank" rel="noopener">Live</a>` : ""}
                </div>
                <div class="action-row">
                  <button type="button" class="btn btn-soft btn-sm" data-edit-proj="${p.id}">Edit</button>
                  <button type="button" class="btn btn-danger-ghost btn-sm" data-del-proj="${p.id}">Del</button>
                </div>
              </footer>
            </article>
          `).join("")}
        </div>
      </article>

      <article class="card">
        <div class="card__header">
          <h2 class="card__title">Technical Skills Proficiency Matrix (${skills.length})</h2>
          <span class="card__sub">Project-backed badges verify skills demonstrated in your portfolio</span>
        </div>
        <div class="grid-3">
          ${skills.map((s) => `
            <div style="border:1px solid var(--border);border-radius:10px;padding:0.85rem;background:var(--bg);">
              <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:0.35rem;">
                <strong style="font-size:0.92rem;">${esc(s.skillName)}</strong>
                <span class="tag ${s.projectBackedCount > 0 ? 'tag--green' : 'tag--amber'}">
                  ${s.projectBackedCount > 0 ? `✓ ${s.projectBackedCount} Project(s)` : 'Theory Only'}
                </span>
              </div>
              <div style="display:flex;justify-content:space-between;font-size:0.78rem;color:var(--muted);margin-bottom:0.25rem;">
                <span>${esc(s.category)}</span>
                <span><strong>${s.proficiency}%</strong> / Target ${s.targetProficiency}%</span>
              </div>
              <div class="progress-track" style="margin-bottom:0.45rem;">
                <div class="progress-fill ${s.proficiency >= s.targetProficiency ? 'progress-fill--green' : (s.proficiency >= 60 ? '' : 'progress-fill--amber')}" style="width:${s.proficiency}%"></div>
              </div>
              <div style="font-size:0.76rem;color:var(--muted);margin-bottom:0.5rem;">${esc(s.notes || "No notes yet")}</div>
              <div class="action-row">
                <button type="button" class="btn btn-soft btn-sm" data-edit-skill="${s.id}">Update</button>
                <button type="button" class="btn btn-danger-ghost btn-sm" data-del-skill="${s.id}">Remove</button>
              </div>
            </div>
          `).join("")}
        </div>
      </article>
    `;

    document.getElementById("btn-add-project").addEventListener("click", () => openProjectDialog());
    document.getElementById("btn-add-skill").addEventListener("click", () => openSkillDialog());
    document.getElementById("btn-ai-skills").addEventListener("click", () =>
      openAiMentorWithPrompt("Review my technical skills and portfolio projects against my target career. Identify the most important skill gaps and recommend practical project improvements."));

    document.querySelectorAll("[data-edit-proj]").forEach((b) => {
      b.addEventListener("click", () => {
        const p = state.projects.find((x) => x.id === Number(b.getAttribute("data-edit-proj")));
        if (p) openProjectDialog(p);
      });
    });
    document.querySelectorAll("[data-del-proj]").forEach((b) => {
      b.addEventListener("click", async () => {
        await api(`/api/v1/projects/${b.getAttribute("data-del-proj")}`, { method: "DELETE" });
        showToast("Project deleted.");
        await refreshDashboard();
        loadAndRenderProjectsView();
      });
    });
    document.querySelectorAll("[data-edit-skill]").forEach((b) => {
      b.addEventListener("click", () => {
        const s = state.skills.find((x) => x.id === Number(b.getAttribute("data-edit-skill")));
        if (s) openSkillDialog(s);
      });
    });
    document.querySelectorAll("[data-del-skill]").forEach((b) => {
      b.addEventListener("click", async () => {
        await api(`/api/v1/skills/${b.getAttribute("data-del-skill")}`, { method: "DELETE" });
        showToast("Skill removed.");
        await refreshDashboard();
        loadAndRenderProjectsView();
      });
    });
  }

  // ═══════════════════════════════════════════════════════════════
  // 4. MOCK INTERVIEWS VIEW
  // ═══════════════════════════════════════════════════════════════
  async function loadAndRenderMocksView() {
    state.mocks = await api("/api/v1/mock-interviews");
    const d = state.dashboard;

    mainContent.innerHTML = `
      <div class="view-top">
        <div>
          <h1 class="view-heading">Mock Interview Score Tracking</h1>
          <p class="view-subtitle">Track rubric progress across Problem Solving, Code Quality, CS Fundamentals, and Communication.</p>
        </div>
        <button type="button" class="btn btn-ghost" id="btn-ai-mocks">Analyze interview feedback</button>
          <button type="button" class="btn btn-primary" id="btn-log-mock">+ Log Mock Interview</button>
      </div>

      <section class="grid-2">
        <article class="card">
          <div class="card__header">
            <div>
              <h2 class="card__title">Score Progression Trajectory</h2>
              <p class="card__sub">Gold nodes denote Peer Student mock evaluations</p>
            </div>
            <span class="tag tag--blue">Avg: ${d.avgMockScore}%</span>
          </div>
          <div id="chart-mock-trend"></div>
        </article>

        <article class="card">
          <div class="card__header">
            <h2 class="card__title">Rubric Strengths &amp; Gaps</h2>
          </div>
          <div id="chart-mock-radar"></div>
        </article>
      </section>

      <article class="card">
        <div class="card__header">
          <h2 class="card__title">Mock Interview Scorecards (${state.mocks.length})</h2>
        </div>
        <div style="display:grid;gap:0.9rem;">
          ${state.mocks.map((m) => `
            <article style="border:1px solid var(--border);border-radius:10px;padding:1rem;background:var(--bg);">
              <div style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:0.5rem;margin-bottom:0.45rem;">
                <div>
                  <strong style="font-size:0.98rem;">${esc(m.title)}</strong>
                  <div style="font-size:0.79rem;color:var(--muted);">${esc(m.companyTarget)} · ${esc(m.roundType)} · ${esc(m.interviewDate)} · Interviewer: ${esc(m.interviewerName)}</div>
                </div>
                <div class="action-row">
                  ${m.verifiedByMentor ? `<span class="tag tag--green">🤝 Peer Mock</span>` : ""}
                  <span class="tag ${m.overallScore >= 80 ? 'tag--green' : (m.overallScore >= 70 ? 'tag--blue' : 'tag--amber')}">${m.overallScore}% (${esc(m.outcome)})</span>
                  <button type="button" class="btn btn-danger-ghost btn-sm" data-del-mock="${m.id}">Delete</button>
                </div>
              </div>
              <div style="display:grid;grid-template-columns:repeat(4,minmax(0,1fr));gap:0.55rem;margin-bottom:0.65rem;font-size:0.78rem;">
                <div class="card" style="padding:0.45rem 0.6rem;">Problem Solv: <strong>${m.problemSolvingScore}%</strong></div>
                <div class="card" style="padding:0.45rem 0.6rem;">Code Quality: <strong>${m.codeQualityScore}%</strong></div>
                <div class="card" style="padding:0.45rem 0.6rem;">CS Core: <strong>${m.csFundamentalsScore}%</strong></div>
                <div class="card" style="padding:0.45rem 0.6rem;">Communication: <strong>${m.communicationScore}%</strong></div>
              </div>
              <div style="display:grid;grid-template-columns:repeat(3,minmax(0,1fr));gap:0.6rem;font-size:0.81rem;">
                <div><strong>Strengths:</strong> ${esc(m.strengths || "—")}</div>
                <div><strong>Gaps:</strong> ${esc(m.improvementAreas || "—")}</div>
                <div><strong>Action Item:</strong> ${esc(m.actionItems || "—")}</div>
              </div>
            </article>
          `).join("")}
        </div>
      </article>
    `;

    EduCharts.renderMockTrendChart(document.getElementById("chart-mock-trend"), d.mockHistoryTrend);
    EduCharts.renderRubricRadar(document.getElementById("chart-mock-radar"), d.mockRubricAverages);
    document.getElementById("btn-log-mock").addEventListener("click", () => openMockDialog());
    document.getElementById("btn-ai-mocks").addEventListener("click", () =>
      openAiMentorWithPrompt("Analyze my mock interview scores, feedback and action items. Identify recurring weaknesses and suggest what I should improve before my next interview."));

    document.querySelectorAll("[data-del-mock]").forEach((b) => {
      b.addEventListener("click", async () => {
        await api(`/api/v1/mock-interviews/${b.getAttribute("data-del-mock")}`, { method: "DELETE" });
        showToast("Mock interview removed.");
        await refreshDashboard();
        loadAndRenderMocksView();
      });
    });
  }

  // ═══════════════════════════════════════════════════════════════
  // 5. APTITUDE & OA PERFORMANCE VIEW
  // ═══════════════════════════════════════════════════════════════
  async function loadAndRenderAptitudeView() {
    state.aptitudes = await api("/api/v1/aptitude");
    const d = state.dashboard;

    mainContent.innerHTML = `
      <div class="view-top">
        <div>
          <h1 class="view-heading">Aptitude &amp; Online Assessment (OA) Tracker</h1>
          <p class="view-subtitle">Benchmark Quantitative, Logical, Verbal, and CS Core accuracy &amp; speed against campus cutoffs.</p>
        </div>
        <button type="button" class="btn btn-ghost" id="btn-ai-aptitude">AI Aptitude Analysis</button>
          <button type="button" class="btn btn-primary" id="btn-log-apt">+ Log Aptitude Test</button>
      </div>

      <section class="grid-2">
        <article class="card">
          <div class="card__header">
            <h2 class="card__title">Domain Accuracy vs 75% Campus OA Cutoff</h2>
          </div>
          <div id="chart-apt-bars"></div>
        </article>
        <article class="card">
          <div class="card__header">
            <h2 class="card__title">Speed &amp; Accuracy Breakdown</h2>
          </div>
          <div class="grid-2" style="margin-bottom:0;">
            ${d.aptitudeByCategory.map((c) => `
              <div style="border:1px solid var(--border);border-radius:8px;padding:0.75rem;background:var(--bg);">
                <div style="font-weight:700;font-size:0.86rem;">${esc(c.label)}</div>
                <div style="font-size:1.3rem;font-weight:800;margin:0.2rem 0;">${c.testsCount ? c.avgAccuracy + '%' : '—'}</div>
                <div style="font-size:0.76rem;color:var(--muted);">${c.testsCount} test(s) · ${c.avgQpm} Q/min</div>
              </div>
            `).join("")}
          </div>
        </article>
      </section>

      <article class="card">
        <div class="card__header">
          <h2 class="card__title">Attempted Aptitude Tests (${state.aptitudes.length})</h2>
        </div>
        <div class="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Test Name &amp; Sub-Topic</th>
                <th>Category</th>
                <th>Score</th>
                <th>Accuracy</th>
                <th>Speed</th>
                <th>Notes &amp; Action</th>
              </tr>
            </thead>
            <tbody>
              ${state.aptitudes.map((a) => `
                <tr>
                  <td>
                    <strong>${esc(a.testName)}</strong>
                    <div style="font-size:0.77rem;color:var(--muted);">${esc(a.subTopic || "General")} · ${esc(a.attemptedDate)}</div>
                  </td>
                  <td><span class="tag tag--slate">${esc(a.category)}</span></td>
                  <td>${a.correctAnswers} / ${a.totalQuestions}</td>
                  <td><span class="tag ${a.accuracyPercentage >= 75 ? 'tag--green' : (a.accuracyPercentage >= 65 ? 'tag--amber' : 'tag--red')}">${a.accuracyPercentage}%</span></td>
                  <td>${a.timeTakenMinutes}m (${a.questionsPerMinute} Q/m)</td>
                  <td>
                    <div style="display:flex;justify-content:space-between;align-items:center;gap:0.5rem;">
                      <span style="font-size:0.8rem;color:var(--muted);">${esc(a.weakTopicsNotes || "—")}</span>
                      <button type="button" class="btn btn-danger-ghost btn-sm" data-del-apt="${a.id}">Del</button>
                    </div>
                  </td>
                </tr>
              `).join("")}
            </tbody>
          </table>
        </div>
      </article>
    `;

    EduCharts.renderAptitudeBarChart(document.getElementById("chart-apt-bars"), d.aptitudeByCategory);
    document.getElementById("btn-log-apt").addEventListener("click", () => openAptitudeDialog());
    document.getElementById("btn-ai-aptitude").addEventListener("click", () =>
      openAiMentorWithPrompt("Analyze my aptitude and online assessment records. Identify weak categories, accuracy and speed issues, and suggest a focused practice plan."));
    document.querySelectorAll("[data-del-apt]").forEach((b) => {
      b.addEventListener("click", async () => {
        await api(`/api/v1/aptitude/${b.getAttribute("data-del-apt")}`, { method: "DELETE" });
        showToast("Aptitude record removed.");
        await refreshDashboard();
        loadAndRenderAptitudeView();
      });
    });
  }

  // ═══════════════════════════════════════════════════════════════
  // 6. PERSONAL GOALS & INTERACTIVE CAREER DAG VIEW
  // ═══════════════════════════════════════════════════════════════
  async function loadAndRenderGoalsView() {
    const [goals, roadmaps] = await Promise.all([api("/api/v1/goals"), api("/api/v1/roadmaps")]);
    state.goals = goals;
    state.roadmaps = Array.isArray(roadmaps) ? roadmaps : [];
    const activeRoadmap = state.roadmaps.find((r) => r.roadmapId === state.activeRoadmapId) || state.roadmaps[0] || null;
    state.activeRoadmapId = activeRoadmap ? activeRoadmap.roadmapId : null;
    const nodes = activeRoadmap && activeRoadmap.nodes ? activeRoadmap.nodes : [];
    const doneNodes = nodes.filter((n) => n.completed).length;

    mainContent.innerHTML = `
      <div class="view-top">
        <div>
          <h1 class="view-heading">Personal Goal Setting &amp; Prerequisite Career Graph</h1>
          <p class="view-subtitle">Auto-synced SMART placement goals paired with ElevateX's directed prerequisite roadmap graph.</p>
        </div>
        <button type="button" class="btn btn-primary" id="btn-add-goal">+ New Prep Goal</button>
      </div>

      <article class="card" style="margin-bottom:1.25rem;">
        <div class="card__header">
          <h2 class="card__title">Personal Placement Goals (${goals.length})</h2>
          <span class="card__sub">${state.dashboard.completedGoalsCount} completed · ${state.dashboard.activeGoalsCount} active</span>
        </div>
        <div class="grid-2" style="margin-bottom:0;">
          ${goals.map((g) => {
            const isAuto = g.autoSyncKey && g.autoSyncKey !== "MANUAL";
            return `
              <article style="border:1px solid var(--border);border-radius:10px;padding:0.95rem;background:var(--bg);">
                <div style="display:flex;justify-content:space-between;align-items:center;gap:0.4rem;margin-bottom:0.35rem;">
                  <span class="tag ${g.status === 'COMPLETED' ? 'tag--green' : (g.priority === 'HIGH' ? 'tag--red' : 'tag--blue')}">${esc(g.status)} · ${esc(g.priority)}</span>
                  <span class="tag ${isAuto ? 'tag--indigo' : 'tag--slate'}">${isAuto ? '⚡ Auto-Synced' : 'Manual'}</span>
                </div>
                <h3 style="font-size:0.95rem;font-weight:700;margin-bottom:0.25rem;">${esc(g.title)}</h3>
                <div style="display:flex;justify-content:space-between;font-size:0.8rem;color:var(--muted);margin-bottom:0.35rem;">
                  <span>${g.currentValue} / ${g.targetValue} ${esc(g.unit)} (${g.progressPct}%)</span>
                  <span>${g.daysRemaining >= 0 ? g.daysRemaining + 'd left' : 'Past due'}</span>
                </div>
                <div class="progress-track" style="margin-bottom:0.6rem;">
                  <div class="progress-fill ${g.status === 'COMPLETED' ? 'progress-fill--green' : ''}" style="width:${g.progressPct}%"></div>
                </div>
                <div class="action-row">
                  ${!isAuto ? `
                    <button type="button" class="btn btn-soft btn-sm" data-goal-step="${g.id}" data-delta="1">+1 ${esc(g.unit)}</button>
                    <button type="button" class="btn btn-ghost btn-sm" data-goal-step="${g.id}" data-delta="-1">-1</button>
                  ` : `<span style="font-size:0.74rem;color:var(--muted);">Updates automatically from live logs</span>`}
                  <button type="button" class="btn btn-danger-ghost btn-sm" style="margin-left:auto;" data-del-goal="${g.id}">Delete</button>
                </div>
              </article>
            `;
          }).join("")}
        </div>
      </article>

      <article class="card">
        <div class="card__header">
          <div>
            <h2 class="card__title">${activeRoadmap ? esc(activeRoadmap.title) : "Career Prerequisite Graph"}</h2>
            <p class="card__sub">Explore each career-specific milestone to view its full learning scope. Mark it complete from the details window (${doneNodes}/${nodes.length} done).</p>
          </div>
          <div class="action-row">
            ${state.roadmaps.length > 0 ? `
              <select id="roadmap-active-select" aria-label="Switch saved career track" style="padding:0.42rem 0.65rem;border:1px solid var(--border);border-radius:6px;font-size:0.82rem;">
                ${state.roadmaps.map((r) => {
                  const rn = r.nodes || [];
                  const rd = rn.filter((n) => n.completed).length;
                  return `<option value="${r.roadmapId}" ${activeRoadmap && r.roadmapId === activeRoadmap.roadmapId ? "selected" : ""}>Saved: ${esc(r.title)} (${rd}/${rn.length})</option>`;
                }).join("")}
              </select>
            ` : ""}
            <input id="roadmap-track-role" aria-label="Enter your target career role" maxlength="180"
              placeholder="Enter your target career role (e.g. AI/ML Engineer)"
              style="min-width:260px;padding:0.55rem 0.7rem;border:1px solid var(--border);border-radius:6px;font-size:0.82rem;">
            <button type="button" class="btn btn-soft btn-sm" id="btn-gen-roadmap">⚡ Generate New Track</button>
            ${activeRoadmap ? `<button type="button" class="btn btn-ghost btn-sm" id="btn-add-milestone">+ Add Milestone</button>` : ""}
            ${activeRoadmap ? `<button type="button" class="btn btn-danger-ghost btn-sm" id="btn-del-roadmap">Delete Track</button>` : ""}
          </div>
        </div>
        <div id="roadmap-dag-canvas"></div>
      </article>
    `;

    let selectedRoadmapNode = null;
    const nodeDialog = document.getElementById("dlg-roadmap-node");
    const openRoadmapNode = (node) => {
      selectedRoadmapNode = node;
      document.getElementById("dlg-roadmap-node-title").textContent = node.title || "Career milestone";
      document.getElementById("dlg-roadmap-node-meta").textContent =
        `MILESTONE ${node.sequenceOrder || ""} · SEMESTER ${node.semester || "Not specified"}`;
      document.getElementById("dlg-roadmap-node-description").textContent =
        node.description || "No additional description has been provided for this milestone.";
      document.getElementById("dlg-roadmap-node-outcome").textContent =
        "Complete the learning scope and practical work described above. Use the result to demonstrate this competency in your target career domain.";
      document.getElementById("dlg-roadmap-node-status").textContent =
        node.completed ? "Status: Completed. You can mark this milestone as incomplete if you need to revise it." :
          "Status: In progress. Review the requirements before marking this milestone complete.";
      const completeBtn = document.getElementById("btn-roadmap-node-complete");
      completeBtn.textContent = node.completed ? "Mark as Incomplete" : "Mark as Completed";
      completeBtn.classList.toggle("btn-primary", !node.completed);
      completeBtn.classList.toggle("btn-soft", Boolean(node.completed));
      if (nodeDialog && !nodeDialog.open) nodeDialog.showModal();
    };
    EduCharts.renderRoadmapDag(document.getElementById("roadmap-dag-canvas"), activeRoadmap, openRoadmapNode);

    document.getElementById("btn-roadmap-node-complete").addEventListener("click", async () => {
      if (!selectedRoadmapNode) return;
      const nodeId = selectedRoadmapNode.nodeId;
      const completeBtn = document.getElementById("btn-roadmap-node-complete");
      completeBtn.disabled = true;
      try {
        await api(`/api/v1/roadmaps/nodes/${nodeId}/toggle`, { method: "PATCH" });
        if (nodeDialog && nodeDialog.open) nodeDialog.close();
        showToast("Roadmap milestone status updated.");
        await loadAndRenderGoalsView();
      } finally {
        completeBtn.disabled = false;
      }
    });

    document.getElementById("btn-add-goal").addEventListener("click", () => openGoalDialog());

    const activeSel = document.getElementById("roadmap-active-select");
    if (activeSel) {
      activeSel.addEventListener("change", () => {
        state.activeRoadmapId = Number(activeSel.value);
        loadAndRenderGoalsView();
      });
    }

    document.getElementById("btn-gen-roadmap").addEventListener("click", async () => {
      const roleInput = document.getElementById("roadmap-track-role");
      const goal = roleInput.value.trim();
      if (!goal) {
        roleInput.focus();
        showToast("Enter your target career role first.");
        return;
      }
      const generateButton = document.getElementById("btn-gen-roadmap");
      generateButton.disabled = true;
      generateButton.textContent = "Generating...";
      let created;
      try {
        created = await api("/api/v1/roadmaps/generate", {
          method: "POST",
          body: JSON.stringify({ goal, title: "Career Roadmap: " + goal })
        });
      } finally {
        generateButton.disabled = false;
        generateButton.textContent = "⚡ Generate New Track";
      }
      if (created && created.roadmapId) {
        state.activeRoadmapId = created.roadmapId;
      }
      showToast(`Personalized roadmap generated for "${goal}"!`);
      loadAndRenderGoalsView();
    });

    const addNodeBtn = document.getElementById("btn-add-milestone");
    if (addNodeBtn && activeRoadmap) {
      addNodeBtn.addEventListener("click", async () => {
        const title = window.prompt("Milestone title (e.g. Redis Caching & Rate Limiting):");
        if (!title || !title.trim()) return;
        const semStr = window.prompt("Target semester (1-8):", "6");
        const sem = Math.max(1, Math.min(8, Number(semStr) || 6));
        await api(`/api/v1/roadmaps/${activeRoadmap.roadmapId}/nodes`, {
          method: "POST",
          body: JSON.stringify({
            title: title.trim(),
            description: "Custom student milestone",
            semester: sem,
            sequenceOrder: nodes.length + 1
          })
        });
        showToast("Milestone added to career map!");
        loadAndRenderGoalsView();
      });
    }

    const delTrackBtn = document.getElementById("btn-del-roadmap");
    if (delTrackBtn && activeRoadmap) {
      delTrackBtn.addEventListener("click", async () => {
        await api(`/api/v1/roadmaps/${activeRoadmap.roadmapId}`, { method: "DELETE" });
        state.activeRoadmapId = null;
        showToast("Career track removed.");
        loadAndRenderGoalsView();
      });
    }

    document.querySelectorAll("[data-goal-step]").forEach((b) => {
      b.addEventListener("click", async () => {
        await api(`/api/v1/goals/${b.getAttribute("data-goal-step")}/progress`, {
          method: "PATCH",
          body: JSON.stringify({ delta: Number(b.getAttribute("data-delta")) })
        });
        showToast("Goal updated!");
        await refreshDashboard();
        loadAndRenderGoalsView();
      });
    });

    document.querySelectorAll("[data-del-goal]").forEach((b) => {
      b.addEventListener("click", async () => {
        await api(`/api/v1/goals/${b.getAttribute("data-del-goal")}`, { method: "DELETE" });
        showToast("Goal removed.");
        await refreshDashboard();
        loadAndRenderGoalsView();
      });
    });
  }

  // ═══════════════════════════════════════════════════════════════
  // 7. PUBLIC STUDENT Q&A & STUDY GUIDES VIEW
  // ═══════════════════════════════════════════════════════════════
  async function loadAndRenderCommunityView() {
    const [mine, openPublic, playbooks] = await Promise.all([
      api("/api/v1/questions/mine"),
      api("/api/v1/questions/public"),
      api("/api/v1/playbooks")
    ]);
    state.myQuestions = Array.isArray(mine) ? mine : [];
    state.publicQuestions = Array.isArray(openPublic) ? openPublic : [];
    state.playbooks = Array.isArray(playbooks) ? playbooks : [];

    const qaBadge = document.getElementById("nav-qa-badge");
    if (qaBadge) qaBadge.textContent = state.publicQuestions.length;

    const filteredPb = state.mentorshipFilter === "ALL"
      ? state.playbooks
      : state.playbooks.filter((p) => (p.category || "").toLowerCase() === state.mentorshipFilter.toLowerCase());

    mainContent.innerHTML = `
      <div class="view-top">
        <div>
          <h1 class="view-heading">Public Student Q&amp;A &amp; Study Guides</h1>
          <p class="view-subtitle">Send questions publicly. Once any fellow student answers a question, it disappears for all others and delivers directly to the asking student.</p>
        </div>
        <div class="action-row">
          <a href="/forum.html" class="btn btn-ghost">Full Q&amp;A Page ↗</a>
          <button type="button" class="btn btn-soft" id="btn-refresh-qa">↻ Refresh</button>
          <button type="button" class="btn btn-primary" id="btn-ask-public">+ Send Public Question</button>
        </div>
      </div>

      <div class="grid-2" style="margin-bottom:1.25rem;">
        <article class="card">
          <div class="card__header">
            <div>
              <h2 class="card__title">My Sent Questions &amp; Replies (${state.myQuestions.length})</h2>
              <p class="card__sub">Replies from fellow students arrive here exclusively for you</p>
            </div>
          </div>
          <div style="display:grid;gap:0.85rem;">
            ${state.myQuestions.length === 0
              ? `<p class="card__sub">You haven't sent any public questions yet. Click "+ Send Public Question" to ask fellow students.</p>`
              : state.myQuestions.map((q) => {
                  const ans = (q.answers && q.answers[0]) || null;
                  const answered = q.status === "ANSWERED" && ans;
                  return `
                    <article style="border:1px solid var(--border);border-radius:10px;padding:0.9rem;background:var(--bg);">
                      <div style="display:flex;justify-content:space-between;align-items:center;gap:0.4rem;flex-wrap:wrap;margin-bottom:0.4rem;">
                        <span class="tag tag--slate">${esc(q.category)}</span>
                        <div class="action-row">
                          <span class="tag ${answered ? 'tag--green' : 'tag--amber'}">${answered ? '✓ Reply Delivered' : '🌐 Public · Waiting for Reply'}</span>
                          ${!answered ? `<button type="button" class="btn btn-danger-ghost btn-sm" data-del-q="${q.questionId}">Delete</button>` : ""}
                        </div>
                      </div>
                      <h3 style="font-size:0.94rem;font-weight:700;margin-bottom:0.25rem;">${esc(q.title)}</h3>
                      <p style="font-size:0.82rem;color:var(--muted);margin-bottom:0.55rem;">${esc(q.questionBody)}</p>
                      ${answered ? `
                        <div style="background:#f0fdf4;border:1px solid #bbf7d0;border-left:3px solid #16a34a;padding:0.7rem 0.85rem;border-radius:6px;font-size:0.83rem;">
                          <div style="font-weight:700;color:#15803d;margin-bottom:0.2rem;">
                            Reply from ${esc(ans.authorName)} (${esc(ans.authorRegNo || "Student")})
                          </div>
                          <div>${esc(ans.answerBody)}</div>
                        </div>
                      ` : `<div style="font-size:0.75rem;color:var(--muted);">Visible publicly to other students until someone replies.</div>`}
                    </article>
                  `;
                }).join("")}
          </div>
        </article>

        <article class="card">
          <div class="card__header">
            <div>
              <h2 class="card__title">Public Questions from Students (${state.publicQuestions.length} Open)</h2>
              <p class="card__sub">Answer any question below — the first reply closes it for all other students</p>
            </div>
          </div>
          <div style="display:grid;gap:0.85rem;">
            ${state.publicQuestions.length === 0
              ? `<p class="card__sub">All caught up! No open public questions from other students right now.</p>`
              : state.publicQuestions.map((q) => `
                <article style="border:1px solid var(--border);border-radius:10px;padding:0.9rem;background:var(--bg);">
                  <div style="display:flex;justify-content:space-between;align-items:center;gap:0.4rem;flex-wrap:wrap;margin-bottom:0.4rem;">
                    <span class="tag tag--blue">${esc(q.category)}</span>
                    <span style="font-size:0.76rem;color:var(--muted);">Asked by <strong>${esc(q.authorName)}</strong> (${esc(q.authorRegNo || "Student")})</span>
                  </div>
                  <h3 style="font-size:0.95rem;font-weight:700;margin-bottom:0.25rem;">${esc(q.title)}</h3>
                  <p style="font-size:0.83rem;color:var(--text-secondary);margin-bottom:0.75rem;">${esc(q.questionBody)}</p>
                  <form class="peer-reply-form" data-q-id="${q.questionId}" data-q-author="${esc(q.authorName)}" novalidate>
                    <label for="reply-${q.questionId}" style="display:block;font-size:0.78rem;font-weight:700;margin-bottom:0.3rem;">Your Reply to ${esc(q.authorName)}:</label>
                    <textarea id="reply-${q.questionId}" name="answerBody" rows="2" maxlength="10000" required placeholder="Write a helpful reply..." style="width:100%;border:1px solid var(--border);border-radius:6px;padding:0.55rem;font-size:0.84rem;margin-bottom:0.5rem;"></textarea>
                    <div style="display:flex;justify-content:flex-end;">
                      <button type="submit" class="btn btn-primary btn-sm">Send Reply to ${esc(q.authorName)} →</button>
                    </div>
                  </form>
                </article>
              `).join("")}
          </div>
        </article>
      </div>

      <article class="card">
        <div class="card__header">
          <h2 class="card__title">Student Study Guides &amp; Playbooks</h2>
          <select id="pb-cat-filter" aria-label="Filter study guides by category" style="padding:0.38rem 0.6rem;border:1px solid var(--border);border-radius:6px;font-size:0.82rem;">
            <option value="ALL" ${state.mentorshipFilter === "ALL" ? "selected" : ""}>All Topics</option>
            <option value="Placement" ${state.mentorshipFilter === "Placement" ? "selected" : ""}>Placement</option>
            <option value="Internships" ${state.mentorshipFilter === "Internships" ? "selected" : ""}>Internships</option>
            <option value="Academics" ${state.mentorshipFilter === "Academics" ? "selected" : ""}>Academics</option>
          </select>
        </div>
        <div class="grid-3">
          ${filteredPb.map((p) => `
            <article style="border:1px solid var(--border);border-radius:10px;padding:0.9rem;background:var(--bg);display:flex;flex-direction:column;justify-content:space-between;">
              <div>
                <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:0.35rem;">
                  <span class="tag tag--blue">${esc(p.category)}</span>
                  <span style="font-size:0.77rem;color:var(--muted);">By ${esc(p.authorName)}</span>
                </div>
                <h3 style="font-size:0.95rem;font-weight:700;margin-bottom:0.3rem;">${esc(p.title)}</h3>
                <p style="font-size:0.82rem;color:var(--text-secondary);margin-bottom:0.6rem;">${esc((p.markdownContent || "").slice(0, 145))}...</p>
              </div>
              <button type="button" class="btn btn-soft btn-sm" data-read-pb="${p.postId}">Read Study Guide →</button>
            </article>
          `).join("")}
        </div>
      </article>
    `;

    document.getElementById("btn-ask-public").addEventListener("click", () => openQuestionDialog());
    document.getElementById("btn-refresh-qa").addEventListener("click", () => loadAndRenderCommunityView());
    document.getElementById("pb-cat-filter").addEventListener("change", (e) => {
      state.mentorshipFilter = e.target.value;
      loadAndRenderCommunityView();
    });
    document.querySelectorAll("[data-read-pb]").forEach((b) => {
      b.addEventListener("click", () => openPlaybookModal(b.getAttribute("data-read-pb")));
    });
    document.querySelectorAll("[data-del-q]").forEach((b) => {
      b.addEventListener("click", async () => {
        await api(`/api/v1/questions/${b.getAttribute("data-del-q")}`, { method: "DELETE" });
        showToast("Question removed.");
        loadAndRenderCommunityView();
      });
    });

    document.querySelectorAll(".peer-reply-form").forEach((replyForm) => {
      replyForm.addEventListener("submit", async (e) => {
        e.preventDefault();
        const qId = replyForm.getAttribute("data-q-id");
        const asker = replyForm.getAttribute("data-q-author") || "student";
        const textarea = replyForm.elements.answerBody;
        const answerBody = textarea.value.trim();
        if (!answerBody) {
          textarea.focus();
          return;
        }
        const btn = replyForm.querySelector('button[type="submit"]');
        btn.disabled = true;
        btn.textContent = "Sending…";
        try {
          await api(`/api/v1/questions/${qId}/answers`, {
            method: "POST",
            body: JSON.stringify({ answerBody })
          });
          showToast(`Reply delivered to ${asker}! Question removed from all other students.`);
          await loadAndRenderCommunityView();
        } catch (err) {
          showToast(err.message);
          await loadAndRenderCommunityView();
        }
      });
    });
  }

  // ═══════════════════════════════════════════════════════════════
  // 8. STUDENT PLACEMENT PROFILE VIEW
  // ═══════════════════════════════════════════════════════════════
  async function loadAndRenderProfileView(showCompletionGuide) {
    const p = await api("/api/v1/profile/me");
    state.profile = p;

    const showGuideBanner = Boolean(showCompletionGuide);

    mainContent.innerHTML = `
      <div class="view-top">
        <div>
          <h1 class="view-heading">Student Placement Profile</h1>
          <p class="view-subtitle">Fill in your academic details, target roles, and coding links yourself.</p>
        </div>
        <span class="tag tag--indigo">Reg No: ${esc(p.regNo)}</span>
      </div>

      ${showGuideBanner ? `
        <article class="card" id="profile-next-steps" role="status" style="max-width:820px;margin-bottom:1.25rem;border-left:4px solid #10b981;background:#f0fdf4;">
          <h2 class="card__title" style="color:#166534;margin-bottom:0.35rem;">Placement Profile Saved Successfully!</h2>
          <p style="font-size:0.88rem;color:#15803d;margin-bottom:0.85rem;">
            Now fill in your preparation activities across <strong>DSA &amp; Topic Mastery</strong>, <strong>Projects &amp; Technical Skills</strong>, <strong>Mock Interviews</strong>, <strong>Aptitude &amp; OAs</strong>, and <strong>Personal Goals</strong> to build your Placement Readiness Index from the base score of <strong>25</strong>.
          </p>
          <div class="action-row">
            <button type="button" class="btn btn-primary btn-sm" id="guide-go-dsa">Fill DSA Problems →</button>
            <button type="button" class="btn btn-soft btn-sm" id="guide-go-projects">Fill Projects &amp; Skills →</button>
            <button type="button" class="btn btn-soft btn-sm" id="guide-go-mocks">Fill Mock Interviews →</button>
            <button type="button" class="btn btn-ghost btn-sm" id="guide-go-aptitude">Fill Aptitude &amp; OAs →</button>
            <button type="button" class="btn btn-ghost btn-sm" id="guide-go-dash">Back to Dashboard</button>
          </div>
        </article>
      ` : ""}

      <article class="card" style="max-width:820px;">
        <form id="form-profile" novalidate>
          <div class="form-row-2">
            <div class="field"><label for="prof-name">Full Name *</label><input id="prof-name" required value="${esc(p.name || "")}" placeholder="Enter your full name"></div>
            <div class="field"><label for="prof-dept">Department</label><input id="prof-dept" value="${esc(p.department || "")}" placeholder="e.g. Computer Science &amp; Engineering"></div>
          </div>
          <div class="form-row-3">
            <div class="field"><label for="prof-sem">Current Semester (1–8)</label><input type="number" id="prof-sem" min="1" max="8" value="${p.currentSemester ?? ""}" placeholder="e.g. 6"></div>
            <div class="field"><label for="prof-grad">Graduation Year</label><input type="number" id="prof-grad" min="2020" max="2035" value="${p.graduationYear ?? ""}" placeholder="e.g. 2027"></div>
            <div class="field"><label for="prof-cgpa">CGPA (0–10)</label><input type="number" id="prof-cgpa" step="0.01" min="0" max="10" value="${p.cgpa ?? ""}" placeholder="e.g. 8.50"></div>
          </div>
          <div class="form-row-2">
            <div class="field"><label for="prof-role">Target Role</label><input id="prof-role" value="${esc(p.targetRole || "")}" placeholder="e.g. SDE-1 / Backend Engineer"></div>
            <div class="field"><label for="prof-companies">Target Companies</label><input id="prof-companies" value="${esc(p.targetCompanies || "")}" placeholder="e.g. Amazon, Zoho, Microsoft"></div>
          </div>
          <div class="form-row-2">
            <div class="field"><label for="prof-lang">Preferred Coding Language</label><input id="prof-lang" value="${esc(p.preferredLanguage || "")}" placeholder="e.g. Java / Python / C++"></div>
            <div class="field"><label for="prof-hours">Daily Study Goal (hours)</label><input type="number" step="0.5" min="0.5" max="16" id="prof-hours" value="${p.dailyStudyHoursGoal ?? ""}" placeholder="e.g. 3.0"></div>
          </div>
          <div class="form-row-2">
            <div class="field"><label for="prof-github">GitHub URL</label><input type="url" id="prof-github" value="${esc(p.githubUrl || "")}" placeholder="https://github.com/username"></div>
            <div class="field"><label for="prof-lc">LeetCode Handle</label><input id="prof-lc" value="${esc(p.leetcodeHandle || "")}" placeholder="your_leetcode_handle"></div>
          </div>
          <div class="form-row-2">
            <div class="field"><label for="prof-li">LinkedIn URL</label><input type="url" id="prof-li" value="${esc(p.linkedinUrl || "")}" placeholder="https://linkedin.com/in/username"></div>
            <div class="field"><label for="prof-res">Resume URL</label><input type="url" id="prof-res" value="${esc(p.resumeUrl || "")}" placeholder="https://..."></div>
          </div>
          <div class="field">
            <label for="prof-bio">Placement Summary / Bio</label>
            <textarea id="prof-bio" rows="3" placeholder="Summarize your technical focus and placement goals...">${esc(p.bio || "")}</textarea>
          </div>
          <button type="submit" class="btn btn-primary">Save Placement Profile</button>
        </form>
      </article>
    `;

    if (showGuideBanner) {
      document.getElementById("guide-go-dsa").addEventListener("click", () => switchView("dsa"));
      document.getElementById("guide-go-projects").addEventListener("click", () => switchView("projects"));
      document.getElementById("guide-go-mocks").addEventListener("click", () => switchView("mocks"));
      document.getElementById("guide-go-aptitude").addEventListener("click", () => switchView("aptitude"));
      document.getElementById("guide-go-dash").addEventListener("click", () => switchView("dashboard"));
    }

    const numOrNull = (id) => {
      const v = document.getElementById(id).value.trim();
      return v === "" ? null : Number(v);
    };

    document.getElementById("form-profile").addEventListener("submit", async (e) => {
      e.preventDefault();
      const nameVal = document.getElementById("prof-name").value.trim();
      if (!nameVal) {
        document.getElementById("prof-name").focus();
        showToast("Please enter your full name.");
        return;
      }
      const payload = {
        name: nameVal,
        department: document.getElementById("prof-dept").value.trim(),
        currentSemester: numOrNull("prof-sem"),
        graduationYear: numOrNull("prof-grad"),
        cgpa: numOrNull("prof-cgpa"),
        targetRole: document.getElementById("prof-role").value.trim(),
        targetCompanies: document.getElementById("prof-companies").value.trim(),
        preferredLanguage: document.getElementById("prof-lang").value.trim(),
        dailyStudyHoursGoal: numOrNull("prof-hours"),
        githubUrl: document.getElementById("prof-github").value.trim(),
        leetcodeHandle: document.getElementById("prof-lc").value.trim(),
        linkedinUrl: document.getElementById("prof-li").value.trim(),
        resumeUrl: document.getElementById("prof-res").value.trim(),
        bio: document.getElementById("prof-bio").value.trim()
      };
      try {
        const updated = await api("/api/v1/profile/me", { method: "PUT", body: JSON.stringify(payload) });
        if (state.user && updated.name) {
          state.user.name = updated.name;
          localStorage.setItem("user", JSON.stringify(state.user));
        }
        await refreshDashboard();
        showToast("Profile saved! Now fill in your DSA, Projects & Skills, Mock Interviews, and Aptitude data.");
        await loadAndRenderProfileView(true);
      } catch (err) {
        showToast(err.message);
      }
    });
  }

  // ═══════════════════════════════════════════════════════════════
  // DIALOG OPENERS & FORM SUBMISSIONS
  // ═══════════════════════════════════════════════════════════════
  function openDsaDialog(item) {
    document.getElementById("dlg-dsa-title").textContent = item ? "Edit DSA Problem" : "Log DSA Problem";
    document.getElementById("dsa-id").value = item ? item.id : "";
    document.getElementById("dsa-title").value = item ? item.title : "";
    document.getElementById("dsa-topic").value = item ? item.topic : "DYNAMIC_PROGRAMMING";
    document.getElementById("dsa-platform").value = item ? item.platform : "LEETCODE";
    document.getElementById("dsa-diff").value = item ? item.difficulty : "MEDIUM";
    document.getElementById("dsa-status").value = item ? item.status : "SOLVED";
    document.getElementById("dsa-date").value = item && item.solvedDate ? item.solvedDate : todayIso();
    document.getElementById("dsa-time").value = item ? (item.solveTimeMinutes || 25) : 25;
    document.getElementById("dsa-attempts").value = item ? (item.attemptsCount || 1) : 1;
    document.getElementById("dsa-conf").value = item ? (item.confidenceLevel || 4) : 4;
    document.getElementById("dsa-url").value = item ? (item.problemUrl || "") : "";
    document.getElementById("dsa-notes").value = item ? (item.keyTakeaway || "") : "";
    document.getElementById("dsa-revision").checked = item ? Boolean(item.needsRevision) : false;
    document.getElementById("dlg-dsa").showModal();
  }

  function openProjectDialog(item) {
    document.getElementById("dlg-project-title").textContent = item ? "Edit Project" : "Add Portfolio Project";
    document.getElementById("proj-id").value = item ? item.id : "";
    document.getElementById("proj-title").value = item ? item.title : "";
    document.getElementById("proj-cat").value = item ? item.category : "FULL_STACK";
    document.getElementById("proj-status").value = item ? item.status : "IN_PROGRESS";
    document.getElementById("proj-stack").value = item ? (item.techStack || "") : "";
    document.getElementById("proj-impact").value = item ? (item.impactMetric || "") : "";
    document.getElementById("proj-github").value = item ? (item.githubUrl || "") : "";
    document.getElementById("proj-live").value = item ? (item.liveUrl || "") : "";
    document.getElementById("proj-summary").value = item ? (item.summary || "") : "";
    document.getElementById("proj-readme").checked = item ? Boolean(item.hasReadme) : false;
    document.getElementById("proj-deployed").checked = item ? Boolean(item.isDeployed) : false;
    document.getElementById("proj-tests").checked = item ? Boolean(item.hasTests) : false;
    document.getElementById("proj-arch").checked = item ? Boolean(item.hasArchitectureDoc) : false;
    document.getElementById("dlg-project").showModal();
  }

  function openSkillDialog(item) {
    document.getElementById("skill-id").value = item ? item.id : "";
    document.getElementById("skill-name").value = item ? item.skillName : "";
    document.getElementById("skill-cat").value = item ? item.category : "LANGUAGES";
    document.getElementById("skill-prof").value = item ? item.proficiency : 70;
    document.getElementById("skill-target").value = item ? item.targetProficiency : 85;
    document.getElementById("skill-notes").value = item ? (item.notes || "") : "";
    document.getElementById("dlg-skill").showModal();
  }

  function openMockDialog() {
    document.getElementById("form-mock").reset();
    document.getElementById("mock-date").value = todayIso();
    document.getElementById("dlg-mock").showModal();
  }

  function openAptitudeDialog() {
    document.getElementById("form-aptitude").reset();
    document.getElementById("apt-date").value = todayIso();
    document.getElementById("dlg-aptitude").showModal();
  }

  function openGoalDialog() {
    document.getElementById("form-goal").reset();
    const dl = new Date(Date.now() + 14 * 86400000).toISOString().slice(0, 10);
    document.getElementById("goal-deadline").value = dl;
    document.getElementById("dlg-goal").showModal();
  }

  async function openPlaybookModal(id) {
    const pb = await api(`/api/v1/playbooks/${id}`);
    document.getElementById("dlg-pb-title").textContent = pb.title;
    document.getElementById("dlg-pb-body").innerHTML = `
      <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:0.85rem;">
        <span class="tag tag--blue">${esc(pb.category)}</span>
        <span style="font-size:0.82rem;color:var(--muted);">By <strong>${esc(pb.authorName)}</strong> (${esc(pb.authorRole)})</span>
      </div>
      <div style="white-space:pre-wrap;line-height:1.65;font-size:0.92rem;color:var(--text-secondary);background:var(--bg);padding:1rem;border-radius:8px;border:1px solid var(--border);">${esc(pb.markdownContent)}</div>
    `;
    document.getElementById("dlg-playbook").showModal();
  }

  function openQuestionDialog(prefillTitle, prefillCat, prefillBody) {
    document.getElementById("dlg-q-input-title").value = prefillTitle || "";
    document.getElementById("dlg-q-cat").value = prefillCat || "Placement";
    document.getElementById("dlg-q-body").value = prefillBody || "";
    document.getElementById("dlg-question").showModal();
  }

  function bindFormHandlers() {
    document.getElementById("form-dsa").addEventListener("submit", async (e) => {
      e.preventDefault();
      const id = document.getElementById("dsa-id").value;
      const title = document.getElementById("dsa-title").value.trim();
      if (!title) { document.getElementById("dsa-title").focus(); return; }
      const payload = {
        title,
        topic: document.getElementById("dsa-topic").value,
        platform: document.getElementById("dsa-platform").value,
        difficulty: document.getElementById("dsa-diff").value,
        status: document.getElementById("dsa-status").value,
        solvedDate: document.getElementById("dsa-date").value || todayIso(),
        solveTimeMinutes: Number(document.getElementById("dsa-time").value),
        attemptsCount: Number(document.getElementById("dsa-attempts").value),
        confidenceLevel: Number(document.getElementById("dsa-conf").value),
        problemUrl: document.getElementById("dsa-url").value.trim(),
        keyTakeaway: document.getElementById("dsa-notes").value.trim(),
        needsRevision: document.getElementById("dsa-revision").checked
      };
      if (id) await api(`/api/v1/dsa/${id}`, { method: "PUT", body: JSON.stringify(payload) });
      else await api("/api/v1/dsa", { method: "POST", body: JSON.stringify(payload) });
      document.getElementById("dlg-dsa").close();
      showToast(id ? "DSA problem updated!" : "DSA problem logged!");
      switchView(state.view);
    });

    document.getElementById("form-project").addEventListener("submit", async (e) => {
      e.preventDefault();
      const id = document.getElementById("proj-id").value;
      const title = document.getElementById("proj-title").value.trim();
      if (!title) { document.getElementById("proj-title").focus(); return; }
      const payload = {
        title,
        category: document.getElementById("proj-cat").value,
        status: document.getElementById("proj-status").value,
        techStack: document.getElementById("proj-stack").value.trim(),
        impactMetric: document.getElementById("proj-impact").value.trim(),
        githubUrl: document.getElementById("proj-github").value.trim(),
        liveUrl: document.getElementById("proj-live").value.trim(),
        summary: document.getElementById("proj-summary").value.trim(),
        hasReadme: document.getElementById("proj-readme").checked,
        isDeployed: document.getElementById("proj-deployed").checked,
        hasTests: document.getElementById("proj-tests").checked,
        hasArchitectureDoc: document.getElementById("proj-arch").checked
      };
      if (id) await api(`/api/v1/projects/${id}`, { method: "PUT", body: JSON.stringify(payload) });
      else await api("/api/v1/projects", { method: "POST", body: JSON.stringify(payload) });
      document.getElementById("dlg-project").close();
      showToast("Project saved!");
      switchView(state.view);
    });

    document.getElementById("form-skill").addEventListener("submit", async (e) => {
      e.preventDefault();
      const idVal = document.getElementById("skill-id").value;
      const skillName = document.getElementById("skill-name").value.trim();
      if (!skillName) { document.getElementById("skill-name").focus(); return; }
      const payload = {
        id: idVal ? Number(idVal) : null,
        skillName,
        category: document.getElementById("skill-cat").value,
        proficiency: Number(document.getElementById("skill-prof").value),
        targetProficiency: Number(document.getElementById("skill-target").value),
        notes: document.getElementById("skill-notes").value.trim()
      };
      await api("/api/v1/skills", { method: "POST", body: JSON.stringify(payload) });
      document.getElementById("dlg-skill").close();
      showToast("Technical skill saved!");
      switchView("projects");
    });

    document.getElementById("form-mock").addEventListener("submit", async (e) => {
      e.preventDefault();
      const title = document.getElementById("mock-title").value.trim();
      if (!title) { document.getElementById("mock-title").focus(); return; }
      const payload = {
        title,
        companyTarget: document.getElementById("mock-company").value.trim(),
        roundType: document.getElementById("mock-round").value,
        interviewDate: document.getElementById("mock-date").value || todayIso(),
        interviewerName: document.getElementById("mock-interviewer").value.trim(),
        interviewerType: document.getElementById("mock-type").value,
        problemSolvingScore: Number(document.getElementById("mock-ps").value),
        codeQualityScore: Number(document.getElementById("mock-cq").value),
        csFundamentalsScore: Number(document.getElementById("mock-cs").value),
        communicationScore: Number(document.getElementById("mock-comm").value),
        strengths: document.getElementById("mock-strengths").value.trim(),
        improvementAreas: document.getElementById("mock-improve").value.trim(),
        actionItems: document.getElementById("mock-actions").value.trim()
      };
      await api("/api/v1/mock-interviews", { method: "POST", body: JSON.stringify(payload) });
      document.getElementById("dlg-mock").close();
      showToast("Mock interview scorecard logged!");
      switchView(state.view);
    });

    document.getElementById("form-aptitude").addEventListener("submit", async (e) => {
      e.preventDefault();
      const testName = document.getElementById("apt-name").value.trim();
      if (!testName) { document.getElementById("apt-name").focus(); return; }
      const payload = {
        testName,
        category: document.getElementById("apt-cat").value,
        subTopic: document.getElementById("apt-sub").value.trim(),
        totalQuestions: Number(document.getElementById("apt-total").value),
        correctAnswers: Number(document.getElementById("apt-correct").value),
        attemptedDate: document.getElementById("apt-date").value || todayIso(),
        timeTakenMinutes: Number(document.getElementById("apt-taken").value),
        timeLimitMinutes: Number(document.getElementById("apt-limit").value),
        weakTopicsNotes: document.getElementById("apt-notes").value.trim()
      };
      try {
        await api("/api/v1/aptitude", { method: "POST", body: JSON.stringify(payload) });
        document.getElementById("dlg-aptitude").close();
        showToast("Aptitude score logged!");
        switchView(state.view);
      } catch (err) {
        showToast(err.message);
      }
    });

    document.getElementById("form-goal").addEventListener("submit", async (e) => {
      e.preventDefault();
      const title = document.getElementById("goal-title").value.trim();
      if (!title) { document.getElementById("goal-title").focus(); return; }
      const payload = {
        title,
        category: document.getElementById("goal-cat").value,
        autoSyncKey: document.getElementById("goal-sync").value,
        targetValue: Number(document.getElementById("goal-target").value),
        currentValue: Number(document.getElementById("goal-current").value),
        unit: document.getElementById("goal-unit").value.trim(),
        priority: document.getElementById("goal-priority").value,
        deadlineDate: document.getElementById("goal-deadline").value
      };
      await api("/api/v1/goals", { method: "POST", body: JSON.stringify(payload) });
      document.getElementById("dlg-goal").close();
      showToast("Personal prep goal created!");
      switchView(state.view);
    });

    document.getElementById("form-ask-dialog").addEventListener("submit", async (e) => {
      e.preventDefault();
      const titleInput = document.getElementById("dlg-q-input-title");
      const bodyInput = document.getElementById("dlg-q-body");
      const title = titleInput.value.trim();
      const category = document.getElementById("dlg-q-cat").value;
      const questionBody = bodyInput.value.trim();
      if (!title) { titleInput.focus(); return; }
      if (!questionBody) { bodyInput.focus(); return; }
      await api("/api/v1/questions", { method: "POST", body: JSON.stringify({ title, category, questionBody }) });
      document.getElementById("dlg-question").close();
      showToast("Question sent publicly to all students!");
      switchView("community");
    });
  }

  function appendAiMessage(text, role, sources) {
    const list = document.getElementById("ai-mentor-messages");
    const bubble = document.createElement("div");
    bubble.className = "ai-message ai-message--" + role;
    bubble.textContent = text;
    if (sources && sources.length) {
      const source = document.createElement("div"); source.className = "ai-message__sources";
      source.textContent = "Guidance considered: " + sources.join(" · "); bubble.appendChild(source);
    }
    list.appendChild(bubble); list.scrollTop = list.scrollHeight;
  }

  function openAiMentorWithPrompt(prompt) {
    const panel = document.getElementById("ai-mentor-panel");
    const toggle = document.getElementById("ai-mentor-toggle");
    panel.hidden = false; toggle.setAttribute("aria-expanded", "true");
    const input = document.getElementById("ai-mentor-input"); input.value = prompt; input.focus();
  }

  function setupAiMentor() {
    const panel = document.getElementById("ai-mentor-panel");
    const toggle = document.getElementById("ai-mentor-toggle");
    const close = document.getElementById("ai-mentor-close");
    const form = document.getElementById("ai-mentor-form");
    toggle.addEventListener("click", () => { panel.hidden = !panel.hidden; toggle.setAttribute("aria-expanded", String(!panel.hidden)); });
    close.addEventListener("click", () => { panel.hidden = true; toggle.setAttribute("aria-expanded", "false"); });
    form.addEventListener("submit", async (event) => {
      event.preventDefault();
      const input = document.getElementById("ai-mentor-input");
      const send = document.getElementById("ai-mentor-send");
      const message = input.value.trim(); if (!message) return;
      appendAiMessage(message, "user"); input.value = ""; send.disabled = true; send.textContent = "...";
      const history = state.aiChatHistory.slice(-8);
      state.aiChatHistory.push({ role: "user", content: message });
      try {
        const result = await api("/api/v1/ai-assistant/chat", { method: "POST", body: JSON.stringify({ message, history }) });
        appendAiMessage(result.answer, "assistant", result.sources || []);
        state.aiChatHistory.push({ role: "assistant", content: result.answer });
        state.aiChatHistory = state.aiChatHistory.slice(-8);
      } catch (err) { appendAiMessage("I couldn't complete that request: " + err.message, "assistant"); }
      finally { send.disabled = false; send.textContent = "Send"; input.focus(); }
    });
  }


  // ─── Mobile Sidebar Toggle ───
  function injectMobileSidebar() {
    const toggle = document.createElement("button");
    toggle.type = "button";
    toggle.className = "sidebar-toggle";
    toggle.setAttribute("aria-label", "Toggle navigation");
    toggle.innerHTML = `<svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><line x1="3" y1="6" x2="21" y2="6"/><line x1="3" y1="12" x2="21" y2="12"/><line x1="3" y1="18" x2="21" y2="18"/></svg>`;
    const brand = document.querySelector(".header__brand");
    if (brand) brand.insertBefore(toggle, brand.firstChild);

    const overlay = document.createElement("div");
    overlay.className = "sidebar-overlay";
    overlay.id = "sidebar-overlay";
    document.body.appendChild(overlay);

    const sidebar = document.querySelector(".sidebar");
    toggle.addEventListener("click", () => {
      const open = sidebar.classList.toggle("sidebar--open");
      overlay.classList.toggle("sidebar-overlay--visible", open);
    });
    overlay.addEventListener("click", closeMobileSidebar);
  }

  function closeMobileSidebar() {
    const sidebar = document.querySelector(".sidebar");
    const overlay = document.getElementById("sidebar-overlay");
    if (sidebar) sidebar.classList.remove("sidebar--open");
    if (overlay) overlay.classList.remove("sidebar-overlay--visible");
  }

  // ─── Boot ───
  function init() {
    setupDialogs();
    bindFormHandlers();
    injectMobileSidebar();
    setupAiMentor();
    updateChrome();

    sidebarButtons.forEach((btn) => {
      btn.addEventListener("click", () => switchView(btn.getAttribute("data-view")));
    });

    document.getElementById("header-profile-btn").addEventListener("click", () => switchView("profile"));
    document.getElementById("btn-signout").addEventListener("click", () => {
      localStorage.removeItem("jwt");
      localStorage.removeItem("user");
      window.location.href = "/login.html";
    });

    (async () => {
      try {
        await refreshDashboard();
        await switchView(state.dashboard && state.dashboard.profileCompleted ? "dashboard" : "profile");
      } catch (err) {
        await switchView("dashboard");
      }
    })();
  }

  init();
})();
