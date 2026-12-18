import { initApp } from "../js/app.js";
initApp();

const search = document.querySelector("#cari-komponen");
if (search) {
  const cards = [...document.querySelectorAll("[data-component]")];
  const result = document.querySelector("[data-search-result]");
  const groups = [...document.querySelectorAll("[data-component-group]")];
  const empty = document.querySelector("[data-search-empty]");
  const update = () => {
    const query = search.value.trim().toLocaleLowerCase("id");
    let visible = 0;
    for (const card of cards) {
      card.hidden = !card.dataset.component.toLocaleLowerCase("id").includes(query);
      if (!card.hidden) visible++;
    }
    for (const group of groups) group.hidden = !group.querySelector("[data-component]:not([hidden])");
    empty.hidden = visible > 0;
    result.textContent = visible ? `${visible} komponen` : "Tidak ada komponen yang cocok.";
  };
  search.closest("[data-search-ui]").hidden = false;
  search.addEventListener("input", update);
  document.querySelector("[data-search-reset]").addEventListener("click", () => {
    search.value = "";
    update();
    search.focus();
  });
  update();
}

const menu = document.querySelector("[data-mobile-menu]");
menu?.addEventListener("click", (event) => {
  const link = event.target.closest("a");
  if (!link) return;
  menu.open = false;
  if (link.pathname === location.pathname) {
    const section = document.getElementById(link.hash.slice(1));
    if (section) {
      section.tabIndex = -1;
      section.focus({ preventScroll: true });
    }
  }
});
menu?.addEventListener("keydown", (event) => {
  if (event.key === "Escape" && menu.open) {
    menu.open = false;
    menu.querySelector("summary").focus();
  }
});
if (search) {
  const syncSection = () => {
    const active = location.hash || "#komponen";
    for (const link of document.querySelectorAll("[data-portal-nav] a")) {
      if (link.hash === active) link.setAttribute("aria-current", "location");
      else link.removeAttribute("aria-current");
    }
  };
  window.addEventListener("hashchange", syncSection);
  syncSection();
}

const inputDemo = document.querySelector("[data-demo-input]");
if (inputDemo) {
  const input = inputDemo.querySelector("#demo-email");
  const error = inputDemo.querySelector("#demo-email-error");
  const status = inputDemo.querySelector("[data-demo-input-status]");
  input.addEventListener("input", () => {
    input.removeAttribute("aria-invalid");
    error.textContent = "";
    status.textContent = "";
  });
  inputDemo.addEventListener("submit", (event) => {
    event.preventDefault();
    if (!input.validity.valid) {
      input.setAttribute("aria-invalid", "true");
      error.textContent = "Masukkan alamat email yang valid.";
      input.focus();
    } else {
      input.removeAttribute("aria-invalid");
      error.textContent = "";
      status.textContent = "Format email valid. Tidak ada data yang dikirim.";
    }
  });
}

const previewNav = document.querySelector("[data-demo-nav]");
if (previewNav) {
  const links = [...previewNav.querySelectorAll("a")];
  const syncNav = () => {
    const active = links.find((link) => link.hash === location.hash) ?? links[0];
    for (const link of links) {
      if (link === active) link.setAttribute("aria-current", "location");
      else link.removeAttribute("aria-current");
    }
  };
  window.addEventListener("hashchange", syncNav);
  syncNav();
}
