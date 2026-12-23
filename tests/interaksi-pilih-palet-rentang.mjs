// FUSIONIFY UI · uji otomatis (1.18). Dijalankan oleh tests/run.mjs
// 1. Pilihan dengan kolom cari (select[data-cari]): saring, keyboard, form, validasi, reset, tanpa JS.
// 2. Rentang tanggal: pilihan cepat, dua bulan, pratinjau, panah antarbulan.
// 3. Palet perintah: Ctrl+K, saring, Enter, Esc, fokus kembali.
// 4. Skala --u: tetap 1px sampai 1920px, membesar di 2K/4K, layar kerja tidak ikut.
import * as pw from "playwright";
import { BASE, AXE, cdnLokal } from "./_env.mjs";

const b = await pw[process.env.FY_MESIN || "chromium"].launch(); // FY_MESIN=webkit atau firefox untuk mesin lain
 let ok = 0, bad = 0;
const T = (n, c, info = "") => { c ? ok++ : (bad++, console.log("FAIL", n, info)); };
const buka = async (pg, opts = {}) => { const c = await b.newContext({ viewport: { width: 1366, height: 900 }, locale: "id-ID", ...opts }); const p = await c.newPage(); await cdnLokal(p); const err = []; p.on("pageerror", (e) => err.push(e.message)); await p.goto(BASE + pg, { waitUntil: "networkidle" }); await p.waitForTimeout(200); return { c, p, err }; };
const axe = async (p, ctx) => { await p.waitForTimeout(500); /* tunggu animasi muncul selesai */ await p.addScriptTag({ content: AXE }); return p.evaluate(async (s) => (await axe.run(s, { resultTypes: ["violations"] })).violations.map((v) => v.id + ": " + v.nodes[0].html.slice(0, 120)), ctx); };

/* ---------- 1. Pilihan dengan kolom cari ---------- */
{
  const { c, p, err } = await buka("templates/komponen.html");
  const kota = p.locator("#pilih-cari input").nth(0), bhs = p.locator("#pilih-cari input").nth(1);
  const nilai = () => p.evaluate(() => document.querySelector("#k-kota").value);
  T("cari: nama dari label", (await kota.getAttribute("aria-label")) === "Kota" && (await bhs.getAttribute("aria-label")) === "Bahasa");
  T("cari: pilihan awal tampil", (await bhs.inputValue()) === "Bahasa Indonesia");
  T("cari: nilai kosong jadi placeholder", (await kota.inputValue()) === "" && (await kota.getAttribute("placeholder")) === "Pilih kota");
  await p.click("label[for='k-kota']");
  T("cari: klik label memindahkan fokus ke kolom", await kota.evaluate((x) => x === document.activeElement));
  await kota.click();
  T("cari: daftar terbuka", (await kota.getAttribute("aria-expanded")) === "true");
  T("cari: tanpa teks undefined", !(await p.locator("#pilih-cari .combo-list").first().textContent()).includes("undefined"));
  { const v = await axe(p, "#pilih-cari"); T("cari: axe saat terbuka", !v.length, JSON.stringify(v)); }
  let formInput = 0; await p.exposeFunction("hitung", () => formInput++);
  await p.evaluate(() => { document.querySelector("#pilih-cari").addEventListener("change", (e) => window.hitung(e.target.name)); });
  await p.keyboard.type("SURAK");
  T("cari: kata kunci data-kata", (await p.locator("#pilih-cari .combo-list").first().locator("[role=option]").count()) === 1);
  await p.keyboard.press("Enter");
  T("cari: Enter memilih", (await nilai()) === "solo" && (await kota.inputValue()) === "Solo");
  T("cari: satu event change", formInput === 1, formInput);
  await kota.click(); await p.keyboard.press("ArrowDown"); await p.keyboard.press("Enter");
  T("cari: panah dari pilihan sekarang", (await nilai()) === "yogyakarta", await nilai());
  await kota.click(); await p.keyboard.type("zzz");
  T("cari: pesan tidak ada", (await p.locator("#pilih-cari .kosong").first().textContent()) === "Tidak ada yang cocok");
  await p.keyboard.press("Enter"); await p.keyboard.press("Escape");
  T("cari: Esc mengembalikan isi", (await nilai()) === "yogyakarta" && (await kota.inputValue()) === "Yogyakarta");
  await kota.click(); await p.locator("#pilih-cari .combo-list").first().getByText("Malang").click();
  T("cari: klik memilih", (await nilai()) === "malang");
  await bhs.click(); await p.keyboard.type("francais"); await p.keyboard.press("Tab");
  T("cari: pindah kolom tidak mengubah nilai", (await p.evaluate(() => document.querySelector("[name=bahasa]").value)) === "id" && (await bhs.inputValue()) === "Bahasa Indonesia");
  await bhs.click(); await p.locator("#pilih-cari .combo-list").nth(1).getByText("العربية").click();
  T("cari: pilihan nonaktif tidak bisa dipilih", (await p.evaluate(() => document.querySelector("[name=bahasa]").value)) === "id");
  await p.keyboard.press("Escape");
  await p.evaluate(() => { const s = document.querySelector("#k-kota"); s.value = "bogor"; s.dispatchEvent(new Event("change", { bubbles: true })); });
  T("cari: diubah dari kode", (await kota.inputValue()) === "Bogor");
  // Form: wajib, kirim, reset
  await p.evaluate(async () => {
    const f = document.createElement("form"); f.id = "uji"; f.setAttribute("data-validate", ""); f.innerHTML = '<div class="field"><label for="u">Uji</label><select class="select" id="u" name="u" required data-cari><option value="">Pilih</option><option>A &lt;b&gt;</option><option>B</option></select></div><button>Kirim</button>';
    document.querySelector("main, body").prepend(f);
    const { initControls } = await import("/js/controls.js"); initControls(f);
  });
  const u = p.locator("#uji input");
  T("cari: teks pilihan aman dari HTML", await p.evaluate(() => !document.querySelector("#uji .combo-list b")));
  T("cari: wajib diisi terbaca browser", await p.evaluate(() => !document.querySelector("#uji").checkValidity()));
  await p.evaluate(() => document.querySelector("#u").setAttribute("aria-invalid", "true")); await p.waitForTimeout(50);
  T("cari: tanda salah ikut ke kolom", (await u.getAttribute("aria-invalid")) === "true");
  await u.click(); await p.keyboard.type("b"); await p.keyboard.press("ArrowDown"); await p.keyboard.press("Enter");
  T("cari: FormData hanya berisi select asli", await p.evaluate(() => { const d = [...new FormData(document.querySelector("#uji"))]; return d.length === 1 && d[0][1] === "B"; }));
  await p.evaluate(() => document.querySelector("#uji").reset()); await p.waitForTimeout(50);
  T("cari: reset form", (await u.inputValue()) === "");
  T("cari: tanpa galat JS", !err.length, err.join());
  await c.close();
  const n = await buka("templates/komponen.html", { javaScriptEnabled: false });
  T("cari: tanpa JS tetap select biasa", await n.p.locator("#k-kota").isVisible());
  await n.c.close();
}

/* ---------- 2. Rentang tanggal ---------- */
{
  const { c, p, err } = await buka("templates/komponen.html");
  const isi = () => p.evaluate(() => document.querySelector("[name=periode]").value);
  const iso = (d) => p.evaluate((g) => { const n = new Date(); const d = new Date(n.getFullYear(), n.getMonth(), n.getDate() - g); return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, "0")}-${String(d.getDate()).padStart(2, "0")}`; }, d);
  await p.click("#k-lapor");
  T("rentang: dua bulan di layar lebar", (await p.locator(".dp .dp-grid").count()) === 2);
  const r = await p.locator(".dp").boundingBox(); T("rentang: tidak keluar layar", r.x >= 0 && r.x + r.width <= 1366, JSON.stringify(r));
  T("rentang: tiap tanggal muncul sekali", await p.evaluate(() => { const d = [...document.querySelectorAll(".dp [data-d]")].map((x) => x.dataset.d); return new Set(d).size === d.length; }));
  { const v = await axe(p, ".dp"); T("rentang: axe", !v.length, JSON.stringify(v)); }
  await p.getByRole("button", { name: "7 hari terakhir", exact: true }).click();
  T("rentang: 7 hari terakhir", (await isi()) === `${await iso(6)}/${await iso(0)}`, await isi());
  T("rentang: tertutup setelah pilihan cepat", !(await p.locator(".dp").count()));
  await p.click("#k-lapor");
  T("rentang: pilihan cepat aktif ditandai", (await p.getByRole("button", { name: "7 hari terakhir", exact: true }).getAttribute("aria-pressed")) === "true");
  const h = p.locator(".dp [data-d]"); await h.nth(3).click(); await h.nth(8).hover();
  T("rentang: pratinjau saat disorot", (await p.locator(".dp .in-range").count()) === 4, await p.locator(".dp .in-range").count());
  await h.nth(8).click();
  T("rentang: mulai dan selesai", /^\d{4}-\d\d-04\/\d{4}-\d\d-09$/.test(await isi()), await isi());
  await p.click("#k-lapor");
  const judul = () => p.locator(".dp-title").first().textContent();
  const j0 = await judul(); await p.keyboard.press("PageDown");
  T("rentang: pindah ke bulan kedua tanpa menggeser", (await judul()) === j0);
  await p.keyboard.press("PageDown");
  T("rentang: bulan ketiga menggeser", (await judul()) !== j0 && await p.evaluate(() => !!document.activeElement.dataset.d));
  await p.keyboard.press("Escape");
  T("rentang: tanpa galat JS", !err.length, err.join());
  await c.close();
  const m = await buka("templates/komponen.html", { viewport: { width: 390, height: 844 }, hasTouch: true });
  await m.p.click("#k-lapor");
  T("rentang: satu bulan di HP", (await m.p.locator(".dp .dp-grid").count()) === 1);
  T("rentang: halaman HP tidak melebar", await m.p.evaluate(() => document.documentElement.scrollWidth <= innerWidth));
  await m.c.close();
}

/* ---------- 3. Palet perintah ---------- */
for (const pg of ["templates/komponen.html", "templates/dashboard.html", "templates/admin.html"]) {
  const { c, p, err } = await buka(pg);
  const terbuka = () => p.evaluate(() => document.querySelector("#palet").open);
  await p.keyboard.press("Control+k");
  T(pg + " palet: Ctrl+K membuka", await terbuka());
  T(pg + " palet: fokus di kolom cari", await p.evaluate(() => document.activeElement.matches("#palet input")));
  { const v = await axe(p, "#palet"); T(pg + " palet: axe", !v.length, JSON.stringify(v)); }
  await p.keyboard.type("mode malam");
  T(pg + " palet: saring kata kunci", (await p.locator("#palet [role=option]:visible").count()) === 1);
  const t0 = await p.evaluate(() => document.documentElement.dataset.theme);
  await p.keyboard.press("Enter");
  T(pg + " palet: Enter menjalankan aksi", (await p.evaluate(() => document.documentElement.dataset.theme)) !== t0 && !(await terbuka()));
  await p.click("[data-open-palet]");
  T(pg + " palet: tombol membuka, isi kosong lagi", (await terbuka()) && (await p.locator("#palet input").inputValue()) === "");
  await p.keyboard.type("qqqq");
  T(pg + " palet: pesan tidak ada", await p.locator("#palet .palet-kosong").isVisible());
  await p.keyboard.press("Enter"); T(pg + " palet: Enter tanpa hasil diam", await terbuka());
  await p.click("#palet [data-close]"); await p.waitForTimeout(50);
  T(pg + " palet: fokus kembali ke tombol", !(await terbuka()) && await p.evaluate(() => document.activeElement.matches("[data-open-palet]")));
  if (pg.includes("admin")) {
    await p.click("[data-open-palet]"); await p.keyboard.type("undang"); await p.keyboard.press("Enter"); await p.waitForTimeout(100);
    T("palet: membuka modal", await p.evaluate(() => document.querySelector("#undang").open));
    await p.keyboard.press("Control+k"); T("palet: tidak menumpuk di atas modal", !(await terbuka()));
    await p.keyboard.press("Escape"); await p.waitForTimeout(100);
    T("palet: fokus kembali setelah modal", await p.evaluate(() => document.activeElement.matches("[data-open-palet]")));
  }
  T(pg + " palet: tanpa galat JS", !err.length, err.join());
  await c.close();
}

/* ---------- 4. Skala layar besar ---------- */
const badan = (p) => p.evaluate(() => parseFloat(getComputedStyle(document.body).fontSize));
for (const [w, publik] of [[1599, 17], [1920, 17], [2560, 22.67], [3840, 34]]) {
  for (const [pg, kerja] of [["templates/landing-produk.html", 0], ["templates/auth/masuk.html", 0], ["templates/dashboard.html", 1], ["templates/chat.html", 1]]) {
    const { c, p } = await buka(pg, { viewport: { width: w, height: Math.round(w * 9 / 16) } });
    const f = await badan(p), harus = kerja ? 17 : publik;
    T(`skala: ${pg} di ${w}px`, Math.abs(f - harus) < 0.4, f + " bukan " + harus);
    if (w === 3840 && pg.includes("landing")) {
      await p.evaluate(() => (document.documentElement.dataset.ukuran = "tetap"));
      T("skala: data-ukuran=tetap mengunci", (await badan(p)) === 17);
    }
    await c.close();
  }
}

console.log(`${ok} lulus, ${bad} FAIL`);
await b.close(); process.exit(bad ? 1 : 0);
