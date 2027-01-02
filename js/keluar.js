// FUSIONIFY UI · keluar dengan tenang
// - Isian yang belum disimpan (<form data-jaga>): kalau orang pergi lewat tautan, ditanya dulu: simpan, buang, atau lanjut mengisi.
//   Tidak ada yang berubah = tidak ditanya. Menutup tab atau memuat ulang memakai peringatan bawaan browser (teksnya tidak bisa diganti).
// - Konfirmasi keluar akun hanya markup: <dialog class="modal tanya">, lihat templates/dashboard.html dan templates/auth/keluar.html.
// Dipanggil otomatis oleh initControls(). Hanya kolom yang punya atribut name yang dipantau.
//
// Menyimpan lewat JavaScript:
//   form.addEventListener("fy:simpan", (e) => e.detail.tunggu(simpanKeServer()));   // dipakai tombol "Simpan" di pertanyaan
//   await simpanKeServer(); sudahDisimpan(form);                                    // setelah tombol simpan biasa
// Tanpa pendengar fy:simpan, tombol itu mengirim form seperti biasa (form.requestSubmit()).
// SPA: if ((await tanyaSimpan(form)) !== "tetap") pindahHalaman();
// Event di form: fy:simpan { tunggu(janji) }, fy:berubah { berubah }.

import { kerjakan } from "./hidup.js";

const TEKS = {
  id: { judul: "Belum disimpan", isi: "Ada isian yang belum kamu simpan. Kalau pergi sekarang, isinya hilang.", simpan: "Simpan", buang: "Buang", tetap: "Lanjut mengisi", gagal: "Belum tersimpan. Coba lagi, atau lanjut mengisi dulu." },
  en: { judul: "Not saved yet", isi: "You have changes that are not saved. If you leave now, they are gone.", simpan: "Save", buang: "Discard", tetap: "Keep editing", gagal: "Not saved yet. Try again, or keep editing for now." },
};
const teks = (form, k) => form.dataset["label" + k[0].toUpperCase() + k.slice(1)] || TEKS[(form.closest("[lang]")?.getAttribute("lang") || "id").toLowerCase().startsWith("en") ? "en" : "id"][k];
const emit = (el, nama, detail) => el.dispatchEvent(new CustomEvent(nama, { bubbles: true, detail }));
const dijaga = new Set();

const potret = (form) => JSON.stringify([...new FormData(form)].map(([k, v]) => [k, typeof v === "string" ? v : `${v.name}:${v.size}`]));

/** true kalau ada isian yang berubah sejak terakhir disimpan */
export const adaPerubahan = (form) => !!form?._fyPotret && form.isConnected && form._fyPotret !== potret(form);

const sebelumPergi = (e) => { if ([...dijaga].some(adaPerubahan)) { e.preventDefault(); e.returnValue = ""; } };

// Peringatan bawaan browser hanya dipasang selama ada yang berubah, supaya tombol kembali tetap secepat biasanya (bfcache)
function periksa(form) {
  const kini = adaPerubahan(form);
  if (kini !== !!form._fyKotor) { form._fyKotor = kini; emit(form, "fy:berubah", { berubah: kini }); }
  const ada = [...dijaga].some((f) => f._fyKotor && f.isConnected);
  removeEventListener("beforeunload", sebelumPergi);
  if (ada) addEventListener("beforeunload", sebelumPergi);
}

/** Panggil setelah data benar-benar tersimpan. Kalau orangnya tadi mau pergi, perjalanannya dilanjutkan. */
export function sudahDisimpan(form) {
  if (!form?._fyPotret) return;
  form._fyPotret = potret(form); periksa(form);
  const lanjut = form._fyLanjut; form._fyLanjut = null; lanjut?.();
}

/** Mulai menjaga satu form. Isinya sekarang dianggap sudah tersimpan. */
export function jagaIsian(form) {
  if (!form || form._fyPotret) return;
  form._fyPotret = potret(form); dijaga.add(form);
  const ubah = () => { form._fyLanjut = null; periksa(form); };
  form.addEventListener("input", ubah); form.addEventListener("change", ubah);
  form.addEventListener("reset", () => setTimeout(() => periksa(form)));
}

/**
 * Tanya kalau ada yang belum disimpan.
 * "bersih" = tidak ada yang berubah, "simpan" = sudah tersimpan, "buang" = boleh dibuang, "tetap" = jangan pergi.
 * [lanjut] dijalankan nanti kalau formnya ternyata disimpan lewat kirim biasa (sudahDisimpan).
 */
export function tanyaSimpan(form, lanjut) {
  if (!adaPerubahan(form)) return Promise.resolve("bersih");
  if (form._fyTanya) return form._fyTanya;
  const pembuka = document.activeElement;
  const d = document.createElement("dialog");
  d.className = "modal tanya"; d.setAttribute("aria-labelledby", "fy-tanya-t"); d.setAttribute("aria-describedby", "fy-tanya-d"); d.setAttribute("data-lenis-prevent", "");
  d.innerHTML = '<div class="m-body"><h2 id="fy-tanya-t"></h2><p id="fy-tanya-d"></p><p class="tanya-galat" role="alert"></p></div><div class="m-foot"><button type="button" class="btn" value="simpan"></button><button type="button" class="btn ghost" value="tetap"></button><button type="button" class="btn polos" value="buang"></button></div>';
  const q = (s) => d.querySelector(s);
  q("h2").textContent = teks(form, "judul"); q("#fy-tanya-d").textContent = teks(form, "isi");
  const [simpan, tetap, buang] = ["simpan", "tetap", "buang"].map((k) => { const b = q(`[value="${k}"]`); b.textContent = teks(form, k); return b; });
  if (form.dataset.maskot) { const g = new Image(337, 420); g.alt = ""; g.src = form.dataset.maskot; q(".m-body").prepend(g); }
  const janji = new Promise((selesai) => {
    let hasil = "tetap";
    const tutup = (h) => { hasil = h; d.close(); };
    d.addEventListener("cancel", (e) => { if (simpan.getAttribute("aria-busy") === "true") e.preventDefault(); });
    d.addEventListener("click", (e) => { if (e.target === d && simpan.getAttribute("aria-busy") !== "true") tutup("tetap"); });
    d.addEventListener("close", () => { d.remove(); form._fyTanya = null; if (hasil === "tetap") pembuka?.focus?.(); selesai(hasil); });
    tetap.addEventListener("click", () => tutup("tetap"));
    buang.addEventListener("click", () => { form._fyPotret = potret(form); periksa(form); tutup("buang"); });
    simpan.addEventListener("click", async () => {
      let tugas = null; q(".tanya-galat").textContent = "";
      emit(form, "fy:simpan", { tunggu: (p) => { tugas = Promise.resolve(p); } });
      if (!tugas) { form._fyLanjut = lanjut || null; tutup("tetap"); form.requestSubmit(); return; }
      tetap.disabled = buang.disabled = true;
      try {
        await kerjakan(simpan, async () => { if ((await tugas) === false) throw new Error("belum tersimpan"); });
        form._fyPotret = potret(form); periksa(form); tutup("simpan");
      } catch { q(".tanya-galat").textContent = teks(form, "gagal"); tetap.disabled = buang.disabled = false; simpan.focus(); }
    });
  });
  form._fyTanya = janji;
  document.body.append(d); d.showModal(); tetap.focus();
  return janji;
}

// Klik tautan ke halaman lain di tab yang sama
function cegatTautan(e) {
  if (e.defaultPrevented || e.button !== 0 || e.metaKey || e.ctrlKey || e.shiftKey || e.altKey) return;
  const a = e.target.closest?.("a[href]");
  if (!a || a._fyBoleh || a.hasAttribute("download") || a.dataset.openModal || (a.target && a.target !== "_self")) return;
  const u = new URL(a.href, location.href);
  if (!/^https?:$/.test(u.protocol) || (u.hash && u.href.split("#")[0] === location.href.split("#")[0]) || a.getAttribute("href") === "#") return;
  const form = [...dijaga].find(adaPerubahan);
  if (!form) return;
  e.preventDefault(); e.stopPropagation();
  const pergi = () => { a._fyBoleh = true; a.click(); a._fyBoleh = false; };
  tanyaSimpan(form, pergi).then((h) => { if (h !== "tetap") pergi(); });
}

export function initKeluar(root = document) {
  root.querySelectorAll("form[data-jaga]").forEach(jagaIsian);
  if (document._fyKeluar) return;
  document._fyKeluar = true;
  document.addEventListener("click", cegatTautan, true);
  // Form yang benar-benar dikirim ke server meninggalkan halaman, jadi tidak perlu diperingatkan
  addEventListener("submit", (e) => { if (!e.defaultPrevented && dijaga.has(e.target)) { e.target._fyPotret = potret(e.target); periksa(e.target); } });
}
