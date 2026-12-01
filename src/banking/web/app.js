
function showForm(form) {
  const login = form === "login";

  document.getElementById("loginForm").classList.toggle("hidden", !login);
  document.getElementById("registerForm").classList.toggle("hidden", login);

  document.getElementById("loginTab").classList.toggle("active", login);
  document.getElementById("registerTab").classList.toggle("active", !login);
}

document.getElementById("loginTab").addEventListener("click", function () {
  showForm("login");
});

document.getElementById("registerTab").addEventListener("click", function () {
  showForm("register");
});

document.getElementById("loginForm").addEventListener("submit", function (event) {
  event.preventDefault();
  alert("Login will be connected to the banking backend in the next stage.");
});

document.getElementById("registerForm").addEventListener("submit", function (event) {
  event.preventDefault();
  alert("Registration will be connected to the banking backend in the next stage.");
});