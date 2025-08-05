const ipElement = document.getElementById("ip");
const toggleBtn = document.getElementById("toggleProxy");

function atualizarIp() {
  fetch("https://api.ipify.org?format=json")
      .then((res) => res.json())
      .then((data) => (ipElement.textContent = data.ip))
      .catch(() => (ipElement.textContent = "Erro"));
}

function atualizarBotao(estadoAtivo) {
  toggleBtn.textContent = estadoAtivo ? "Desativar Proxy" : "Ativar Proxy";
}

chrome.runtime.sendMessage({ type: "GET_PROXY_STATE" }, (response) => {
  if (response.enabled) {
    chrome.runtime.sendMessage({ type: "TOGGLE_PROXY" }, () => {
      atualizarBotao(true);
      atualizarIp();
    });
  } else {
    atualizarBotao(false);
    atualizarIp();
  }
});

toggleBtn.addEventListener("click", () => {
  chrome.runtime.sendMessage({ type: "TOGGLE_PROXY" }, (response) => {
    if (response && response.success) {
      atualizarBotao(response.enabled);
      atualizarIp();
    }
  });
});
