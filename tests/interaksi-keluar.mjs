// FUSIONIFY UI · uji otomatis (keluar akun dan isian yang belum disimpan). Dijalankan oleh tests/run.mjs
import { chromium, firefox, webkit } from "playwright";
import { BASE, AXE } from "./_env.mjs";
const b = await { chromium, firefox, webkit }[process.env.FY_MESIN || "chromium"].launch();
let ok = 0, bad = 0; const T = (n, c) => { c ? ok++ : (bad++, console.log("FAIL", n)); };
const errs = [], F = process.env.FY_FOTO;
const buka = async (hal, w = 1280, h = 900, gelap = false, lain = {}) => {
  const c = await b.newContext({ viewport: { width: w, height: h }, colorScheme: gelap ? "dark" : "light", reducedMotion: "reduce", ...lain });
  const p = await c.newPage(); p.on("pageerror", (e) => errs.push(e.message)); await p.goto(BASE + "templates/" + hal, { waitUntil: "load" }); await p.waitForTimeout(300); return { c, p };
};
const axe = async (p, n) => { await p.evaluate(AXE); const v = await p.evaluate(() => axe.run("dialog[open]", { runOnly: ["wcag2a", "wcag2aa", "wcag21aa"] }).then((r) => r.violations.map((x) => x.id + " " + x.nodes[0].html.slice(0, 90)))); T(`${n} axe ${v}`, v.length === 0); };
const terbuka = (p) => p.evaluate(() => !!document.querySelector("dialog.tanya[open]"));

// Keluar akun: dashboard dan admin, dari menu dan dari palet
for (const hal of ["dashboard.html", "admin.html"]) {
  const { c, p } = await buka(hal);
  await p.click(".user-chip"); await p.click('.menu [data-open-modal="keluar"]');
  T(hal + " bertanya, tidak langsung keluar", await p.isVisible("#keluar") && p.url().endsWith(hal));
  await axe(p, hal); if (F) await p.screenshot({ path: `${F}/keluar-${hal}.png` });
  await p.keyboard.press("Escape"); T(hal + " Esc = tetap di sini", !(await terbuka(p)) && p.url().endsWith(hal));
  T(hal + " fokus kembali ke menu akun", await p.evaluate(() => document.activeElement?.classList.contains("user-chip")));
  await p.click("[data-open-palet]"); await p.keyboard.type("logout"); await p.keyboard.press("Enter"); T(hal + " dari palet", await p.isVisible("#keluar"));
  await p.click('#keluar .btn:has-text("Tetap di sini")'); T(hal + " tetap di sini", !(await terbuka(p)));
  await p.click(".user-chip"); await p.click('.menu [data-open-modal="keluar"]'); await p.click("#keluar a.btn"); await p.waitForURL("**/auth/keluar.html");
  T(hal + " sampai di halaman pamit", (await p.textContent("h1")).includes("sudah keluar")); await c.close();
}
{ // tanpa JavaScript menu keluar tetap berfungsi
  const { c, p } = await buka("dashboard.html", 1280, 900, false, { javaScriptEnabled: false });
  T("tanpa JS tautannya asli", (await p.getAttribute('.menu a[data-open-modal="keluar"]', "href")) === "auth/keluar.html"); await c.close();
}

// Isian yang belum disimpan
const isi = '#form-jaga [name="toko"]', pergi = "#jaga-pergi";
{ const { c, p } = await buka("komponen.html");
  await p.click(pergi); await p.waitForURL("**/keluar.html"); T("tidak ada yang berubah = tidak ditanya", true); await c.close(); }
{ const { c, p } = await buka("komponen.html");
  await p.fill(isi, "Toko Baru"); T("ditandai berubah", await p.evaluate(() => document.getElementById("form-jaga")._fyKotor));
  await p.fill(isi, "Toko Contoh"); await p.click(pergi); await p.waitForURL("**/keluar.html"); T("diketik lalu dikembalikan = tidak ditanya", true); await c.close(); }
{ const { c, p } = await buka("komponen.html");
  await p.fill(isi, "Toko Baru"); await p.click(pergi);
  T("ditanya, belum pergi", await terbuka(p) && p.url().endsWith("komponen.html")); await axe(p, "belum disimpan"); if (F) await p.screenshot({ path: `${F}/belum-laptop.png` });
  T("fokus di pilihan aman", await p.evaluate(() => document.activeElement.value === "tetap"));
  await p.keyboard.press("Enter"); T("lanjut mengisi", !(await terbuka(p)) && (await p.inputValue(isi)) === "Toko Baru");
  await p.click(pergi); await p.click('dialog.tanya [value="simpan"]'); await p.waitForURL("**/keluar.html"); T("simpan lalu pergi", true); await c.close(); }
{ const { c, p } = await buka("komponen.html"); let tanyaBrowser = 0; p.on("dialog", (d) => { tanyaBrowser++; d.accept(); });
  await p.fill(isi, "Toko Baru"); await p.click(pergi); await p.click('dialog.tanya [value="buang"]'); await p.waitForURL("**/keluar.html"); T("buang lalu pergi, tidak ditanya dua kali", tanyaBrowser === 0); await c.close(); }
{ const { c, p } = await buka("komponen.html");
  await p.evaluate(() => document.getElementById("form-jaga").addEventListener("fy:simpan", (e) => { e.stopImmediatePropagation(); e.detail.tunggu(Promise.resolve(false)); }, true));
  await p.fill(isi, "Toko Baru"); await p.click(pergi);
  await p.evaluate(() => { const f = document.getElementById("form-jaga"); window.addEventListener("fy:simpan", (e) => { e.stopPropagation(); e.detail.tunggu(Promise.reject(new Error("putus"))); }, true); });
  await p.click('dialog.tanya [value="simpan"]'); await p.waitForFunction(() => document.querySelector(".tanya-galat")?.textContent);
  T("gagal simpan = tetap di sini dengan pesan", p.url().endsWith("komponen.html") && await terbuka(p) && !(await p.isDisabled('dialog.tanya [value="buang"]')));
  T("gagal simpan tidak dianggap bersih", await p.evaluate(() => document.getElementById("form-jaga")._fyKotor)); if (F) await p.screenshot({ path: `${F}/belum-gagal.png` }); await c.close(); }
{ const { c, p } = await buka("komponen.html");
  await p.fill(isi, "Toko Baru"); await p.click('#form-jaga [type="submit"]'); await p.waitForFunction(() => !document.getElementById("form-jaga")._fyKotor);
  await p.click(pergi); await p.waitForURL("**/keluar.html"); T("sudah disimpan lewat tombol biasa = tidak ditanya", true); await c.close(); }
{ // form biasa tanpa JavaScript penyimpan: tombol Simpan mengirim formnya; isian yang salah tidak boleh ikut pergi
  const { c, p } = await buka("auth/keluar.html");
  await p.evaluate(async () => {
    document.getElementById("main").insertAdjacentHTML("beforeend", '<form id="biasa" data-jaga lang="en"><input name="a" required value="x"></form><a id="ke" href="masuk.html">ke</a>');
    const m = await import(new URL("../../js/keluar.js", location.href)); m.jagaIsian(document.getElementById("biasa")); window.kel = m;
    document.getElementById("biasa").addEventListener("submit", (e) => { e.preventDefault(); window.terkirim = true; });
  });
  await p.fill("#biasa input", ""); await p.click("#ke"); T("bahasa ikut lang", (await p.textContent("dialog.tanya h2")) === "Not saved yet");
  await p.click('dialog.tanya [value="simpan"]'); await p.waitForTimeout(200); T("isian tidak sah: tidak terkirim, tetap di halaman", !(await p.evaluate(() => window.terkirim)) && p.url().endsWith("auth/keluar.html"));
  await p.fill("#biasa input", "baru"); await p.click("#ke"); await p.click('dialog.tanya [value="simpan"]'); await p.waitForFunction(() => window.terkirim);
  await p.evaluate(() => window.kel.sudahDisimpan(document.getElementById("biasa"))); await p.waitForURL("**/masuk.html"); T("setelah tersimpan, perjalanannya dilanjutkan", true); await c.close(); }
{ // tab baru, jangkar, dan Ctrl+klik tidak dicegat; menutup tab memakai peringatan browser
  const { c, p } = await buka("komponen.html"); await p.fill(isi, "Toko Baru");
  await p.evaluate(() => { document.body.insertAdjacentHTML("afterbegin", '<a id="jk" href="#form-jaga">j</a><a id="tb" href="404.html" target="_blank">t</a>'); });
  await p.click("#jk"); T("jangkar tidak ditanya", !(await terbuka(p)));
  const [baru] = await Promise.all([c.waitForEvent("page"), p.click("#tb")]); T("tab baru tidak ditanya", !(await terbuka(p))); await baru.close();
  const d = p.waitForEvent("dialog", { timeout: 4000 }).then(async (x) => { const t = x.type(); await x.accept(); return t; }).catch(() => null); await p.reload().catch(() => {});
  T("memuat ulang diperingatkan browser", (await d) === "beforeunload"); await c.close(); }
// HP: lembar dari bawah, tombol selebar layar dan minimal 44px
for (const [w, h, gelap] of [[390, 844, false], [344, 882, true], [667, 375, false]]) {
  const { c, p } = await buka("dashboard.html", w, h, gelap);
  await p.click(".user-chip"); await p.click('.menu [data-open-modal="keluar"]'); await p.waitForTimeout(150);
  const r = await p.evaluate(() => { const d = document.getElementById("keluar"), k = d.getBoundingClientRect(); return { bawah: Math.round(innerHeight - k.bottom), kiri: k.left, kanan: Math.round(document.documentElement.clientWidth - k.right), atas: k.top, gulir: document.documentElement.scrollWidth > innerWidth, tombol: Math.min(...[...d.querySelectorAll(".btn")].map((x) => x.offsetHeight)), rapat: w_(d) }; function w_(d) { return d.scrollWidth <= d.clientWidth + 1; } });
  T(`${w}x${h} muat ${JSON.stringify(r)}`, r.atas >= 0 && !r.gulir && r.tombol >= 44 && r.rapat && (w >= 600 || (r.bawah === 0 && r.kiri === 0 && r.kanan === 0)));
  await axe(p, `${w}x${h}`); if (F) await p.screenshot({ path: `${F}/keluar-${w}.png` }); await c.close();
}
{ const { c, p } = await buka("auth/keluar.html", 390, 844); if (F) await p.screenshot({ path: `${F}/pamit-390.png` }); await c.close(); const x = await buka("auth/keluar.html", 1280, 800, true); if (F) await x.p.screenshot({ path: `${F}/pamit-laptop.png` }); await x.c.close(); }
T("tanpa error JS " + errs.slice(0, 2), errs.length === 0);
await b.close(); console.log(`${ok} lulus, ${bad} FAIL`); process.exit(bad ? 1 : 0);
