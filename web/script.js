const me = document.getElementById("me");

async function loadMe() {
  const r = await fetch("/me");
  if (!r.ok) { location.href = "/"; return; }
  me.textContent = await r.text();
}

document.querySelectorAll("form").forEach(form => {
  form.addEventListener("submit", async (e) => {
    e.preventDefault();
    const url = form.dataset.url;
    const r = await fetch(url, { method: "POST", body: new URLSearchParams(new FormData(form)) });
    const text = await r.text();
    if (r.ok && url === "/login") { location.href = "/dashboard.html"; return; }
    form.querySelector("p").textContent = text;
    if (r.ok) {
      form.reset();
      if (me) loadMe();
    }
  });
});

if (me) {
  loadMe();
  document.getElementById("logout").addEventListener("click", async () => {
    await fetch("/logout", { method: "POST" });
    location.href = "/";
  });
}