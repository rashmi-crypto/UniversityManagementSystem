/* Shared UI helpers: escaping, formatting, validators, modal, toast, CSV export */
(function () {
  function esc(v) {
    return String(v ?? "").replace(/[&<>"']/g, (c) => ({
      "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;"
    }[c]));
  }

  function currency(n) {
    const num = Number(n || 0);
    return "Rs. " + num.toLocaleString("en-IN", { maximumFractionDigits: 0 });
  }

  function grade(pct, anyFail) {
    if (anyFail) return "F";
    if (pct >= 90) return "A+";
    if (pct >= 80) return "A";
    if (pct >= 70) return "B+";
    if (pct >= 60) return "B";
    if (pct >= 50) return "C";
    if (pct >= 40) return "D";
    return "F";
  }

  function statusBadge(status) {
    const s = String(status || "");
    if (["Approved", "Present", "PASS"].includes(s)) return `<span class="badge badge-green">${esc(s)}</span>`;
    if (["Pending", "Late"].includes(s)) return `<span class="badge badge-amber">${esc(s)}</span>`;
    if (["Rejected", "Absent", "FAIL"].includes(s)) return `<span class="badge badge-red">${esc(s)}</span>`;
    return `<span class="badge badge-blue">${esc(s)}</span>`;
  }

  function validateEmail(v) { return /^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/.test(String(v || "").trim()); }
  function validatePhone(v) { return /^\d{10,12}$/.test(String(v || "").trim()); }
  function validateAadhar(v) { return /^\d{12}$/.test(String(v || "").trim()); }
  function validatePct(v) {
    const n = Number(v);
    return v !== "" && !Number.isNaN(n) && n >= 0 && n <= 100;
  }

  function toast(message, type = "success") {
    const root = document.getElementById("toast-root");
    const el = document.createElement("div");
    el.className = `toast ${type}`;
    el.textContent = message;
    root.appendChild(el);
    setTimeout(() => { el.remove(); }, 3200);
  }

  const modalRoot = document.getElementById("modal-root");
  const modalTitle = document.getElementById("modal-title");
  const modalBody = document.getElementById("modal-body");
  const modalFooter = document.getElementById("modal-footer");
  const modalDialog = document.getElementById("modal-dialog");

  function closeModal() {
    modalRoot.hidden = true;
    modalBody.innerHTML = "";
    modalFooter.innerHTML = "";
  }

  document.getElementById("modal-close").addEventListener("click", closeModal);
  modalRoot.addEventListener("click", (e) => {
    if (e.target === modalRoot) closeModal();
  });
  document.addEventListener("keydown", (e) => {
    if (e.key === "Escape" && !modalRoot.hidden) closeModal();
  });

  function openModal({ title, bodyHtml, buttons = [], maxWidth = "680px" }) {
    modalDialog.style.maxWidth = maxWidth;
    modalTitle.textContent = title;
    modalBody.innerHTML = bodyHtml;
    modalFooter.innerHTML = "";
    buttons.forEach((b) => {
      const btn = document.createElement("button");
      btn.type = "button";
      btn.className = `btn ${b.className || "btn-neutral"}`;
      btn.textContent = b.label;
      btn.addEventListener("click", () => b.onClick && b.onClick(closeModal));
      modalFooter.appendChild(btn);
    });
    modalRoot.hidden = false;
  }

  function exportCsv(filename, headers, rows) {
    const encode = (v) => {
      const s = String(v ?? "");
      return /[",\r\n]/.test(s) ? `"${s.replace(/"/g, '""')}"` : s;
    };
    const lines = [headers.map(encode).join(",")];
    rows.forEach((r) => lines.push(r.map(encode).join(",")));
    const blob = new Blob([lines.join("\r\n")], { type: "text/csv;charset=utf-8;" });
    const url = URL.createObjectURL(blob);
    const a = document.createElement("a");
    a.href = url;
    a.download = filename;
    a.click();
    URL.revokeObjectURL(url);
  }

  window.UMSUI = {
    esc, currency, grade, statusBadge,
    validateEmail, validatePhone, validateAadhar, validatePct,
    toast, openModal, closeModal, exportCsv
  };
})();
