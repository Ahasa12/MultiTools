package com.example.tool.tools.mediaplayer;

import android.content.Context;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class StreamingServer {

    private final Context context;
    private ServerSocket serverSocket;
    private ExecutorService executor;
    private boolean isRunning = false;
    private int port = 8080;

    public StreamingServer(Context context) {
        this.context = context;
    }

    public void startServer(ServerCallback callback) {
        if (isRunning) return;
        executor = Executors.newCachedThreadPool();
        executor.execute(() -> {
            try {
                serverSocket = new ServerSocket(port);
                isRunning = true;
                String url = getServerUrl();
                if (callback != null) callback.onStarted(url != null ? url : "http://localhost:" + port);

                while (isRunning) {
                    try {
                        Socket client = serverSocket.accept();
                        executor.execute(() -> handleClient(client));
                    } catch (IOException e) {
                        if (isRunning) e.printStackTrace();
                    }
                }
            } catch (IOException e) {
                if (callback != null) callback.onError(e.getMessage());
            }
        });
    }

    public void stopServer() {
        isRunning = false;
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        if (executor != null) executor.shutdownNow();
    }

    private void handleClient(Socket client) {
        try {
            BufferedReader reader = new BufferedReader(
                new InputStreamReader(client.getInputStream()));
            String requestLine = reader.readLine();
            if (requestLine == null) { client.close(); return; }

            String path = requestLine.split(" ")[1];

            if (path.startsWith("/stream/")) {
                String fileName = path.substring("/stream/".length());
                streamFile(fileName, client.getOutputStream());
            } else if (path.equals("/list")) {
                sendFileList(client.getOutputStream());
            } else {
                sendResponse(client.getOutputStream(), "200 OK", "text/plain",
                    "MultiTool Streaming Server".getBytes());
            }
            client.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void streamFile(String fileName, OutputStream out) throws IOException {
        File mediaDir = context.getExternalFilesDir("media");
        File file = new File(mediaDir, fileName);

        if (file.exists()) {
            byte[] data = new byte[(int) file.length()];
            FileInputStream fis = new FileInputStream(file);
            fis.read(data);
            fis.close();
            sendResponse(out, "200 OK", getMimeType(fileName), data);
        } else {
            sendResponse(out, "404 Not Found", "text/plain", "File not found".getBytes());
        }
    }

    private void sendFileList(OutputStream out) throws IOException {
        StringBuilder html = new StringBuilder();
        html.append("<html><head><title>Media Streaming</title></head><body>");
        html.append("<h1>Available Media Files</h1><ul>");

        File mediaDir = context.getExternalFilesDir("media");
        if (mediaDir != null && mediaDir.exists()) {
            File[] files = mediaDir.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.isFile()) {
                        html.append(String.format(
                            "<li><a href='/stream/%s'>%s</a> (%s)</li>",
                            file.getName(), file.getName(), formatSize(file.length())));
                    }
                }
            }
        }
        html.append("</ul></body></html>");
        sendResponse(out, "200 OK", "text/html", html.toString().getBytes());
    }

    private void sendResponse(OutputStream out, String status, String contentType,
                               byte[] body) throws IOException {
        PrintWriter writer = new PrintWriter(out, false);
        writer.print("HTTP/1.1 " + status + "\r\n");
        writer.print("Content-Type: " + contentType + "\r\n");
        writer.print("Content-Length: " + body.length + "\r\n");
        writer.print("Connection: close\r\n");
        writer.print("\r\n");
        writer.flush();
        out.write(body);
        out.flush();
    }

    private String getServerUrl() {
        try {
            List<NetworkInterface> interfaces =
                Collections.list(NetworkInterface.getNetworkInterfaces());
            for (NetworkInterface intf : interfaces) {
                List<InetAddress> addrs = Collections.list(intf.getInetAddresses());
                for (InetAddress addr : addrs) {
                    if (!addr.isLoopbackAddress() && !addr.isLinkLocalAddress()
                            && addr.getAddress().length == 4) {
                        return "http://" + addr.getHostAddress() + ":" + port;
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    private String formatSize(long size) {
        if (size < 1024) return size + " B";
        if (size < 1024 * 1024) return String.format("%.1f KB", size / 1024.0);
        if (size < 1024 * 1024 * 1024) return String.format("%.1f MB", size / (1024.0 * 1024));
        return String.format("%.1f GB", size / (1024.0 * 1024 * 1024));
    }

    private String getMimeType(String fileName) {
        String ext = fileName.contains(".") ?
            fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase() : "";
        switch (ext) {
            case "mp4": return "video/mp4";
            case "avi": return "video/x-msvideo";
            case "mkv": return "video/x-matroska";
            case "mp3": return "audio/mpeg";
            case "wav": return "audio/wav";
            case "flac": return "audio/flac";
            default: return "application/octet-stream";
        }
    }

    public boolean isRunning() { return isRunning; }
    public int getPort() { return port; }
    public void setPort(int port) { this.port = port; }

    public interface ServerCallback {
        void onStarted(String url);
        void onError(String error);
    }
}






