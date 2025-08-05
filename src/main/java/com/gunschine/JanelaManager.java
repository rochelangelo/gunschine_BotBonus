package com.gunschine;

import java.io.File;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.*;
import java.util.concurrent.*;

public class JanelaManager {
    private final List<Process> processos = new ArrayList<>();

    private final int maxJanelas;
    private final Queue<Usuario> filaUsuarios;
    private final ExecutorService pool;
    private final String chromePath;
    private final String url;

    ServidorHttp servidor = ServidorHttp.getInstancia();

    public JanelaManager(int maxJanelas, List<Usuario> usuarios, String chromePath, String url) {
        this.maxJanelas = maxJanelas;
        this.filaUsuarios = new LinkedList<>(usuarios);
        this.pool = Executors.newFixedThreadPool(maxJanelas);
        this.chromePath = chromePath;
        this.url = url;
    }

    public void iniciar() {
        limparDiretoriosTemporarios();

        for (int i = 0; i < maxJanelas; i++) {
            final int posicaoX = i * 420;
            final int threadIndex = i;

            pool.execute(() -> {
                while (true) {
                    Usuario usuario;
                    synchronized (filaUsuarios) {
                        usuario = filaUsuarios.poll();
                    }
                    if (usuario == null) break;

                    try {
                        System.out.println("🔐 Processando: " + usuario.getLogin());
                        processarUsuario(usuario, posicaoX, threadIndex, servidor);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            });
        }

        pool.shutdown();

        limparDiretoriosTemporarios();
    }

    private String jsonString(String input) {
        return "\"" + input.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
    }

    private String gerarDataUrl(String login, String senha, String destinoFinal) {
        String html = """
        <!DOCTYPE html>
        <html>
        <head>
            <meta charset="UTF-8">
            <title>Tela de Login</title>
            <script>
                window.onload = function() {
                    localStorage.setItem("login", '%s');
                    localStorage.setItem("senha", '%s');
                    window.location.href = '%s';
                };
            </script>
            <style>
                body {
                    margin: 0;
                    background-color: #d93a50;
                    color: white;
                    font-family: Arial, sans-serif;
                    font-size: 24px;
                    display: flex;
                    justify-content: center;
                    align-items: center;
                    height: 100vh;
                    text-align: center;
                }
            </style>
        </head>
        <body>
            <div><strong>Executando login para %s...</strong></div>
        </body>
        </html>
        """.formatted(login, senha, destinoFinal, login);

        String base64 = Base64.getEncoder().encodeToString(html.getBytes(StandardCharsets.UTF_8));
        return "data:text/html;base64," + base64;
    }

    private void criarHtmlTela(int numero, String caminho, String login, String senha, String urlDestino) throws IOException {
        String conteudo = """
    <!DOCTYPE html>
    <html>
    <head>
        <meta charset="UTF-8">
        <title>Tela %d</title>
        <script>
             window.onload = function() {
                 const login = %s;
                 const senha = %s;
                 const destino = %s + "?login=" + encodeURIComponent(login) + "&senha=" + encodeURIComponent(senha);
                 window.location.href = destino;
             };
         </script>
        <style>
            body {
                margin: 0;
                background-color: #d93a50;
                color: white;
                font-family: Arial, sans-serif;
                font-size: 24px;
                display: flex;
                justify-content: center;
                align-items: center;
                height: 100vh;
                text-align: center;
            }
        </style>
    </head>
    <body>
        <div><strong>Executando login para %s...</strong></div>
    </body>
    </html>
    """.formatted(
                numero,
                jsonString(login),             // para const login
                jsonString(senha),             // para const senha
                jsonString(urlDestino),        // para const destino
                urlDestino                     // para texto visível na tela
        );

        Files.write(Path.of(caminho), conteudo.getBytes(StandardCharsets.UTF_8));
    }

    private String prepararExtensaoTemporaria(int index) throws IOException {
        String extensaoTemp = "D:/TEMP/extensoes/extensao_" + UUID.randomUUID();
        File destino = new File(extensaoTemp);
        destino.mkdirs();

        Path origemManifest = Path.of("src/main/java/com/gunschine/extensao/manifest.json");
        Path origemScript = Path.of("src/main/java/com/gunschine/extensao/content.js");

        Path destinoManifest = destino.toPath().resolve("manifest.json");
        Path destinoScript = destino.toPath().resolve("content.js");

        Files.copy(origemManifest, destinoManifest, StandardCopyOption.REPLACE_EXISTING);
        Files.copy(origemScript, destinoScript, StandardCopyOption.REPLACE_EXISTING);

        return destino.getAbsolutePath();
    }

    private void processarUsuario(Usuario usuario, int posX, int indice, ServidorHttp servidor) throws IOException, InterruptedException {
        // Criar perfil isolado
        String perfilTemp = "D:/TEMP/perfis/" + UUID.randomUUID();
        new File(perfilTemp).mkdirs();

        // Caminho do HTML da tela temporária
        String htmlPath = "telas/tela" + (indice + 1) + ".html";
        new File("telas").mkdirs();

        criarHtmlTela(indice + 1, htmlPath, usuario.getLogin(), usuario.getSenha(), url);

        String extensaoPath = prepararExtensaoTemporaria(indice);

        String extensaoProxyPath = new File("src/main/java/com/gunschine/gunschine_proxy").getAbsolutePath();

        // Monta o processo do Chrome com o HTML como ponto de entrada
        ProcessBuilder builder = new ProcessBuilder(
                chromePath,
                "--new-window", new File(htmlPath).getAbsolutePath(),
                "--user-data-dir=" + perfilTemp,
                "--window-position=" + posX + ",0",
                "--window-size=400,600",
                "--no-first-run",
                "--no-default-browser-check",
                "--disable-extensions-except=" + extensaoPath + "," + extensaoProxyPath,
                "--load-extension=" + extensaoPath + "," + extensaoProxyPath
        );

        Process processo = builder.start();
        processos.add(processo);
        System.out.println("🌐 Chrome aberto para " + usuario.getLogin());

        servidor.registrarUsuario(usuario.getLogin());
        boolean finalizado = servidor.aguardarFinalizacao(usuario.getLogin(), 40);
        if (finalizado) {
            System.out.println("✅ Finalização confirmada: " + usuario.getLogin());
        } else {
            System.out.println("⚠️ Timeout esperando: " + usuario.getLogin());
        }

        if (processo.isAlive()) {
            processo.destroy();
            System.out.println("❎ Chrome fechado para " + usuario.getLogin());
        }
    }


    public void fecharTodos() {
        System.out.println("Fechando todos os processos do Chrome...");
        for (Process processo : processos) {
            System.out.println(processo);
            processo.destroyForcibly();
        }
        processos.clear();
    }


    private void limparDiretoriosTemporarios() {
        try {
            Files.walk(Path.of("D:/TEMP/extensoes"))
                    .sorted(Comparator.reverseOrder())
                    .map(Path::toFile)
                    .forEach(File::delete);

            Files.walk(Path.of("D:/TEMP/perfis"))
                    .sorted(Comparator.reverseOrder())
                    .map(Path::toFile)
                    .forEach(File::delete);

            System.out.println("🧹 Diretórios temporários limpos.");
        } catch (IOException e) {
            System.err.println("⚠️ Falha ao limpar diretórios temporários: " + e.getMessage());
        }
    }
}
