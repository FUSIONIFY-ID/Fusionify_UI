// FUSIONIFY UI · hidup.js
// Gerak "Stiker Hidup" (css/hidup.css). Tanpa dependensi. initHidup() dipanggil otomatis oleh initControls().
//
//   import { kerjakan, titik, lepaskan, isiSegel } from "./fusionify-ui/js/hidup.js";
//
//   // Tombol bekerja: menempel rata, segel menghitung, titik mengantar hasilnya
//   btn.onclick = () => kerjakan(btn, async (maju) => { await simpan(); return barisBaru; });
//   //   maju(3, 8) = langkah 3 dari 8 (boleh tidak dipanggil: segel berputar sendiri)
//   //   kalau tugas mengembalikan elemen, titik mendarat di elemen itu lalu pulang ke judul
//
// Atribut:
// - [data-titik]  wadah satu layar (mis. <main data-titik>). Rumah titik = .dot pertama di h1/h2 dalam wadah.
//                 Otomatis: titik ikut kolom yang difokus, merah di kolom aria-invalid.
// - [data-segel="0..12"] atau [data-segel="87" data-dari="200"] pada .segel-hitung. Ubah atributnya, gambarnya ikut.
// - [data-lepas]  baris yang bisa dibuang: geser ke kanan, atau tombol [data-lepas-tombol] di dalamnya (tombol wajib ada, geser hanya jalan pintas).
//                 data-nama (wajib, dibaca pembaca layar), data-detik (bawaan 12).
//                 Event: fy:lepas (bisa dibatalkan), fy:tempel (dikembalikan), fy:hapus { segera } (waktu habis: hapus di server).
//                 React/Vue: di fy:hapus panggil e.preventDefault(), lalu buang barisnya dari state. Tanpa itu kit yang
//                 membuang elemennya dan kerangka kehilangan jejak.
// - <html data-hidup>  menyalakan stiker penanda di tab, segmen, dan menu, serta gaya sakelar dan centang.
// Teks: data-label-lepas ("{nama} dilepas") dan data-label-tempel ("Tempel lagi").

import { cekLisensi } from "./lisensi.js";

const $ = (s, r = document) => r.querySelector(s);
const $$ = (s, r = document) => Array.from(r.querySelectorAll(s));
const geserkan = (v) => document.documentElement.classList.toggle("fy-geser", v);
const reduce = () => matchMedia("(prefers-reduced-motion: reduce)").matches;
const once = (el, key) => { if (el[key]) return false; el[key] = true; return true; };
const tunggu = (ms) => new Promise((r) => setTimeout(r, reduce() ? 0 : ms));
const TEKS = {
  id: { lepas: (n) => `${n} dilepas`, tempel: "Tempel lagi", sisa: (n, d) => `${n} dilepas. Tombol Tempel lagi tersedia ${d} detik.`, balik: (n) => `${n} ditempel lagi`, ini: "Baris ini" },
  en: { lepas: (n) => `${n} removed`, tempel: "Put it back", sisa: (n, d) => `${n} removed. Put it back is available for ${d} seconds.`, balik: (n) => `${n} is back`, ini: "This row" },
};
const teks = (el) => TEKS[((el?.closest?.("[lang]") || document.documentElement).getAttribute("lang") || "id").toLowerCase().startsWith("en") ? "en" : "id"];

/* ---------- Kabar untuk pembaca layar ---------- */
let kabarEl = null;
function kabar(t) {
  if (!kabarEl?.isConnected) { kabarEl = document.createElement("div"); kabarEl.className = "sr-only"; kabarEl.setAttribute("role", "status"); document.body.append(kabarEl); }
  kabarEl.textContent = t;
}

/* =========================================================
   SEGEL
   ========================================================= */
const KELOPAK = Array.from({ length: 12 }, (_, i) => { const a = ((i * 30 - 75) * Math.PI) / 180; return [+(50 + 36 * Math.cos(a)).toFixed(2), +(50 + 36 * Math.sin(a)).toFixed(2)]; });
/** SVG segel dengan n kelopak terisi (0 sampai 12), mulai dari arah jam 12. Aman dipakai di server. */
export const segelSvg = (n = 0) => `<svg viewBox="0 0 100 100" aria-hidden="true" focusable="false">${KELOPAK.map(([x, y], i) => `<circle class="k${i < n ? " isi" : ""}" cx="${x}" cy="${y}" r="11"/>`).join("")}<circle class="tengah" cx="50" cy="50" r="29"/></svg>`;
/** Nilai jadi jumlah kelopak. Sudah mulai = minimal 1, dan 12 hanya kalau benar-benar selesai. */
export function kelopak(nilai, dari = 12) {
  const v = Number(nilai), d = Number(dari);
  if (!(v > 0) || !(d > 0)) return 0;
  return v >= d ? 12 : Math.max(1, Math.min(11, Math.floor((v / d) * 12)));
}
/** Isi n kelopak pada elemen .segel-hitung */
export function isiSegel(el, n) { $$(".k", el).forEach((k, i) => k.classList.toggle("isi", i < n)); }
function buatSegel(n = 0) { const s = document.createElement("span"); s.className = "segel-hitung"; s.setAttribute("aria-hidden", "true"); s.innerHTML = segelSvg(n); return s; }

function initSegel(el) {
  if (!once(el, "_fySegel")) return;
  const tulis = () => {
    const dari = Number(el.dataset.dari) || 12, v = Math.max(0, Math.min(dari, Number(el.dataset.segel) || 0));
    if (!$("svg", el)) el.innerHTML = segelSvg();
    isiSegel(el, kelopak(v, dari));
    if (el.getAttribute("role") === "progressbar") { el.setAttribute("aria-valuemin", "0"); el.setAttribute("aria-valuemax", String(dari)); el.setAttribute("aria-valuenow", String(v)); }
    else if (!el.hasAttribute("role")) el.setAttribute("aria-hidden", "true");
  };
  tulis();
  new MutationObserver(tulis).observe(el, { attributes: true, attributeFilter: ["data-segel", "data-dari"] });
}

/* =========================================================
   TITIK
   ========================================================= */
// Posisi tinta titik: .dot berupa huruf "." (diukur dari metrik hurufnya) atau bulatan kosong (tengah elemen)
function pusatRumah(dot) {
  const r = dot.getBoundingClientRect();
  if (dot.textContent.trim() !== ".") return { x: r.left + r.width / 2, y: r.top + r.height / 2, d: Math.min(r.width, r.height) };
  const s = getComputedStyle(dot), c = document.createElement("canvas").getContext("2d");
  c.font = `${s.fontWeight} ${s.fontSize} ${s.fontFamily}`;
  const m = c.measureText(".");
  const d = m.actualBoundingBoxAscent + m.actualBoundingBoxDescent;
  return { x: r.left + (m.actualBoundingBoxRight - m.actualBoundingBoxLeft) / 2, y: r.bottom - m.fontBoundingBoxDescent - m.actualBoundingBoxAscent + d / 2, d };
}
// Kolom form: titik duduk di akhir labelnya, seperti titik di akhir judul, jadi tidak menutupi isi atau ikon di kolom
function pusatTujuan(el) {
  if (el.matches("input:not([type=checkbox], [type=radio]), select, textarea")) {
    const label = el.labels?.[0], sumber = label && ($(":scope > span", label) || label);
    const jalan = sumber && document.createTreeWalker(sumber, NodeFilter.SHOW_TEXT, { acceptNode: (n) => (n.data.trim() && !n.parentElement.closest(".combo, select, .sr-only") ? 1 : 2) });
    const huruf = jalan?.nextNode();
    if (huruf) {
      const rg = document.createRange(); rg.selectNodeContents(huruf);
      const k = [...rg.getClientRects()].filter((r) => r.width > 0).pop();
      if (k) return { x: k.right + k.height * 0.5, y: k.bottom - k.height * 0.3, s: 0.75 };
    }
  }
  const t = $(".segel-hitung", el) || el, r = t.getBoundingClientRect();
  return { x: r.left + r.width / 2, y: r.top + r.height / 2, s: t === el ? 1 : 0.6 };
}

function buatTitik(wadah) {
  const el = document.createElement("i");
  el.className = "titik-jalan"; el.hidden = true; el.setAttribute("aria-hidden", "true");
  wadah.append(el);
  let tujuan = null, kini = null, anim = null, urutan = 0;
  const rumah = () => $("h1 .dot, h2 .dot", wadah);
  const lokal = (p) => { const r = wadah.getBoundingClientRect(); return { x: p.x - r.left - wadah.clientLeft + wadah.scrollLeft, y: p.y - r.top - wadah.clientTop + wadah.scrollTop, s: p.s }; };
  const posRumah = () => { const d = rumah(); if (!d) return null; const p = pusatRumah(d); return lokal({ ...p, s: p.d / (el.offsetWidth || 12) }); };
  const css = (p) => `translate(${p.x}px, ${p.y}px) scale(${p.s})`;
  const diam = () => { el.hidden = true; rumah()?.classList.remove("pergi"); kini = null; tujuan = null; };
  async function terbang(p) {
    const no = ++urutan;
    if (!kini) { el.hidden = false; kini = posRumah() || { ...p, s: 0 }; rumah()?.classList.add("pergi"); }
    const a = kini; kini = p;
    anim?.cancel();
    el.style.transform = css(p);
    if (reduce()) return true;
    const jarak = Math.hypot(p.x - a.x, p.y - a.y), naik = Math.min(90, 20 + jarak * 0.2);
    anim = el.animate(Array.from({ length: 13 }, (_, i) => { const t = i / 12, b = Math.sin(t * Math.PI); return { transform: css({ x: a.x + (p.x - a.x) * t, y: a.y + (p.y - a.y) * t - b * naik, s: a.s + (p.s - a.s) * t + b * 0.45 }) }; }), { duration: Math.min(520, 260 + jarak * 0.35), easing: "cubic-bezier(0.45, 0.05, 0.35, 1)" });
    try { await anim.finished; } catch { /* dibatalkan gerak berikutnya */ }
    return no === urutan;
  }
  const api = {
    /** Titik pergi ke elemen ini (kolom form: ke akhir labelnya) */
    ke(t) { tujuan = t; el.classList.toggle("di-segel", !!$(".segel-hitung", t)); return terbang(lokal(pusatTujuan(t))); },
    /** Kembali jadi titik di akhir judul */
    async pulang() {
      el.classList.remove("galat", "di-segel");
      if (!kini) return true;
      tujuan = null;
      const p = posRumah(), sampai = await terbang(p || { ...kini, s: 0 });
      if (sampai) diam();
      return sampai;
    },
    /** Merah dan diam di elemen ini sampai beres() */
    galat(t) { el.classList.add("galat"); return api.ke(t); },
    beres() { el.classList.remove("galat"); },
    get salah() { return el.classList.contains("galat"); },
    get di() { return tujuan; },
  };
  // Tata letak berubah (putar layar, huruf selesai dimuat, pesan error muncul): titik ikut pindah tanpa animasi
  new ResizeObserver(() => requestAnimationFrame(() => { if (tujuan?.isConnected && anim?.playState !== "running") { kini = lokal(pusatTujuan(tujuan)); el.style.transform = css(kini); } })).observe(wadah);

  const kolom = (t) => t instanceof Element && t.matches("input:not([type=checkbox], [type=radio], [type=range], [type=search], [type=hidden]), select:not(.combo-asli), textarea") && !t.closest("dialog:not([data-titik])");
  const asli = (t) => (t.hasAttribute("data-fy-bantu") ? t.parentElement.querySelector("select") || t : t);
  let sibuk = false;
  api.sibuk = (v) => { sibuk = v; };
  wadah.addEventListener("focusin", (e) => {
    if (sibuk || !kolom(e.target)) return;
    const t = asli(e.target);
    if (t.getAttribute("aria-invalid") === "true") api.galat(t); else { api.beres(); api.ke(t); }
  });
  wadah.addEventListener("focusout", () => setTimeout(() => { if (!sibuk && !api.salah && tujuan && !(wadah.contains(document.activeElement) && kolom(document.activeElement))) api.pulang(); }));
  new MutationObserver((m) => {
    if (sibuk) return;
    const baru = m.map((x) => x.target).find((t) => t.getAttribute("aria-invalid") === "true" && !t.hasAttribute("data-fy-bantu"));
    if (baru) { if (!api.salah) api.galat($('[aria-invalid="true"]:not([data-fy-bantu])', wadah) || baru); }
    else if (api.salah && tujuan?.getAttribute("aria-invalid") !== "true") {
      const lain = $('[aria-invalid="true"]:not([data-fy-bantu])', wadah);
      if (lain && !wadah.contains(document.activeElement)) api.galat(lain); else { api.beres(); if (!kolom(document.activeElement)) api.pulang(); }
    }
  }).observe(wadah, { subtree: true, attributes: true, attributeFilter: ["aria-invalid"] });
  return api;
}
/** Titik milik layar tempat elemen ini berada, atau null kalau tidak ada [data-titik] */
export function titik(el) { const w = el?.closest?.("[data-titik]"); if (!w) return null; return (w._fyTitik ??= buatTitik(w)); }

/* =========================================================
   TOMBOL BEKERJA
   ========================================================= */
/** Jalankan tugas dari sebuah tombol. Mengembalikan hasil tugas; kalau gagal, error diteruskan dan titik jadi merah di tombol. */
export async function kerjakan(btn, tugas) {
  if (btn.getAttribute("aria-busy") === "true") return undefined;
  const t = titik(btn), s = buatSegel();
  let n = 0, pasti = false, jam = 0;
  btn.setAttribute("aria-busy", "true"); btn.classList.add("tempel"); btn.prepend(s);
  t?.sibuk(true); t?.beres();
  const halangi = (e) => { e.preventDefault(); e.stopImmediatePropagation(); };
  btn.addEventListener("click", halangi, true);
  const maju = (nilai, dari) => { pasti = true; clearInterval(jam); isiSegel(s, kelopak(nilai, dari)); };
  // Lama proses tidak diketahui: kelopak terisi berputar, tidak pura-pura tahu persennya
  if (!reduce()) jam = setInterval(() => { n = (n + 1) % 13; isiSegel(s, n); }, 110);
  const bersih = () => { clearInterval(jam); s.remove(); btn.classList.remove("tempel"); btn.removeAttribute("aria-busy"); btn.removeEventListener("click", halangi, true); t?.sibuk(false); };
  try {
    const datang = t?.ke(btn);
    const hasil = await tugas(maju);
    await datang;
    clearInterval(jam); isiSegel(s, 12); await tunggu(pasti ? 120 : 200);
    const el = hasil instanceof Element ? hasil : null;
    if (el && el.isConnected) { if (t) await t.ke($("b, strong, h3, h4", el) || el); await menempel(el); await tunggu(250); }
    bersih(); t?.pulang();
    return hasil;
  } catch (e) { bersih(); t?.galat(btn); throw e; }
}
function menempel(el) { return reduce() ? null : el.animate([{ transform: "translateY(-18px) scale(1.06) rotate(-2deg)", opacity: 0.2 }, { transform: "scale(0.98)", opacity: 1, offset: 0.6 }, { transform: "none" }], { duration: 340, easing: "ease-out" }).finished.catch(() => {}); }

/* =========================================================
   LEPAS DAN TEMPEL LAGI
   ========================================================= */
const menunggu = new Set();
/** Lepas satu baris. dx = posisi geser saat dilepas. */
export async function lepaskan(el, dx = 0) {
  if (el._fyLepas) return;
  const T = teks(el), nama = el.dataset.nama || T.ini;
  if (!el.dispatchEvent(new CustomEvent("fy:lepas", { bubbles: true, cancelable: true, detail: { nama } }))) { el.style.transform = ""; geserkan(false); return; }
  el._fyLepas = true;
  const fokus = el.contains(document.activeElement);
  const arah = `translateX(${dx}px) rotate(${dx / 28}deg)`;
  geserkan(true);
  if (!reduce()) await el.animate([{ transform: arah, opacity: 1 }, { transform: `translateX(${dx + 50}px) rotate(7deg)`, opacity: 1, offset: 0.45 }, { transform: `translateX(${dx + 260}px) translateY(-30px) rotate(16deg)`, opacity: 0 }], { duration: 380, easing: "ease-in" }).finished.catch(() => {});
  el.style.transform = ""; geserkan(false);
  // Baris asli hanya disembunyikan, tidak dibuang: React dan kerangka lain tetap memegang elemennya
  const jenis = el.tagName === "TR" ? "tr" : el.tagName === "LI" ? "li" : "div";
  const wadah = document.createElement(jenis), alas = getComputedStyle(el).getPropertyValue("--alas");
  if (alas) wadah.style.setProperty("--alas", alas);
  let isi = wadah;
  if (jenis === "tr") { isi = document.createElement("td"); isi.className = "bekas-sel"; isi.colSpan = Math.max(1, [...el.cells].reduce((a, c) => a + c.colSpan, 0)); wadah.append(isi); }
  const b = document.createElement("div"); b.className = "bekas";
  const s = buatSegel(12), t = document.createElement("span"), tombol = document.createElement("button");
  t.textContent = (el.dataset.labelLepas || "").replace("{nama}", nama) || T.lepas(nama);
  tombol.type = "button"; tombol.textContent = el.dataset.labelTempel || T.tempel;
  tombol.setAttribute("aria-label", `${tombol.textContent}: ${nama}`);
  b.append(s, t, tombol); isi.append(b);
  const detik = Math.max(5, Number(el.dataset.detik) || 12);
  el.hidden = true; el.after(wadah);
  if (fokus) tombol.focus();
  kabar(T.sisa(nama, detik));
  let sisa = detik * 10, jeda = false, jam = 0;
  const selesai = (segera) => { clearInterval(jam); menunggu.delete(selesai); const buang = el.dispatchEvent(new CustomEvent("fy:hapus", { bubbles: true, cancelable: true, detail: { nama, segera } })); const f = wadah.contains(document.activeElement); const tetangga = wadah.nextElementSibling || wadah.previousElementSibling; wadah.remove(); if (f) $("a, button, input", tetangga || document)?.focus(); if (buang && !segera) el.remove(); };
  menunggu.add(selesai);
  wadah.addEventListener("pointerenter", () => (jeda = true));
  wadah.addEventListener("pointerleave", () => (jeda = false));
  // Hitungan berhenti selama kursor atau fokus ada di sini, dan saat tab tidak terlihat
  jam = setInterval(() => {
    if (jeda || document.hidden || wadah.contains(document.activeElement)) return;
    sisa -= 1; isiSegel(s, Math.ceil((sisa / (detik * 10)) * 12));
    if (sisa <= 0) selesai(false);
  }, 100);
  tombol.addEventListener("click", () => {
    clearInterval(jam); menunggu.delete(selesai); el._fyLepas = false; el.hidden = false; wadah.remove();
    menempel(el); kabar(T.balik(nama));
    ($("[data-lepas-tombol]", el) || $("a, button", el) || el).focus?.();
    el.dispatchEvent(new CustomEvent("fy:tempel", { bubbles: true, detail: { nama } }));
  });
}
function initLepas(el) {
  if (!once(el, "_fyLepasInit")) return;
  $$("[data-lepas-tombol]", el).forEach((b) => b.addEventListener("click", (e) => { e.preventDefault(); e.stopPropagation(); lepaskan(el); }));
  $$("a, img", el).forEach((a) => (a.draggable = false));
  if (el.tagName === "TR") return; // tabel digeser menyamping di HP, jadi barisnya hanya lewat tombol
  let x0 = null, y0 = 0, dx = 0, geser = false;
  const ubah = (v) => (el.style.transform = v ? `translateX(${v}px) rotate(${v / 28}deg)` : "");
  el.addEventListener("pointerdown", (e) => { if (e.button || el._fyLepas || e.target.closest("button, input, select, textarea, label")) return; x0 = e.clientX; y0 = e.clientY; dx = 0; geser = false; });
  el.addEventListener("pointermove", (e) => {
    if (x0 === null) return;
    dx = Math.max(0, e.clientX - x0);
    if (!geser) { if (dx < 8 || dx < Math.abs(e.clientY - y0)) return; geser = true; getSelection()?.removeAllRanges(); el.setPointerCapture(e.pointerId); el.classList.add("tarik"); geserkan(true); }
    ubah(dx);
  });
  el.addEventListener("dragstart", (e) => e.preventDefault()); // teks yang sedang dipilih jangan ikut terseret browser
  const lepasTangan = (e) => {
    if (x0 === null) return;
    x0 = null; el.classList.remove("tarik");
    if (!geser) return;
    setTimeout(() => (geser = false));
    if (e.type === "pointerup" && dx > Math.min(el.offsetWidth * 0.32, 180)) { lepaskan(el, dx); return; }
    const dari = el.style.transform; ubah(0); geserkan(false);
    if (!reduce()) el.animate([{ transform: dari }, { transform: "none" }], { duration: 300, easing: "cubic-bezier(0.34, 1.56, 0.64, 1)" });
  };
  el.addEventListener("pointerup", lepasTangan);
  el.addEventListener("pointercancel", lepasTangan);
  el.addEventListener("click", (e) => { if (geser) { e.preventDefault(); e.stopPropagation(); } }, true); // habis digeser bukan klik
}

/* =========================================================
   STIKER PENANDA di tab, segmen, dan menu (<html data-hidup>)
   ========================================================= */
const PENANDA = [
  [".tabs [role='tablist']", "[role='tab'][aria-selected='true']"],
  [".segment", "input:checked + span"],
  [".navbar", "[aria-current='page'] .ico"],
  [".rail-nav", "[aria-current='page'] .ico"],
  [".side-nav", "a[aria-current='page']"],
];
function initPenanda(w, cari) {
  if (!once(w, "_fyPenanda")) return;
  const p = document.createElement("span"), bekas = document.createElement("span");
  p.className = "penanda"; bekas.className = "penanda-bekas";
  for (const x of [p, bekas]) x.setAttribute("aria-hidden", "true");
  let lama = null, kini = null;
  const ukur = (a) => { const r = a.getBoundingClientRect(), o = w.getBoundingClientRect(); return { a, x: r.left - o.left - w.clientLeft + w.scrollLeft, y: r.top - o.top - w.clientTop + w.scrollTop, w: r.width, h: r.height, r: getComputedStyle(a).borderRadius }; };
  const pasang = (el, m) => { el.style.width = m.w + "px"; el.style.height = m.h + "px"; el.style.borderRadius = m.r; el.style.transform = `translate(${m.x}px, ${m.y}px)`; };
  const perbarui = (gerak) => {
    const a = $(cari, w);
    p.hidden = bekas.hidden = !a || !a.offsetWidth;
    if (p.hidden) { kini = null; return; }
    const m = ukur(a);
    lama = kini; kini = m; pasang(p, m);
    if (!gerak || !lama || lama.a === a || reduce()) return;
    pasang(bekas, lama);
    bekas.animate([{ opacity: 1 }, { opacity: 1, offset: 0.7 }, { opacity: 0 }], { duration: 620 });
    const d = `translate(${lama.x}px, ${lama.y}px)`, k = `translate(${m.x}px, ${m.y}px)`;
    p.animate([{ transform: `${d} scale(${lama.w / m.w}, ${lama.h / m.h})` }, { transform: `${d} scale(1.08) rotate(-3deg)`, offset: 0.25 }, { transform: `${k} scale(1.08) rotate(2deg)`, offset: 0.75 }, { transform: k }], { duration: 400, easing: "ease-in-out" });
  };
  w.append(bekas, p);
  w.classList.add("ada-penanda");
  perbarui(false);
  new ResizeObserver(() => requestAnimationFrame(() => perbarui(false))).observe(w);
  document.fonts?.ready.then(() => perbarui(false));
  new MutationObserver(() => perbarui(true)).observe(w, { subtree: true, attributes: true, attributeFilter: ["aria-selected", "aria-current"] });
  w.addEventListener("change", () => perbarui(true));
}

export function initHidup(root = document) {
  if (!cekLisensi()) return;
  $$("[data-segel]", root).forEach(initSegel);
  $$("[data-lepas]", root).forEach(initLepas);
  $$("[data-titik]", root).forEach((w) => titik(w));
  if (document.documentElement.hasAttribute("data-hidup")) PENANDA.forEach(([s, cari]) => $$(s, root).forEach((w) => initPenanda(w, cari)));
  // Halaman ditutup saat masih ada bekas: beri tahu aplikasi supaya penghapusannya dikirim (navigator.sendBeacon)
  if (root === document && once(document, "_fyHidup")) addEventListener("pagehide", (e) => { if (!e.persisted) [...menunggu].forEach((f) => f(true)); });
}
