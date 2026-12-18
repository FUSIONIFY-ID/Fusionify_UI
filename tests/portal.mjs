import assert from "node:assert/strict";
const { chromium } = await import(process.env.FY_PLAYWRIGHT || "playwright");

const origin = process.env.FY_BASE || "http://localhost:8080";
const browser = await chromium.launch(process.env.FY_CHROMIUM ? { executablePath: process.env.FY_CHROMIUM } : {});
const root = origin + "/portal/";
const pages = ["", ...["tombol","input","dialog","navigasi","snackbar"].map(s => "komponen/" + s + ".html")];

try {
  for (const colorScheme of ["light", "dark"]) {
    for (const width of [375, 1280]) {
      const page = await browser.newPage({ colorScheme, viewport: { width, height: 850 } });
      const errors = [];
      page.on("pageerror", error => errors.push(error.message));
      for (const target of pages) {
        const response = await page.goto(root + target);
        assert.equal(response.status(), 200, target);
        assert.equal(await page.locator("main h1").count(), 1, target);
        assert.ok(await page.evaluate(() => document.documentElement.scrollWidth <= innerWidth + 1), `overflow ${target} ${width} ${colorScheme}`);
      }
      assert.deepEqual(errors, [], "no browser exceptions");
      if (process.env.FY_PORTAL_SCREENSHOTS && colorScheme === "light") {
        await page.goto(root);
        await page.screenshot({path: `${process.env.FY_PORTAL_SCREENSHOTS}/portal-${width}.png`, fullPage: true});
      }
      await page.close();
    }
  }
  const mobile = await browser.newPage({ viewport: { width: 375, height: 800 } });
  await mobile.goto(root);
  const menu = mobile.locator("[data-mobile-menu]");
  const summary = menu.locator("summary");
  assert.equal(await menu.getAttribute("open"), null);
  await summary.click();
  await menu.getByRole("link", { name: "Fondasi", exact: true }).click();
  assert.equal(new URL(mobile.url()).hash, "#fondasi");
  assert.equal(await menu.getAttribute("open"), null);
  assert.equal(await mobile.evaluate(() => document.activeElement.id), "fondasi");
  await summary.click();
  await menu.getByRole("link", { name: "Pola", exact: true }).focus();
  await mobile.keyboard.press("Escape");
  assert.equal(await menu.getAttribute("open"), null);
  assert.equal(await summary.evaluate(e => e === document.activeElement), true);
  await mobile.close();

  const page = await browser.newPage({ viewport: { width: 1280, height: 850 }, permissions: ["clipboard-read", "clipboard-write"] });
  await page.goto(root);
  await page.getByRole("navigation", { name: "Dokumentasi" }).getByRole("link", { name: "Fondasi" }).click();
  assert.equal(await page.getByRole("link", { name: "Fondasi", exact:true }).getAttribute("aria-current"), "location");
  await page.getByRole("button", { name: "Salin token blue" }).click();
  assert.equal(await page.evaluate(() => navigator.clipboard.readText()), "var(--blue)");
  await page.getByRole("searchbox", { name: "Cari komponen" }).fill("dialog");
  assert.equal(await page.locator("[data-component]:visible").count(), 1);
  await page.getByRole("searchbox").fill("tidak-ditemukan");
  await page.getByText("Tidak ada komponen yang cocok.").waitFor();
  await page.getByRole("button", { name: "Hapus pencarian" }).click();
  assert.equal(await page.getByRole("searchbox").inputValue(), "");
  assert.equal(await page.getByRole("searchbox").evaluate(e => e === document.activeElement), true);
  assert.equal(await page.locator("[data-component]:visible").count(), 5);
  await page.getByRole("button", {name:"Tema gelap"}).click();
  assert.equal(await page.locator("html").getAttribute("data-theme"), "dark");
  await page.getByRole("link", { name: /^Dialog/ }).click();
  assert.equal(await page.locator("html").getAttribute("data-theme"), "dark");
  await page.getByRole("navigation", { name: "Di halaman ini" }).getByRole("link", { name: "Aksesibilitas" }).click();
  assert.equal(new URL(page.url()).hash, "#aksesibilitas");
  if (process.env.FY_PORTAL_SCREENSHOTS) {
    await page.locator("h1").scrollIntoViewIfNeeded();
    await page.screenshot({path: `${process.env.FY_PORTAL_SCREENSHOTS}/portal-dialog.png`, fullPage: true});
  }
  assert.equal(await page.locator(".doc-side-children a[aria-current=page]").textContent(), "Dialog");
  const trigger = page.getByRole("button", { name: "Buka dialog" });
  await trigger.focus();
  await page.keyboard.press("Enter");
  await page.getByRole("dialog").waitFor();
  assert.equal(await page.evaluate(() => document.activeElement.textContent.trim()), "Kembali");
  await page.keyboard.press("Escape");
  await page.getByRole("dialog").waitFor({ state:"hidden" });
  assert.equal(await trigger.evaluate(e => e === document.activeElement), true);
  await page.goto(root + "komponen/input.html");
  await page.getByRole("button", {name:"Periksa email"}).click();
  assert.equal(await page.getByRole("textbox", {name:"Alamat email"}).getAttribute("aria-invalid"), "true");
  await page.getByRole("textbox", {name:"Alamat email"}).fill("nama@contoh.id");
  await page.getByRole("button", {name:"Periksa email"}).click();
  await page.getByText("Format email valid. Tidak ada data yang dikirim.").waitFor();
  await page.goto(root + "komponen/navigasi.html");
  await page.getByRole("link", {name:"Jelajah", exact:true}).click();
  assert.equal(await page.getByRole("link", {name:"Jelajah", exact:true}).getAttribute("aria-current"), "location");
  await page.goto(root + "komponen/snackbar.html");
  await page.getByRole("button", {name:"Tampilkan snackbar"}).click();
  await page.getByText("Tautan contoh disalin", {exact:true}).waitFor();
  assert.equal(await page.getByRole("button", {name:"Tampilkan snackbar"}).evaluate(e => e === document.activeElement), true);
  await page.goto(root + "komponen/tombol.html");
  await page.getByRole("button", {name:"Simpan", exact:true}).click();
  await page.getByText("Perubahan disimpan", {exact:true}).waitFor();
  const withoutJs = await browser.newPage({javaScriptEnabled:false});
  await withoutJs.goto(root);
  assert.equal(await withoutJs.locator("[data-component]:visible").count(), 5);
  await withoutJs.getByRole("link", {name:/^Dialog/}).click();
  await withoutJs.getByRole("heading",{name:"Dukungan platform"}).waitFor();
  console.log("Portal: 24 checks tata letak (6 halaman × 2 viewport × 2 tema), interaksi inti, dan navigasi tanpa JS lulus.");
} finally {
  await browser.close();
}
