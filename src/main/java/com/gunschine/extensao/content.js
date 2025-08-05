(function () {
  console.log("🔧 Extensão ativa - executando script de busca do Bonus...");

  const urlParams = new URLSearchParams(window.location.search);
  const login = urlParams.get("login");
  const senha = urlParams.get("senha");

  if (login && senha) {
    console.log("🔐 Injetando login e senha via content.js");
    localStorage.setItem("login", login);
    localStorage.setItem("senha", senha);
  } else {
    console.log("⚠️ Parâmetros não encontrados na URL");
  }

  function iniciar() {
    setTimeout(async () => {
      function sleep(ms) {
        return new Promise((resolve) => setTimeout(resolve, ms));
      }

      try {
        await sleep(10000);
        const tentarClicarLogin = setInterval(() => {
          const botao = document.getElementById("loginTabButton");

          console.log("🔧 Botão de login encontrado:", botao);
          if (botao) {
            botao.click();
            console.log("🔧 Botão de login encontrado e clicado.");
            clearInterval(tentarClicarLogin);
          } else {
            console.log("⏳ Aguardando botão de login...");
          }
        }, 500);

        const tentarPreencher = setInterval(() => {
          const campoUsuario = document.querySelector(
            'input[data-input-name="account"]'
          );
          const campoSenha = document.querySelector(
            'input[data-input-name="userpass"]'
          );

          if (campoUsuario && campoSenha) {
            // const usuario = localStorage.getItem("login") || "usuario_default";
            // const senha = localStorage.getItem("senha") || "senha_default";

            // const params = new URLSearchParams(window.location.search);
            const usuario =
              localStorage.getItem("login") ||
              new URLSearchParams(location.search).get("login") ||
              "usuario_default";
            const senha =
              localStorage.getItem("senha") ||
              new URLSearchParams(location.search).get("senha") ||
              "senha_default";

            // Preenche os campos
            campoUsuario.value = usuario;
            campoSenha.value = senha;

            // Simula eventos de digitação (para alguns sites reagirem corretamente)
            campoUsuario.dispatchEvent(new Event("input", { bubbles: true }));
            campoSenha.dispatchEvent(new Event("input", { bubbles: true }));

            // Verifica se estão realmente preenchidos
            if (campoUsuario.value === usuario && campoSenha.value === senha) {
              console.log("✅ Campos preenchidos corretamente.");

              // Aqui você pode chamar a próxima ação, como clicar no botão de login
              const botaoLogin = document.getElementById("botaoDeLogin");
              if (botaoLogin) {
                botaoLogin.click();
                console.log("🚀 Login iniciado!");
              }

              clearInterval(tentarPreencher); // Para o loop
            } else {
              console.log("⏳ Ainda não preenchido corretamente...");
            }
          } else {
            console.log("🔍 Aguardando campos aparecerem...");
          }
        }, 500);

        await sleep(1000);

        const tentarLogar = setInterval(() => {
          const botaoLogin = document.getElementById("insideLoginSubmitClick");

          if (botaoLogin) {
            // Cria uma sequência real de eventos
            botaoLogin.dispatchEvent(
              new MouseEvent("mouseover", { bubbles: true })
            );
            botaoLogin.dispatchEvent(
              new MouseEvent("mousedown", { bubbles: true })
            );
            botaoLogin.dispatchEvent(
              new MouseEvent("mouseup", { bubbles: true })
            );
            botaoLogin.dispatchEvent(
              new MouseEvent("click", { bubbles: true })
            );
            console.log("🔧 Botão de login encontrado e clicado.");
            clearInterval(tentarLogar);
          } else {
            console.log("⏳ Aguardando botão de login...");
          }
        }, 500);

        await sleep(2000);

        const fecharPopupsEmLoop = setInterval(() => {
          const botoes = document.querySelectorAll(
            ".ui-dialog-close-box__icon"
          );
          let algumFechado = false;

          botoes.forEach((botao) => {
            if (botao.offsetParent !== null) {
              botao.click();
              algumFechado = true;
            }
          });

          if (!algumFechado) {
            clearInterval(fecharPopupsEmLoop);
            console.log("✅ Todos os popups foram fechados.");
          } else {
            console.log("⏳ Fechando popups restantes...");
          }
        }, 600);

        await sleep(2000);

        const clicaPromocao = setInterval(() => {
          const elementos = document.querySelectorAll("span._text_gtdvm_113");

          const alvo = Array.from(elementos).find(
            (el) => el.textContent.trim() === "Promoção"
          );

          if (alvo) {
            console.log("🎯 Elemento encontrado:", alvo);
            alvo.click();
            clearInterval(clicaPromocao);
          } else {
            console.log("⏳ Aguardando botão de promoção...");
          }
        }, 500);

        const clicaRecompensas = setInterval(() => {
          const elementos = document.querySelectorAll("div");

          const alvo = Array.from(elementos).find(
            (el) => el.textContent.trim().toLowerCase() === "recompensas"
          );

          if (alvo && alvo.offsetParent !== null) {
            alvo.dispatchEvent(new MouseEvent("mouseover", { bubbles: true }));
            alvo.dispatchEvent(new MouseEvent("mousedown", { bubbles: true }));
            alvo.dispatchEvent(new MouseEvent("mouseup", { bubbles: true }));
            alvo.dispatchEvent(new MouseEvent("click", { bubbles: true }));

            console.log("✅ Botão 'Recompensas' clicado (por texto).");
            clearInterval(clicaRecompensas);
          } else {
            console.log("⏳ Aguardando 'Recompensas' estar visível...");
          }
        }, 500);

        const clicaReceber = setInterval(async () => {
          const spans = document.querySelectorAll("div._collect-txt_o3pa6_46");

          const alvo = Array.from(spans).find(
            (el) => el.textContent.trim() === "Receber"
          );

          if (alvo) {
            const botao = alvo.closest("button");

            if (botao) {
              botao.removeAttribute("disabled");
              botao.classList.remove("ui-button--disabled");

              console.log("🔧 Botão 'Receber' preparado para clique.");

              // Simula clique com todos os eventos (para sites que escutam eventos específicos)
              botao.dispatchEvent(
                new MouseEvent("mouseover", { bubbles: true })
              );
              botao.dispatchEvent(
                new MouseEvent("mousedown", { bubbles: true })
              );
              botao.dispatchEvent(new MouseEvent("mouseup", { bubbles: true }));
              botao.dispatchEvent(new MouseEvent("click", { bubbles: true }));
              console.log("✅ Botão 'Receber' clicado.");
              clearInterval(clicaReceber);

              await sleep(10000);

              //    window.location.href = 'https://api.myip.com/'; //remover

              await sleep(10000);

              fetch(
                `http://localhost:9999/finalizado?usuario=${encodeURIComponent(
                  localStorage.getItem("login") || "desconhecido"
                )}`
              )
                .then(() => console.log("📬 Notificação enviada ao Java."))
                .catch((err) =>
                  console.error("❌ Erro ao notificar o Java:", err)
                );
            } else {
              console.log("❌ Não foi possível localizar o botão pai.");
            }
          } else {
            console.log("❌ Texto 'Receber' não encontrado.");
          }
        }, 500);
      } catch (e) {
        console.error("Erro na extensão:", e);
      }
    }, 3000);
  }

  if (document.readyState === "loading") {
    window.addEventListener("DOMContentLoaded", iniciar);
  } else {
    iniciar();
  }
})();
