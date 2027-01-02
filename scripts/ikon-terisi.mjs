// FUSIONIFY UI · hitung versi terisi Ikon FUSIONIFY dari gambar garisnya. Dipakai scripts/build-ikon.mjs.
// Cara kerja: badan (bentuk tertutup) diisi, garis di dalamnya jadi lubang, garis di luarnya tetap garis,
// dan titik i diberi celah supaya tetap menyala di atas isi.
// PathKit (BSD-3-Clause) hanya dipakai saat membuat; hasilnya path biasa (fill-rule evenodd).
import { createRequire } from "node:module";
import fs from "node:fs";
import path from "node:path";
import { c } from "../ikon/sumber.mjs";

const require = createRequire(import.meta.url);
const S = 3;
const LUAS_BADAN = 24; // bentuk tertutup yang lebih kecil dari ini dianggap detail, bukan badan

export async function pembuatTerisi() {
  const masuk = require.resolve("pathkit-wasm/bin/pathkit.js");
  const PK = await require(masuk)({ wasmBinary: fs.readFileSync(path.join(path.dirname(masuk), "pathkit.wasm")) });
  const { UNION, DIFFERENCE, INTERSECT } = PK.PathOp;
  const P = (d) => { const p = PK.FromSVGString(d); if (!p) throw new Error("path tidak terbaca: " + d); return p.transform(S, 0, 0, 0, S, 0, 0, 0, 1); };
  const garis = (d, w = 2) => P(d).stroke({ width: w * S, join: PK.StrokeJoin.ROUND, cap: PK.StrokeCap.ROUND }).simplify();
  const op = (a, b, o) => { const r = a.copy(); if (!r.op(b, o)) throw new Error("operasi bentuk gagal"); return r; };
  const luas = (p) => { const r = p.computeTightBounds(); return ((r.fRight - r.fLeft) * (r.fBottom - r.fTop)) / (S * S); };
// Ditulis relatif dan dibulatkan 2 angka dari posisi yang sudah dibulatkan, jadi pendek tanpa salahnya menumpuk.
  const rapi = (p) => {
    const b = (v) => Math.round((v / S) * 100) / 100, r = (v) => { const s = String(Math.round(v * 100) / 100).replace(/^(-?)0\./, "$1."); return s === "-0" ? "0" : s; };
    const gabung = (a) => a.map(r).reduce((s, v) => s + (s && !v.startsWith("-") ? " " : "") + v, "");
    let x = 0, y = 0, awal = [0, 0], h = "", akhir = "";
    for (let [v, ...m] of p.toCmds()) {
      if (v === PK.CONIC_VERB) { // busur lingkaran: jadi satu kurva cubic
        const f = (4 * m[4]) / (3 * (1 + m[4])), dari = [x * S, y * S];
        m = [0, 1].map((j) => dari[j] + f * (m[j] - dari[j])).concat([0, 1].map((j) => m[2 + j] + f * (m[j] - m[2 + j])), m[2], m[3]);
        v = PK.CUBIC_VERB;
      }
      const a = m.map(b);
      if (v === PK.MOVE_VERB) { h += "M" + gabung(a); [x, y] = awal = a; akhir = "M"; continue; }
      if (v === PK.CLOSE_VERB) { h += "z"; [x, y] = awal; akhir = "z"; continue; }
      const huruf = { [PK.LINE_VERB]: "l", [PK.QUAD_VERB]: "q", [PK.CUBIC_VERB]: "c" }[v];
      const rel = a.map((n, i) => n - (i % 2 ? y : x));
      if (rel.every((n) => Math.abs(n) < 0.005)) continue;
      const isi = gabung(rel);
      h += huruf === akhir ? (isi.startsWith("-") ? "" : " ") + isi : huruf + isi;
      [x, y] = a.slice(-2); akhir = huruf;
    }
    return h;
  };

  // Titik-titik di sepanjang path, untuk tahu sebuah garis lebih banyak di dalam atau di luar badan.
  const titikPath = (p) => {
    const kontur = [];
    let x = 0, y = 0, k = null;
    const kurva = (fn, n = 12) => { for (let t = 1; t <= n; t++) k.push(fn(t / n)); [x, y] = k[k.length - 1]; };
    for (const [v, ...a] of p.toCmds()) {
      if (v === PK.MOVE_VERB) { k = [[a[0], a[1]]]; kontur.push(k); [x, y] = a; }
      else if (v === PK.LINE_VERB) { const [x0, y0] = [x, y]; kurva((t) => [x0 + (a[0] - x0) * t, y0 + (a[1] - y0) * t]); }
      else if (v === PK.QUAD_VERB || v === PK.CONIC_VERB) { const [x0, y0] = [x, y], w = v === PK.CONIC_VERB ? a[4] : 1; kurva((t) => { const u = 1 - t, s = u * u + 2 * w * u * t + t * t; return [(u * u * x0 + 2 * w * u * t * a[0] + t * t * a[2]) / s, (u * u * y0 + 2 * w * u * t * a[1] + t * t * a[3]) / s]; }); }
      else if (v === PK.CUBIC_VERB) { const [x0, y0] = [x, y]; kurva((t) => { const u = 1 - t; return [0, 1].map((j) => u ** 3 * [x0, y0][j] + 3 * u * u * t * a[j] + 3 * u * t * t * a[2 + j] + t ** 3 * a[4 + j]); }); }
      else if (v === PK.CLOSE_VERB && k) { const [x0, y0] = [x, y], [x1, y1] = k[0]; kurva((t) => [x0 + (x1 - x0) * t, y0 + (y1 - y0) * t]); }
    }
    return kontur;
  };
  const didalam = ([x, y], kontur) => { let n = false; for (const k of kontur) for (let i = 0, j = k.length - 1; i < k.length; j = i++) { const [xi, yi] = k[i], [xj, yj] = k[j]; if (yi > y !== yj > y && x < ((xj - xi) * (y - yi)) / (yj - yi) + xi) n = !n; } return n; };
  /** Bagian garis d yang berada di dalam salah satu badan (0 sampai 1) */
  const bagianDalam = (d, isiBadan) => { const t = titikPath(P(d)).flat(); return t.filter((q) => isiBadan.some((b) => didalam(q, b))).length / t.length; };
  const tertutup = (d) => /z\s*$/.test(d);
  const padat = (d) => tertutup(d) ? op(P(d).simplify(), garis(d), UNION) : garis(d);

  /** i: entri IKON. atur: lihat ikon/terisi.mjs. Hasil { d, t } atau null kalau tidak punya badan. */
  return function terisi(i, atur = {}) {
    const semua = i.d.flatMap((d) => d.split(/(?<=z)\s*(?=M)/));
    const badan = atur.badan ?? semua.filter((d) => tertutup(d) && luas(P(d)) >= LUAS_BADAN);
    if (!badan.length) return null;
    const detail = atur.badan ? [...(atur.lubang ?? [])] : semua.filter((d) => !badan.includes(d));
    // Dari badan terbesar; badan yang seluruhnya di dalam badan lain jadi garis lubang (pintu, layar, lensa).
    let isi = PK.NewPath();
    const isiBadan = [];
    for (const d of [...badan].sort((a, b) => luas(P(b)) - luas(P(a)))) {
      if (!atur.badan && isiBadan.length && bagianDalam(d, isiBadan) > 0.9) { detail.push(d); continue; }
      isi = op(isi, padat(d), UNION); isiBadan.push(titikPath(P(d)));
    }
    let lubang = PK.NewPath(), luar = PK.NewPath();
    for (const d of detail) {
      const s = garis(d);
      if (!atur.badan && bagianDalam(d, isiBadan) < 0.35) { luar = op(luar, s, UNION); continue; } // hanya menempel, bukan detail
      lubang = op(lubang, op(s, isi, INTERSECT), UNION);
      luar = op(luar, op(s, isi, DIFFERENCE), UNION);
    }
    for (const d of atur.luar ?? []) luar = op(luar, garis(d), UNION);
    let hasil = op(op(isi, lubang, DIFFERENCE), luar, UNION);
    for (const d of atur.potong ?? []) hasil = op(hasil, garis(d), DIFFERENCE);
    for (const d of atur.buka ?? []) hasil = op(hasil, P(d), DIFFERENCE);
    for (const d of atur.tempel ?? []) hasil = op(hasil, tertutup(d) ? op(P(d).simplify(), garis(d, 4.4), UNION) : garis(d, 4.4), DIFFERENCE);
    for (const d of atur.tempel ?? []) hasil = op(hasil, padat(d), UNION);
    for (const d of atur.akhir ?? []) hasil = op(hasil, garis(d, 1.7), DIFFERENCE);
    const t = atur.t === undefined ? i.t : atur.t;
    if (t) hasil = op(hasil, P(c(t[0], t[1], (t[2] ?? 1.6) + 1.15)), DIFFERENCE);
    return { d: rapi(hasil.simplify()), t };
  };
}
