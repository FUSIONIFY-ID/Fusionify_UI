/** true kalau ada isian bernama (name) yang berubah sejak terakhir disimpan. */
export function adaPerubahan(form: HTMLFormElement | null): boolean;
/** Mulai menjaga satu form. Isinya sekarang dianggap sudah tersimpan. */
export function jagaIsian(form: HTMLFormElement | null): void;
/** Panggil setelah data benar-benar tersimpan. */
export function sudahDisimpan(form: HTMLFormElement | null): void;
/** Tanya kalau ada yang belum disimpan. Selain "tetap" berarti boleh pindah halaman. */
export function tanyaSimpan(form: HTMLFormElement, lanjut?: () => void): Promise<"bersih" | "simpan" | "buang" | "tetap">;
export function initKeluar(root?: ParentNode): void;
