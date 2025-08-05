package com.gunschine;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class ChromeProcessManager {

    private final List<Process> processos = new ArrayList<>();
    private final String caminhoChrome;

    public ChromeProcessManager(String caminhoChrome) {
        this.caminhoChrome = caminhoChrome;
    }

    public void abrirJanela(String url) throws IOException {
        //mudar para abrir um html de "boas vindas"
        //encerra o processos quando começa as acões

//        ProcessBuilder builder = new ProcessBuilder(caminhoChrome, "--new-window", url);

        String perfilTemp = "D:/TEMP_GUNSCHINE/profiles/profile_" + System.currentTimeMillis();
        ProcessBuilder builder = new ProcessBuilder(
                caminhoChrome,
                "--new-window",
                "--user-data-dir=" + perfilTemp,
                url
        );

        Process processo = builder.start();
        processos.add(processo);
    }

    public void fecharTodos() {
        System.out.println("Fechando todos os processos do Chrome...");
        for (Process processo : processos) {
            System.out.println(processo);
            processo.destroyForcibly();
//            if (processo.isAlive()) {
////                processo.destroy();
//            }
        }
        processos.clear();
    }

    public static void criarArquivoConfig(String extensaoPath, String host, int port, String auth) {
        try {
            String json = String.format("""
            {
              "host": "%s",
              "port": %d,
              "auth": "%s"
            }
            """, host, port, auth);

            Path path = Paths.get(extensaoPath, "gunschine_proxy", "config.json");
            Files.createDirectories(path.getParent());

            try (FileWriter writer = new FileWriter(path.toFile())) {
                writer.write(json);
            }

            System.out.println("Arquivo config.json criado em: " + path.toAbsolutePath());
        } catch (IOException e) {
            System.err.println("Erro ao criar config.json: " + e.getMessage());
        }
    }

    public int getTotalProcessos() {
        return processos.size();
    }
}
