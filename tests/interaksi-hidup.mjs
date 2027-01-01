// FUSIONIFY UI · uji otomatis (1.19, Stiker Hidup). FY_MESIN=webkit atau firefox untuk mesin lain.
// 1. Titik: pulang-pergi, fokus kolom, merah saat salah. 2. Segel. 3. Lepas dan tempel lagi. 4. Penanda. 5. Mati tanpa data-hidup.
import * as pw from "playwright";
import { BASE, AXE, cdnLokal } from "./_env.mjs";

const b = await pw[process.env.FY_MESIN || "chromium"].launch(); let ok = 0, bad = 0;
const T = (n, c, info = "") => { if (process.env.FY_RINCI) console.log(c ? "ok  " : "GAGAL", n); c ? ok++ : (bad++, console.log("FAIL", n, info)); };
const buka = async (pg, opts = {}) => { const c = await b.newContext({ viewport: { width: 1366, height: 900 }, locale: "id-ID", ...opts }); const p = await c.newPage(); await cdnLokal(p); const err = []; p.on("pageerror", (e) => err.push(e.message)); await p.goto(BASE + pg, { waitUntil: "networkidle" }); if (opts.javaScriptEnabled !== false) await p.evaluate(() => document.fonts.ready.then(() => 1)); await p.waitForTimeout(250); return { c, p, err }; };
const axe = async (p, s) => { await p.addScriptTag({ content: AXE }); return p.evaluate(async (x) => (await axe.run(x, { resultTypes: ["violations"] })).violations.map((v) => v.id + ": " + v.nodes[0].html.slice(0, 140)), s); };
const titik = (p, w) => p.evaluate((s) => { const t = document.querySelector(s + " .titik-jalan"), d = document.querySelector(s + " :is(h1, h2) .dot"), r = t.getBoundingClientRect(); return { ada: !t.hidden, galat: t.classList.contains("galat"), x: r.x + r.width / 2, y: r.y + r.height / 2, rumah: getComputedStyle(d).opacity }; }, w);

/* ---------- Titik dan tombol bekerja ---------- */
{
  const { c, p, err } = await buka("templates/komponen.html");
  await p.evaluate(() => document.querySelector("#hidup").scrollIntoView());
  T("titik: diam di judul", await titik(p, "#hidup").then((t) => !t.ada && t.rumah === "1"));
  T("axe diam", !(await axe(p, "#hidup")).length, JSON.stringify(await axe(p, "#hidup")));
  const btn = p.locator("#hidup-tambah");
  await btn.click(); await p.waitForTimeout(620);
  const sibuk = await titik(p, "#hidup"), kotak = await btn.boundingBox();
  T("kerja: tombol menempel", await btn.evaluate((x) => x.classList.contains("tempel") && x.getAttribute("aria-busy") === "true" && !!x.querySelector(".segel-hitung")));
  T("kerja: titik di tombol, judul kosong", sibuk.ada && sibuk.rumah === "0" && sibuk.x > kotak.x && sibuk.x < kotak.x + kotak.width && Math.abs(sibuk.y - kotak.y - kotak.height / 2) < 14, JSON.stringify([sibuk, kotak]));
  await btn.click({ force: true }); // klik kedua saat sibuk tidak boleh menggandakan
  await p.waitForTimeout(3200);
  T("kerja: satu baris baru", (await p.locator("#hidup-daftar > li").count()) === 3, await p.locator("#hidup-daftar > li").count());
  T("kerja: titik pulang", await titik(p, "#hidup").then((t) => !t.ada && t.rumah === "1"));
  T("kerja: tombol kembali", await btn.evaluate((x) => !x.hasAttribute("aria-busy") && !x.querySelector(".segel-hitung")));
  // Gagal: error diteruskan, titik merah di tombol
  const gagal = await p.evaluate(async () => { const { kerjakan, titik } = await import("/js/hidup.js"); const x = document.querySelector("#hidup-tambah"); let e = ""; try { await kerjakan(x, async () => { throw new Error("putus"); }); } catch (g) { e = g.message; } await new Promise((r) => setTimeout(r, 700)); const s = titik(x).salah; await titik(x).pulang(); return [e, s, x.hasAttribute("aria-busy")]; });
  T("kerja: gagal diteruskan", gagal[0] === "putus" && gagal[1] === true && gagal[2] === false, JSON.stringify(gagal));

  /* kolom form */
  const em = p.locator("#hidup-form input");
  await em.focus(); await p.waitForTimeout(700);
  const t1 = await titik(p, "#hidup"), lb = await p.locator("#hidup-form .field > span").first().boundingBox();
  T("titik: di akhir label kolom", t1.ada && !t1.galat && t1.x > lb.x && Math.abs(t1.y - lb.y - lb.height / 2) < 14, JSON.stringify([t1, lb]));
  await p.click("#hidup-form button"); await p.waitForTimeout(800);
  T("titik: merah di kolom salah", await titik(p, "#hidup").then((t) => t.ada && t.galat));
  await em.fill("rina@contoh.id"); await p.waitForTimeout(500);
  T("titik: merahnya hilang setelah benar", await titik(p, "#hidup").then((t) => !t.galat));
  await p.click("#hidup-form button"); await p.waitForTimeout(2600);
  T("titik: pulang setelah terkirim", await titik(p, "#hidup").then((t) => !t.ada), JSON.stringify(await titik(p, "#hidup")));

  /* ---------- Segel ---------- */
  const isi = () => p.locator("#hidup-segel .isi").count();
  T("segel: 7 kelopak", (await isi()) === 7);
  await p.evaluate(() => { const g = document.querySelector("#hidup-geser"); g.value = 10; g.dispatchEvent(new Event("input", { bubbles: true })); }); await p.waitForTimeout(50);
  T("segel: ikut atribut", (await isi()) === 10 && (await p.getAttribute("#hidup-segel", "aria-valuenow")) === "10");
  const k = await p.evaluate(async () => { const { kelopak } = await import("/js/hidup.js"); return [kelopak(0), kelopak(1, 200), kelopak(199, 200), kelopak(200, 200), kelopak("x"), kelopak(5, 0), kelopak(50, 100)]; });
  T("segel: pembulatan jujur", JSON.stringify(k) === "[0,1,11,12,0,0,6]", JSON.stringify(k));

  /* ---------- Lepas ---------- */
  await p.evaluate(() => { window.log = []; for (const e of ["fy:lepas", "fy:tempel", "fy:hapus"]) document.addEventListener(e, (x) => window.log.push(e + ":" + x.detail.nama)); });
  const baris = p.locator("#hidup-daftar > li[data-lepas]");
  await baris.nth(1).locator("[data-lepas-tombol]").focus(); await p.keyboard.press("Enter"); await p.waitForTimeout(700);
  T("lepas: bekas muncul dan dapat fokus", (await p.locator("#hidup .bekas").count()) === 1 && await p.evaluate(() => document.activeElement.textContent === "Tempel lagi"));
  T("lepas: axe", !(await axe(p, "#hidup")).length, JSON.stringify(await axe(p, "#hidup")));
  await p.waitForTimeout(1500);
  T("lepas: hitungan berhenti saat fokus", (await p.locator("#hidup .bekas .isi").count()) === 12);
  await p.keyboard.press("Enter"); await p.waitForTimeout(500);
  T("lepas: tempel lagi di tempat semula", (await p.locator("#hidup .bekas").count()) === 0 && (await baris.nth(1).isVisible()) && await p.evaluate(() => document.activeElement.hasAttribute("data-lepas-tombol")));
  const r = await baris.nth(0).boundingBox();
  const tarik = async (jauh) => { await p.mouse.move(r.x + 60, r.y + r.height / 2); await p.mouse.down(); for (let i = 1; i <= 8; i++) await p.mouse.move(r.x + 60 + (jauh * i) / 8, r.y + r.height / 2); await p.mouse.up(); await p.waitForTimeout(700); };
  await tarik(50); T("geser: kurang jauh, kembali", (await p.locator("#hidup .bekas").count()) === 0 && await baris.nth(0).evaluate((x) => x.style.transform === ""));
  await baris.nth(0).evaluate((x) => (x.dataset.detik = "5")); await tarik(260);
  T("geser: lepas", (await p.locator("#hidup .bekas").count()) === 1);
  await p.mouse.move(5, 5); await p.waitForTimeout(6000);
  T("lepas: habis waktu jadi hapus", (await p.locator("#hidup .bekas").count()) === 0 && (await baris.count()) === 2);
  T("lepas: urutan event", await p.evaluate(() => window.log.map((x) => x.split(":")[1]).join()) === "lepas,tempel,lepas,hapus", await p.evaluate(() => window.log.join()));
  await p.evaluate(() => document.addEventListener("fy:lepas", (e) => e.preventDefault(), { once: true }));
  await baris.nth(0).locator("[data-lepas-tombol]").click(); await p.waitForTimeout(500);
  T("lepas: bisa dibatalkan aplikasi", (await p.locator("#hidup .bekas").count()) === 0);
  // Baris tabel: bekas mengisi lebar penuh, nama aman dari HTML
  const tb = await p.evaluate(async () => { const h = document.createElement("div"); h.innerHTML = '<table class="table"><tbody><tr data-lepas data-nama="&lt;img src=x&gt;"><td>a</td><td colspan="2">b</td></tr></tbody></table>'; document.querySelector("#hidup").append(h); const { lepaskan } = await import("/js/hidup.js"); await lepaskan(h.querySelector("tr")); const x = [h.querySelector(".bekas-sel").colSpan, !h.querySelector("img"), h.querySelectorAll("tr").length]; dispatchEvent(new PageTransitionEvent("pagehide", { persisted: false })); return [...x, window.log.at(-1)]; });
  T("lepas: baris tabel dan pagehide", tb[0] === 3 && tb[1] && tb[2] === 2 && tb[3].startsWith("fy:hapus"), JSON.stringify(tb));
  T("tanpa galat JS", !err.length, err.join());
  await c.close();
}

/* ---------- Penanda ---------- */
{
  const { c, p, err } = await buka("templates/admin.html");
  const pas = (w, a) => p.evaluate(([x, y]) => { const s = document.querySelector(x), m = s.querySelector(".penanda").getBoundingClientRect(), r = s.querySelector(y).getBoundingClientRect(); return Math.max(Math.abs(m.x - r.x), Math.abs(m.y - r.y), Math.abs(m.width - r.width), Math.abs(m.height - r.height)); }, [w, a]);
  T("penanda: menu samping", (await pas(".side-nav", "a[aria-current=page]")) < 1, await pas(".side-nav", "a[aria-current=page]"));
  await p.click("#tab-aman"); await p.waitForTimeout(150);
  T("penanda: meninggalkan bekas", await p.evaluate(() => +getComputedStyle(document.querySelector(".tabs .penanda-bekas")).opacity > 0.5));
  await p.waitForTimeout(600);
  T("penanda: tab", (await pas(".tabs [role=tablist]", "[aria-selected=true]")) < 1);
  await p.click(".segment label:nth-child(2)"); await p.waitForTimeout(600);
  T("penanda: segmen", (await pas(".segment", "input:checked + span")) < 1);
  await p.setViewportSize({ width: 820, height: 1180 }); await p.waitForTimeout(300);
  T("penanda: ikut ukuran layar", (await pas(".side-nav", "a[aria-current=page]")) < 1, await pas(".side-nav", "a[aria-current=page]"));
  T("penanda: axe", !(await axe(p, ".tabs")).length && !(await axe(p, ".side")).length, JSON.stringify([await axe(p, ".tabs"), await axe(p, ".side")]));
  T("admin tanpa galat JS", !err.length, err.join());
  await c.close();
  const m = await buka("templates/app-mobile.html", { viewport: { width: 390, height: 844 } });
  T("penanda: bar bawah HP", await m.p.evaluate(() => { const a = document.querySelector(".navbar .penanda").getBoundingClientRect(), r = document.querySelector(".navbar [aria-current=page] .ico").getBoundingClientRect(); return Math.abs(a.x - r.x) < 1 && Math.abs(a.y - r.y) < 1; }));
  T("bar bawah tidak melebar", await m.p.evaluate(() => document.documentElement.scrollWidth <= innerWidth));
  const hp = m.p.locator(".baris-acara").first(); await hp.scrollIntoViewIfNeeded(); await hp.locator("[data-lepas-tombol]").click(); await m.p.waitForTimeout(200);
  T("HP: tidak melebar saat baris terbang", await m.p.evaluate(() => { scrollTo(200, scrollY); return scrollX === 0; }));
  await m.p.waitForTimeout(600);
  T("HP: bekas muncul, kunci gulir samping dilepas", (await m.p.locator(".bekas").count()) === 1 && await m.p.evaluate(() => !document.documentElement.classList.contains("fy-geser") && document.documentElement.scrollWidth <= innerWidth));
  await m.c.close();
}

/* ---------- Form masuk, tanpa data-hidup, kurangi gerakan, tanpa JS ---------- */
{
  const { c, p } = await buka("templates/auth/masuk.html");
  await p.click("form [type=submit], form .btn:not([type=button])"); await p.waitForTimeout(800);
  T("masuk: titik merah saat kosong", await titik(p, ".auth-card").then((t) => t.ada && t.galat));
  await c.close();
  const d = await buka("demo/index.html");
  T("tanpa data-hidup: tidak ada penanda", (await d.p.locator(".penanda, .titik-jalan").count()) === 0);
  await d.c.close();
  const k = await buka("templates/komponen.html", { reducedMotion: "reduce" });
  await k.p.click("#hidup-tambah"); await k.p.waitForTimeout(1900);
  T("kurangi gerakan: tetap selesai", (await k.p.locator("#hidup-daftar > li").count()) === 3 && await titik(k.p, "#hidup").then((t) => !t.ada));
  await k.c.close();
  const j = await buka("templates/admin.html", { javaScriptEnabled: false });
  T("tanpa JS: tab aktif tetap terlihat", await j.p.locator("#tab-umum").evaluate((x) => getComputedStyle(x).boxShadow !== "none"));
  await j.c.close();
}
console.log(`${ok} lulus, ${bad} FAIL`);
await b.close(); process.exit(bad ? 1 : 0);
