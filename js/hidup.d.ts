/** SVG segel 12 kelopak dengan n kelopak terisi. Aman dipakai di server. */
export function segelSvg(n?: number): string;
/** Nilai jadi jumlah kelopak: 0 kalau belum mulai, minimal 1 kalau sudah, 12 hanya kalau selesai. */
export function kelopak(nilai: number, dari?: number): number;
export function isiSegel(el: Element, n: number): void;
export interface Titik {
  ke(el: Element): Promise<boolean>;
  pulang(): Promise<boolean>;
  galat(el: Element): Promise<boolean>;
  beres(): void;
  readonly salah: boolean;
  readonly di: Element | null;
}
/** Titik milik layar ([data-titik]) tempat elemen berada, atau null. */
export function titik(el: Element | null): Titik | null;
/** Jalankan tugas dari tombol. maju(3, 8) = langkah 3 dari 8. Kalau tugas mengembalikan elemen, titik mendarat di sana. */
export function kerjakan<T>(btn: HTMLElement, tugas: (maju: (nilai: number, dari?: number) => void) => Promise<T> | T): Promise<T | undefined>;
export function lepaskan(el: HTMLElement, dx?: number): Promise<void>;
export function initHidup(root?: ParentNode): void;
