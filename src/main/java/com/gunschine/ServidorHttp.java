package com.gunschine;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public class ServidorHttp extends Thread {
    private final int porta;
    private static ServidorHttp instancia;
    private final Set<String> usuariosFinalizados = Collections.synchronizedSet(new HashSet<>());

    private ServidorHttp(int porta) {
        this.porta = porta;
        new Thread(() -> run(porta)).start();
    }

    public static synchronized ServidorHttp getInstancia() {
        if (instancia == null) {
            instancia = new ServidorHttp(9999);
        }
        return instancia;
    }

    private String ultimoUsuario;

    public String getUltimoUsuario() {
        return ultimoUsuario;
    }

    private final Map<String, CountDownLatch> sincronizadores = new ConcurrentHashMap<>();

    public void registrarUsuario(String usuario) {
        sincronizadores.put(usuario, new CountDownLatch(1));
    }

    public void notificarFinalizacao(String usuario) {
        CountDownLatch latch = sincronizadores.get(usuario);
        if (latch != null) {
            latch.countDown();
        }
    }

    public boolean aguardarFinalizacao(String usuario, int segundos) throws InterruptedException {
        CountDownLatch latch = sincronizadores.get(usuario);
        if (latch != null) {
            return latch.await(segundos, TimeUnit.SECONDS);
        }
        return false;
    }

    public void run(int porta) {
        try (ServerSocket servidor = new ServerSocket(porta)) {
            while (true) {
                Socket cliente = servidor.accept();
                new Thread(() -> processarRequisicao(cliente)).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void processarRequisicao(Socket cliente) {
        try {
            byte[] buffer = new byte[1024];
            int lidos = cliente.getInputStream().read(buffer);
            String req = new String(buffer, 0, lidos);

            if (req.startsWith("GET /finalizado")) {
                int ini = req.indexOf("usuario=") + 8;
                int fim = req.indexOf(" ", ini);
                String usuario = req.substring(ini, fim).replace("%40", "@");

                ultimoUsuario = usuario;
                System.out.println("✅ Automação finalizada para: " + usuario);
                notificarFinalizacao(usuario);

                // resposta mínima HTTP 200
                String httpOk = "HTTP/1.1 200 OK\r\nContent-Length: 0\r\n\r\n";
                cliente.getOutputStream().write(httpOk.getBytes());
            }

            cliente.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
