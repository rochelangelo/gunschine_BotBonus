const proxyConfig = {
  host: "127.0.0.1",
  port: 3128,
};

function aplicarProxy(ativar, callback = () => {}) {
  if (ativar) {
    chrome.proxy.settings.set(
      {
        value: {
          mode: "fixed_servers",
          rules: {
            singleProxy: {
              scheme: "http",
              host: proxyConfig.host,
              port: proxyConfig.port,
            },
            bypassList: ["<local>"],
          },
        },
        scope: "regular",
      },
      () => {
        chrome.storage.local.set({ proxyEnabled: true }, () => callback(true));
      }
    );
  } else {
    chrome.proxy.settings.set(
      {
        value: { mode: "direct" },
        scope: "regular",
      },
      () => {
        chrome.storage.local.set({ proxyEnabled: false }, () =>
          callback(false)
        );
      }
    );
  }
}

// Manipula mensagens do popup
chrome.runtime.onMessage.addListener((msg, sender, sendResponse) => {
  if (msg.type === "TOGGLE_PROXY") {
    chrome.storage.local.get("proxyEnabled", (data) => {
      const novoEstado = !data.proxyEnabled; // Apenas inverte o estado
      aplicarProxy(novoEstado, (estadoFinal) => {
        sendResponse({ success: true, enabled: estadoFinal });
      });
    });
    return true; // Mantém canal aberto para o sendResponse funcionar
  }

  if (msg.type === "GET_PROXY_STATE") {
    chrome.storage.local.get("proxyEnabled", (data) => {
      sendResponse({ enabled: data.proxyEnabled || true }); // Sempre retorna true, já que o proxy estará ativo por padrão
    });
    return true;
  }
});

// Ativação automática ao instalar ou iniciar a extensão
function ativarProxySeNecessario() {
  chrome.storage.local.get("proxyEnabled", (data) => {
    // Se não houver configuração salva ou se estiver como true, ativa o proxy
    if (data.proxyEnabled !== false) {
      aplicarProxy(true, () => {
        console.log("Proxy ativado automaticamente.");
      });
    }
  });
}

// Executa no carregamento do service worker
ativarProxySeNecessario();

// Também executa nos eventos formais
chrome.runtime.onStartup.addListener(ativarProxySeNecessario);
chrome.runtime.onInstalled.addListener(ativarProxySeNecessario);
