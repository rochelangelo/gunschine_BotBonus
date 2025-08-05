const http = require("http");
const net = require("net");
const fs = require("fs");
const path = require("path");

const CONFIG_PATH = path.join(__dirname, "../src/main/java/com/gunschine/gunschine_proxy/config.json");

function carregarConfig() {
  try {
    const raw = fs.readFileSync(CONFIG_PATH, "utf-8");
    return JSON.parse(raw);
  } catch (err) {
    console.error("Erro ao ler config.json:", err.message);
    process.exit(1);
  }
}

const remoteProxy = carregarConfig();

const server = http.createServer();

server.on("connect", (req, clientSocket, head) => {
  const proxySocket = net.connect(remoteProxy.port, remoteProxy.host, () => {
    const connectRequest =
      `CONNECT ${req.url} HTTP/1.1\r\n` +
      `Host: ${req.url}\r\n` +
      `Proxy-Authorization: Basic ${Buffer.from(remoteProxy.auth).toString(
        "base64"
      )}\r\n` +
      `Connection: keep-alive\r\n\r\n`;

    proxySocket.write(connectRequest);
  });

  let responseBuffer = "";

  proxySocket.on("data", function onResponse(chunk) {
    responseBuffer += chunk.toString();

    if (responseBuffer.includes("\r\n\r\n")) {
      console.log("Resposta do proxy remoto:\n" + responseBuffer);
      if (/^HTTP\/\d\.\d 200/.test(responseBuffer)) {
        clientSocket.write("HTTP/1.1 200 Connection Established\r\n\r\n");
        proxySocket.removeListener("data", onResponse);

        // ⚠️ Encaminha o buffer restante do handshake
        if (head && head.length > 0) {
          proxySocket.write(head);
        }

        // Estabelece túnel bidirecional
        clientSocket.pipe(proxySocket);
        proxySocket.pipe(clientSocket);
      } else {
        clientSocket.end("HTTP/1.1 502 Proxy Error\r\n\r\n");
        proxySocket.end();
      }
    }
  });

  proxySocket.on("error", (err) => {
    console.error("Erro no proxy remoto:", err.message);
    clientSocket.end("HTTP/1.1 502 Proxy Error\r\n\r\n");
  });

  clientSocket.on("error", () => {
    proxySocket.end();
  });
});

server.listen(3128, () => {
  console.log("Proxy local escutando em http://127.0.0.1:3128");
});
