/* ═══════════════════════════════════════════════════════════════
   ElevateX SVG Chart & Prerequisite DAG Engine
   Zero external CDN dependencies — deterministic, accessible SVG
   ═══════════════════════════════════════════════════════════════ */
(function () {
  const SVG_NS = "http://www.w3.org/2000/svg";

  function el(tag, attrs, text) {
    const node = document.createElementNS(SVG_NS, tag);
    if (attrs) {
      Object.entries(attrs).forEach(([k, v]) => node.setAttribute(k, String(v)));
    }
    if (text !== undefined && text !== null) node.textContent = String(text);
    return node;
  }

  function colorForScore(score) {
    if (score >= 80) return "#10b981";
    if (score >= 62) return "#2563eb";
    if (score >= 40) return "#f59e0b";
    return "#ef4444";
  }

  function renderReadinessGauge(container, score, tierLabel) {
    container.textContent = "";
    const size = 180;
    const cx = 90;
    const cy = 90;
    const r = 70;
    const circ = 2 * Math.PI * r;
    const clamped = Math.max(0, Math.min(100, Number(score) || 0));
    const dashOffset = circ * (1 - clamped / 100);
    const strokeColor = colorForScore(clamped);

    const svg = el("svg", {
      viewBox: `0 0 ${size} ${size}`,
      class: "svg-chart",
      style: "max-width:175px;margin:0 auto;",
      role: "img",
      "aria-label": `Placement Readiness Index ${clamped} out of 100`
    });

    svg.appendChild(el("circle", {
      cx, cy, r, fill: "none", stroke: "#e2e8f0", "stroke-width": 14
    }));

    svg.appendChild(el("circle", {
      cx, cy, r, fill: "none", stroke: strokeColor, "stroke-width": 14,
      "stroke-linecap": "round",
      "stroke-dasharray": circ.toFixed(2),
      "stroke-dashoffset": dashOffset.toFixed(2),
      transform: `rotate(-90 ${cx} ${cy})`
    }));

    svg.appendChild(el("text", {
      x: cx, y: cy - 4, "text-anchor": "middle", "font-size": "32", "font-weight": "800", fill: "#0f172a"
    }, `${clamped}`));

    svg.appendChild(el("text", {
      x: cx, y: cy + 16, "text-anchor": "middle", "font-size": "11", "font-weight": "700", fill: "#64748b"
    }, "/ 100 PRI"));

    svg.appendChild(el("text", {
      x: cx, y: cy + 34, "text-anchor": "middle", "font-size": "10", "font-weight": "700", fill: strokeColor
    }, tierLabel));

    container.appendChild(svg);
  }

  function renderActivityChart(container, days) {
    container.textContent = "";
    const data = Array.isArray(days) ? days : [];
    const w = 540;
    const h = 195;
    const padL = 28;
    const padB = 28;
    const padT = 14;
    const chartH = h - padB - padT;
    const maxVal = Math.max(3, ...data.map(d => d.totalActions || 0));

    const svg = el("svg", { viewBox: `0 0 ${w} ${h}`, class: "svg-chart", role: "img", "aria-label": "14-day preparation activity chart" });

    // Grid lines
    for (let i = 0; i <= 3; i++) {
      const val = Math.round((maxVal * i) / 3);
      const y = padT + chartH - (chartH * i) / 3;
      svg.appendChild(el("line", { x1: padL, y1: y, x2: w - 8, y2: y, stroke: "#e2e8f0", "stroke-dasharray": "3 3" }));
      svg.appendChild(el("text", { x: padL - 6, y: y + 4, "text-anchor": "end", "font-size": "10", fill: "#64748b" }, val));
    }

    const colW = (w - padL - 12) / Math.max(1, data.length);
    const barW = Math.min(22, colW * 0.62);

    data.forEach((d, idx) => {
      const x = padL + idx * colW + (colW - barW) / 2;
      const dsaH = (d.dsaCount / maxVal) * chartH;
      const mockH = (d.mockCount / maxVal) * chartH;
      const aptH = (d.aptitudeCount / maxVal) * chartH;

      let cursorY = padT + chartH;
      if (d.dsaCount > 0) {
        cursorY -= dsaH;
        const r = el("rect", { x, y: cursorY, width: barW, height: dsaH, rx: 3, fill: "#2563eb" });
        r.appendChild(el("title", {}, `${d.label}: ${d.dsaCount} DSA, ${d.mockCount} Mock, ${d.aptitudeCount} Aptitude`));
        svg.appendChild(r);
      }
      if (d.aptitudeCount > 0) {
        cursorY -= aptH;
        const r = el("rect", { x, y: cursorY, width: barW, height: aptH, rx: 2, fill: "#0ea5e9" });
        r.appendChild(el("title", {}, `${d.label}: ${d.aptitudeCount} Aptitude`));
        svg.appendChild(r);
      }
      if (d.mockCount > 0) {
        cursorY -= mockH;
        const r = el("rect", { x, y: cursorY, width: barW, height: mockH, rx: 2, fill: "#10b981" });
        r.appendChild(el("title", {}, `${d.label}: ${d.mockCount} Mock Interview`));
        svg.appendChild(r);
      }
      if (d.totalActions === 0) {
        svg.appendChild(el("rect", { x, y: padT + chartH - 3, width: barW, height: 3, rx: 1.5, fill: "#e2e8f0" }));
      }

      if (idx % 2 === 0 || idx === data.length - 1) {
        svg.appendChild(el("text", {
          x: x + barW / 2, y: h - 8, "text-anchor": "middle", "font-size": "9.5", fill: "#64748b"
        }, d.label));
      }
    });

    container.appendChild(svg);
  }

  function renderRubricRadar(container, rubricMap) {
    container.textContent = "";
    const entries = Object.entries(rubricMap || {});
    const hasData = entries.length >= 3 && entries.some(([, val]) => Number(val) > 0);
    if (!hasData) {
      container.innerHTML = `<p class="card__sub" style="padding:1.25rem 0;text-align:center;">Log a mock interview to unlock the 4-axis rubric radar.</p>`;
      return;
    }

    const width = 420;
    const height = 268;
    const cx = 210;
    const cy = 132;
    const maxR = 76;
    const svg = el("svg", {
      viewBox: `0 0 ${width} ${height}`,
      class: "svg-chart",
      style: "max-width:410px;margin:0 auto;",
      role: "img",
      "aria-label": "Mock interview 4-axis rubric radar"
    });

    // Concentric rings (25%, 50%, 75%, 100%)
    [25, 50, 75, 100].forEach((pct) => {
      const rr = (pct / 100) * maxR;
      const pts = entries.map((_, i) => {
        const ang = -Math.PI / 2 + (i * 2 * Math.PI) / entries.length;
        return `${(cx + rr * Math.cos(ang)).toFixed(1)},${(cy + rr * Math.sin(ang)).toFixed(1)}`;
      }).join(" ");
      svg.appendChild(el("polygon", {
        points: pts,
        fill: pct === 100 ? "#f8fafc" : "none",
        stroke: pct === 75 ? "#10b981" : "#e2e8f0",
        "stroke-dasharray": pct === 75 ? "4 3" : "none",
        "stroke-width": pct === 75 ? 1.4 : 1
      }));
      if (pct === 50 || pct === 75 || pct === 100) {
        svg.appendChild(el("text", {
          x: cx + 4,
          y: cy - rr + 9,
          "font-size": "8.5",
          "font-weight": "700",
          fill: pct === 75 ? "#059669" : "#94a3b8"
        }, `${pct}%`));
      }
    });

    // Axes & 2-line unclipped labels inside 420x268 viewBox
    entries.forEach(([label, rawVal], i) => {
      const val = Math.max(0, Math.min(100, Number(rawVal) || 0));
      const ang = -Math.PI / 2 + (i * 2 * Math.PI) / entries.length;
      const cos = Math.cos(ang);
      const sin = Math.sin(ang);
      const x2 = cx + maxR * cos;
      const y2 = cy + maxR * sin;
      svg.appendChild(el("line", { x1: cx, y1: cy, x2, y2, stroke: "#cbd5e1", "stroke-width": 1 }));

      let lx = cx + (maxR + 14) * cos;
      let ly = cy + (maxR + 14) * sin;
      let anchor = "middle";
      if (Math.abs(cos) < 0.25) {
        anchor = "middle";
        ly = sin < 0 ? cy - maxR - 24 : cy + maxR + 16;
      } else if (cos > 0) {
        anchor = "start";
        lx = cx + maxR + 14;
        ly = cy - 4;
      } else {
        anchor = "end";
        lx = cx - maxR - 14;
        ly = cy - 4;
      }

      const shortLabel = label.replace("Problem Solving", "Problem Solv.").replace("CS Fundamentals", "CS Core");
      svg.appendChild(el("text", {
        x: lx, y: ly, "text-anchor": anchor, "font-size": "11", "font-weight": "700", fill: "#334155"
      }, shortLabel));
      svg.appendChild(el("text", {
        x: lx, y: ly + 14, "text-anchor": anchor, "font-size": "11.5", "font-weight": "800",
        fill: val >= 75 ? "#059669" : "#d97706"
      }, `${val}%`));
    });

    // Student data polygon
    const dataPts = entries.map(([, val], i) => {
      const rr = (Math.max(4, Math.min(100, Number(val) || 0)) / 100) * maxR;
      const ang = -Math.PI / 2 + (i * 2 * Math.PI) / entries.length;
      return `${(cx + rr * Math.cos(ang)).toFixed(1)},${(cy + rr * Math.sin(ang)).toFixed(1)}`;
    }).join(" ");

    svg.appendChild(el("polygon", {
      points: dataPts,
      fill: "rgba(37, 99, 235, 0.22)",
      stroke: "#2563eb",
      "stroke-width": 2.4
    }));

    entries.forEach(([label, rawVal], i) => {
      const val = Math.max(0, Math.min(100, Number(rawVal) || 0));
      const rr = (Math.max(4, val) / 100) * maxR;
      const ang = -Math.PI / 2 + (i * 2 * Math.PI) / entries.length;
      const dot = el("circle", {
        cx: cx + rr * Math.cos(ang),
        cy: cy + rr * Math.sin(ang),
        r: 4.8,
        fill: val >= 75 ? "#2563eb" : "#f59e0b",
        stroke: "#fff",
        "stroke-width": 1.6
      });
      dot.appendChild(el("title", {}, `${label}: ${val}%`));
      svg.appendChild(dot);
    });

    container.appendChild(svg);

    // Compact numeric summary row underneath
    const summary = document.createElement("div");
    summary.style.cssText = "display:flex;flex-wrap:wrap;justify-content:center;gap:0.4rem;margin-top:0.4rem;";
    entries.forEach(([label, rawVal]) => {
      const val = Math.max(0, Math.min(100, Number(rawVal) || 0));
      const pill = document.createElement("span");
      pill.className = `tag ${val >= 75 ? "tag--green" : "tag--amber"}`;
      pill.textContent = `${label.replace("Problem Solving", "PS").replace("CS Fundamentals", "CS")}: ${val}%`;
      summary.appendChild(pill);
    });
    container.appendChild(summary);
  }

  function renderMockTrendChart(container, points) {
    container.textContent = "";
    const data = Array.isArray(points) ? points : [];
    if (data.length === 0) {
      container.innerHTML = `<p class="card__sub">Log mock interviews to view your score trajectory.</p>`;
      return;
    }

    const w = 520;
    const h = 190;
    const padL = 34;
    const padR = 20;
    const padT = 18;
    const padB = 30;
    const cw = w - padL - padR;
    const ch = h - padT - padB;

    const svg = el("svg", { viewBox: `0 0 ${w} ${h}`, class: "svg-chart", role: "img", "aria-label": "Mock interview score trend" });

    [40, 60, 75, 90, 100].forEach(val => {
      const y = padT + ch - ((val - 20) / 80) * ch;
      if (y >= padT && y <= padT + ch) {
        svg.appendChild(el("line", {
          x1: padL, y1: y, x2: w - padR, y2: y,
          stroke: val === 75 ? "#10b981" : "#e2e8f0",
          "stroke-dasharray": val === 75 ? "4 3" : "2 3"
        }));
        svg.appendChild(el("text", { x: padL - 6, y: y + 3, "text-anchor": "end", "font-size": "9.5", fill: val === 75 ? "#059669" : "#64748b" }, `${val}%`));
      }
    });

    const coords = data.map((pt, i) => {
      const x = data.length === 1 ? padL + cw / 2 : padL + (i * cw) / (data.length - 1);
      const clamped = Math.max(20, Math.min(100, pt.overallScore));
      const y = padT + ch - ((clamped - 20) / 80) * ch;
      return { x, y, pt };
    });

    if (coords.length > 1) {
      const lineD = coords.map((c, i) => `${i === 0 ? "M" : "L"} ${c.x.toFixed(1)} ${c.y.toFixed(1)}`).join(" ");
      svg.appendChild(el("path", { d: lineD, fill: "none", stroke: "#2563eb", "stroke-width": 2.6, "stroke-linecap": "round" }));
    }

    coords.forEach(({ x, y, pt }) => {
      const c = el("circle", {
        cx: x, cy: y, r: pt.verifiedByMentor ? 6 : 4.5,
        fill: pt.verifiedByMentor ? "#f59e0b" : "#2563eb",
        stroke: "#fff", "stroke-width": 2
      });
      c.appendChild(el("title", {}, `${pt.label} (${pt.roundType}): ${pt.overallScore}% ${pt.verifiedByMentor ? "[Peer Mock]" : ""}`));
      svg.appendChild(c);
      svg.appendChild(el("text", { x, y: y - 9, "text-anchor": "middle", "font-size": "9.5", "font-weight": "700", fill: "#0f172a" }, `${pt.overallScore}%`));
      svg.appendChild(el("text", { x, y: h - 9, "text-anchor": "middle", "font-size": "9.5", fill: "#64748b" }, pt.label));
    });

    container.appendChild(svg);
  }

  function renderAptitudeBarChart(container, categories) {
    container.textContent = "";
    const items = Array.isArray(categories) ? categories : [];
    if (items.length === 0) {
      container.innerHTML = `<p class="card__sub">No aptitude tests logged yet.</p>`;
      return;
    }

    const w = 520;
    const rowH = 38;
    const padL = 132;
    const padR = 52;
    const padT = 18;
    const h = padT + items.length * rowH + 16;
    const barMaxW = w - padL - padR;

    const svg = el("svg", { viewBox: `0 0 ${w} ${h}`, class: "svg-chart", role: "img", "aria-label": "Aptitude category accuracy chart" });

    // 75% campus OA cutoff marker
    const cutX = padL + 0.75 * barMaxW;
    svg.appendChild(el("line", { x1: cutX, y1: 6, x2: cutX, y2: h - 10, stroke: "#ef4444", "stroke-dasharray": "4 3", "stroke-width": 1.4 }));
    svg.appendChild(el("text", { x: cutX + 3, y: 12, "font-size": "9", "font-weight": "700", fill: "#dc2626" }, "75% OA Cutoff"));

    items.forEach((item, idx) => {
      const y = padT + idx * rowH + 8;
      svg.appendChild(el("text", { x: padL - 10, y: y + 13, "text-anchor": "end", "font-size": "11", "font-weight": "600", fill: "#334155" }, item.label));
      svg.appendChild(el("rect", { x: padL, y, width: barMaxW, height: 18, rx: 6, fill: "#f1f5f9" }));

      const acc = Math.max(0, Math.min(100, item.avgAccuracy || 0));
      const fillW = (acc / 100) * barMaxW;
      const color = item.testsCount === 0 ? "#cbd5e1" : (acc >= 75 ? "#10b981" : (acc >= 65 ? "#f59e0b" : "#ef4444"));
      svg.appendChild(el("rect", { x: padL, y, width: Math.max(4, fillW), height: 18, rx: 6, fill: color }));
      svg.appendChild(el("text", { x: padL + barMaxW + 8, y: y + 13, "font-size": "11", "font-weight": "700", fill: "#0f172a" }, item.testsCount ? `${acc}%` : "No tests"));
    });

    container.appendChild(svg);
  }

  function renderRoadmapDag(container, roadmap, onOpenNode) {
    container.textContent = "";
    if (!roadmap || !Array.isArray(roadmap.nodes) || roadmap.nodes.length === 0) {
      container.innerHTML = `<p class="card__sub">No career roadmap nodes found. Click Generate Track to create one.</p>`;
      return;
    }

    // Keep milestones in a single, predictable left-to-right sequence.
    const nodes = [...roadmap.nodes].sort((a, b) => (a.sequenceOrder || 0) - (b.sequenceOrder || 0));
    const nodeW = 250, nodeH = 116, gapX = 58, pad = 28;
    const width = pad * 2 + nodes.length * nodeW + Math.max(0, nodes.length - 1) * gapX;
    const height = pad * 2 + nodeH;
    const svg = el("svg", {
      viewBox: `0 0 ${width} ${height}`,
      class: "svg-chart roadmap-linear-svg",
      role: "group",
      "aria-label": "Linear career roadmap"
    });

    const defs = el("defs");
    const marker = el("marker", {
      id: "roadmap-arrowhead", markerWidth: 10, markerHeight: 10,
      refX: 8, refY: 4, orient: "auto", markerUnits: "userSpaceOnUse"
    });
    marker.appendChild(el("path", { d: "M0,0 L8,4 L0,8 Z", fill: "#94a3b8" }));
    defs.appendChild(marker);
    svg.appendChild(defs);

    const posMap = {};
    nodes.forEach((n, idx) => {
      const x = pad + idx * (nodeW + gapX);
      const y = pad;
      posMap[n.nodeId] = { x, y, node: n };
    });

    // Draw only the sequential connectors; prerequisite cross-links are intentionally omitted.
    nodes.slice(0, -1).forEach((n, idx) => {
      const from = posMap[n.nodeId];
      const to = posMap[nodes[idx + 1].nodeId];
      const y = from.y + nodeH / 2;
      svg.appendChild(el("path", {
        d: `M ${from.x + nodeW + 8} ${y} L ${to.x - 8} ${y}`,
        class: `roadmap-edge${n.completed && nodes[idx + 1].completed ? " is-complete" : ""}`,
        "marker-end": "url(#roadmap-arrowhead)"
      }));
    });

    nodes.forEach((n) => {
      const p = posMap[n.nodeId], done = Boolean(n.completed);
      const g = el("g", {
        class: "roadmap-node-btn", tabindex: "0", role: "button",
        "aria-pressed": String(done),
        "aria-label": `Open details for ${n.title}. ${done ? "Completed" : "Not completed"}`
      });
      g.appendChild(el("rect", {
        x:p.x, y:p.y, width:nodeW, height:nodeH, rx:12,
        fill:done ? "#ecfdf5" : "#ffffff",
        stroke:done ? "#10b981" : "#cbd5e1",
        "stroke-width":done ? 2.2 : 1.5
      }));
      g.appendChild(el("text", {
        x:p.x+16, y:p.y+23, "font-size":"11", "font-weight":"800",
        fill:done ? "#059669" : "#2563eb"
      }, `MILESTONE ${n.sequenceOrder || ""} · SEM ${n.semester || "-"}`));

      // Wrap from the first character and cap the preview at two lines.
      const title = String(n.title || "").trim();
      const maxChars = 29;
      const words = title.split(/\s+/);
      const lines = [];
      let line = "";
      words.forEach((word) => {
        const candidate = line ? `${line} ${word}` : word;
        if (candidate.length <= maxChars || !line) {
          line = candidate;
        } else {
          lines.push(line);
          line = word;
        }
      });
      if (line) lines.push(line);
      const previewLines = lines.slice(0, 2);
      if (lines.length > 2) {
        const last = previewLines[1] || "";
        previewLines[1] = `${last.slice(0, Math.max(0, maxChars - 1)).trimEnd()}…`;
      }
      previewLines.forEach((text, i) => {
        g.appendChild(el("text", {
          x:p.x+16, y:p.y+51+i*17, "font-size":"12.5",
          "font-weight":"750", fill:"#0f172a"
        }, text));
      });

      g.appendChild(el("text", {
        x:p.x+16, y:p.y+96, "font-size":"10.5", "font-weight":"650",
        fill:done ? "#059669" : "#64748b"
      }, done ? "✓ Completed · Open details" : "Open milestone details →"));

      const open = () => onOpenNode && onOpenNode(n);
      g.addEventListener("click", open);
      g.addEventListener("keydown", (e) => {
        if (e.key === "Enter" || e.key === " ") { e.preventDefault(); open(); }
      });
      svg.appendChild(g);
    });

    container.appendChild(svg);
  }

  window.EduCharts = {
    renderReadinessGauge,
    renderActivityChart,
    renderRubricRadar,
    renderMockTrendChart,
    renderAptitudeBarChart,
    renderRoadmapDag
  };
})();
