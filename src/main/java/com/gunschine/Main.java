package com.gunschine;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.DirectoryChooser;
import javafx.stage.Stage;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

import static com.gunschine.ChromeProcessManager.criarArquivoConfig;

public class Main extends Application {

    private Process proxyProcess;

    private ChromeProcessManager chromeManager;
    private JanelaManager janelaManager;

    private TextField urlField = new TextField();
    private TextField proxyField = new TextField();
    private Spinner<Integer> qtdTelasSpinner = new Spinner<>(1, 20, 5);
    private TextField chromePathField = new TextField("C:/Program Files/Google/Chrome/Application/chrome.exe");
    private TextField senhaPadraoField = new TextField();
    private TextArea usuariosArea = new TextArea();

    private Button btnAbrirJanelas = new Button("Abrir Janelas");
    private Button btnIniciaProxy = new Button("Iniciar Server Proxy");
    private Button btnIniciarAcoes = new Button("Iniciar Ações");
    private Button btnFecharJanelas = new Button("Fechar Janelas");

    private void showAlert(String titulo, String mensagem) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        alert.showAndWait();
    }

    private void iniciarProxyNode() {
        try {
            String nodeScriptPath = "bridge_proxy/proxy-bridge.js";
            ProcessBuilder builder = new ProcessBuilder("node", nodeScriptPath);
            builder.directory(new File("."));
            builder.redirectErrorStream(true);
            proxyProcess = builder.start();

            BufferedReader reader = new BufferedReader(new InputStreamReader(proxyProcess.getInputStream()));
            new Thread(() -> {
                String line;
                try {
                    while ((line = reader.readLine()) != null) {
                        System.out.println("[Node] " + line);
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }).start();

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erro ao iniciar proxy Node.js", e.getMessage());
        }
    }


    @Override
    public void start(Stage stage) {

        // Adiciona shutdown hook
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("🧹 Encerrando aplicação...");
        }));

        Label titulo = new Label("GUNSCHINE BOT");
        titulo.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        Button btnSelecionarChrome = new Button("...");

        btnSelecionarChrome.setOnAction(e -> {
            DirectoryChooser chooser = new DirectoryChooser();
            chooser.setTitle("Escolher pasta do navegador");
            File selected = chooser.showDialog(stage);
            if (selected != null) {
                chromePathField.setText(selected.getAbsolutePath());
            }
        });

        GridPane form = new GridPane();
        form.setVgap(10);
        form.setHgap(5);
        form.setPadding(new Insets(20));

        int row = 0;

        form.add(titulo, 0, row++, 2, 1);

        form.add(new Label("URL:"), 0, row);
        form.add(urlField, 1, row++);

        form.add(new Label("Proxy:"), 0, row);
        proxyField.setPromptText("ex: ip:porta:usuario:senha");
        form.add(proxyField, 1, row++);

        form.add(new Label("Quantidade de Telas:"), 0, row);
        form.add(qtdTelasSpinner, 1, row++);

        form.add(new Label("Caminho do navegador (path):"), 0, row);
        HBox chromeBox = new HBox(5, chromePathField, btnSelecionarChrome);
        form.add(chromeBox, 1, row++);

        form.add(new Label("Senha padrão dos Usuários:"), 0, row);
        form.add(senhaPadraoField, 1, row++);

        form.add(new Label("Usuários para Login:"), 0, row);
        usuariosArea.setPromptText("Digite login,senha por linha");
        usuariosArea.setPrefRowCount(4);
        form.add(usuariosArea, 1, row++);

        HBox botoesBox = new HBox(10, btnIniciaProxy, btnIniciarAcoes, btnFecharJanelas);
        form.add(botoesBox, 1, row++);

        Scene scene = new Scene(form, 550, 400);
        stage.setScene(scene);
        stage.setTitle("Gunschine Bot");
        stage.show();

        btnAbrirJanelas.setOnAction(e -> {
            chromeManager = new ChromeProcessManager(chromePathField.getText());
            int qtd = qtdTelasSpinner.getValue();
            String url = urlField.getText();

            String[] partesProxy = proxyField.getText().split(":");
            if (partesProxy.length != 4) {
                showAlert("Erro", "Proxy inválido! Use o formato ip:porta:usuario:senha");
                return;
            }

            String ip = partesProxy[0];
            int porta = Integer.parseInt(partesProxy[1]);
            String auth = partesProxy[2] + ":" + partesProxy[3];

            try {
                for (int i = 0; i < qtd; i++) {
                    chromeManager.abrirJanela(url);
                }
                criarArquivoConfig("src/main/java/com/gunschine", ip, porta, auth);
                iniciarProxyNode();
            } catch (IOException ex) {
                ex.printStackTrace();
                showAlert("Erro ao abrir o Chrome", ex.getMessage());
            }
        });

        btnIniciaProxy.setOnAction(e -> {
            String[] partesProxy = proxyField.getText().split(":");
            if (partesProxy.length != 4) {
                showAlert("Erro", "Proxy inválido! Use o formato ip:porta:usuario:senha");
                return;
            }

            String ip = partesProxy[0];
            int porta = Integer.parseInt(partesProxy[1]);
            String auth = partesProxy[2] + ":" + partesProxy[3];

            criarArquivoConfig("src/main/java/com/gunschine", ip, porta, auth);
            iniciarProxyNode();
        });

        btnFecharJanelas.setOnAction(e -> {
            if (chromeManager != null) {
                chromeManager.fecharTodos();
            }
            if (janelaManager != null) {
                janelaManager.fecharTodos();
            }
        });

        btnIniciarAcoes.setOnAction(e -> {
            String[] linhas = usuariosArea.getText().split("\\n");
            List<Usuario> usuarios = new ArrayList<>();
            String senhaPadrao = senhaPadraoField.getText();

            for (String linha : linhas) {
                String login = linha.trim();
                if (!login.isEmpty()) {
                    usuarios.add(new Usuario(login, senhaPadrao, proxyField.getText()));
                }
            }

            if (usuarios.isEmpty()) {
                showAlert("Erro", "Nenhum usuário válido foi informado.");
                return;
            }

            int janelas = qtdTelasSpinner.getValue();
            String chromePath = chromePathField.getText();
            String url = urlField.getText();

            janelaManager = new JanelaManager(janelas, usuarios, chromePath, url);
            janelaManager.iniciar();
        });

        stage.setOnCloseRequest(event -> {
            if (proxyProcess != null && proxyProcess.isAlive()) {
                System.out.println("Encerrando proxy Node.js...");
                proxyProcess.destroy(); // tenta encerrar graciosamente
            }
        });
    }

    public static void main(String[] args) {
        ServidorHttp.getInstancia();
        launch(args);
    }
}
