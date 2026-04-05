package org.example;

import java.io.IOException;
import java.io.InputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.net.HttpURLConnection;
import java.net.Socket;
import java.net.URL;
import java.io.OutputStream;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.List;
import java.util.ArrayList;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

public class EtiquetaPaleteAuto {
    private static final Path BASE_DIR = Paths.get("C:\\EtiquetaPaleteAuto");
    private static final Path LOG_FILE = BASE_DIR.resolve("log.txt");
    private static final Path CONFIG_FILE = BASE_DIR.resolve("config.txt");
    private static final Gson GSON = new Gson();

    public static void main(String[] args) {
        try {
            if (!Files.exists(BASE_DIR)) {
                Files.createDirectories(BASE_DIR);
            }
        } catch (Exception ignored) {
        }
        Path destinoDir = null;
        boolean imprimirDireto = false;
        try {
            String cfgConteudo = lerRecursoOuDisco("config.txt", CONFIG_FILE);
            Map<String, String> cfg = lerCamposDeConteudo(cfgConteudo);
            String printerPath = nv(cfg.get("PRINTERPATH"));
            String printerTcp = nv(cfg.get("PRINTERTCP"));
            imprimirDireto = (!printerPath.isEmpty() || !printerTcp.isEmpty());
        } catch (Exception ignored) {
        }
        if (!imprimirDireto) {
            try {
                destinoDir = lerDestino();
            } catch (Exception e) {
                escreverLog("ERRO ao ler destino: " + e.getMessage());
                return;
            }
            try {
                if (!Files.exists(destinoDir)) {
                    Files.createDirectories(destinoDir);
                }
            } catch (Exception e) {
                escreverLog("ERRO ao criar destino: " + e.getMessage());
                return;
            }
        }

        if (processarConsultaEDarCopy(destinoDir)) {
            return;
        }
        escreverLog("CONSULTA não realizada ou sem resultados; etiqueta não gerada");
    }

    private static String construirConteudo() throws IOException {
        Path camposFile = BASE_DIR.resolve("dadosenvio_campos.txt");
        String camposConteudo = null;
        try {
            camposConteudo = lerRecursoOuDisco("dadosenvio_campos.txt", camposFile);
        } catch (IOException ignored) {
        }
        if (camposConteudo != null) {
            Map<String, String> campos = lerCamposDeConteudo(camposConteudo);
            String codbarra = nv(campos.get("CODBARRA"));
            String descrprod = nv(campos.get("DESCRPROD"));
            String marca = nv(campos.get("MARCA"));
            String qtdneg = nv(alias(campos, "QTDNEG", "QUANT"));
            String controle = nv(campos.get("CONTROLE"));
            String dtfab = nv(campos.get("DTFAB"));
            String dtval = nv(campos.get("DTVAL"));
            String chave = nv(campos.get("CHAVE"));
            String idpalete = nv(campos.get("IDPALETE"));
            String codprod = nv(campos.get("CODPROD"));
            String nunota = nv(campos.get("NUNOTA"));
            String sequencia = nv(campos.get("SEQUENCIA"));
            
            if (chave.isEmpty() && !codprod.isEmpty() && !controle.isEmpty()) {
                String seq = "01";
                chave = "00"+nunota + seq + "00000" + codprod + controle;
                escreverLog("QR Code gerado: " + chave);
            }
            
            String txCod = codbarra.isEmpty() ? "" : "Cod: " + codbarra;
            String txQtdVol = qtdneg.isEmpty() ? "" : "Quant.: " + qtdneg;
            String txLot = controle.isEmpty() ? "" : "Lote: " + controle;
            String s = "";
            s = s + "^XA";
            int xShift = lerXShift();
            s = s + "^LS" + xShift + ",0";
            s = s + "^CF0,100";
            s = s + "^FO060,30^FD" + txCod + "^FS";
            s = s + "^FO600,50";
            s = s + "^BQN,2,7";
            s = s + "^FDQA," + chave + "^FS";
            s = s + "^CF0,60";
            s = s + "^FO060,160^FD" + txQtdVol + "^FS";
            s = s + "^CF0,55";
            s = s + "^FO060,250^FD" + txLot + "^FS";
            s = s + "^BY4,2,130";
            s = s + "^FO150,350^BC^FD" + codprod + "^FS";
            s = s + "^XZ";
            return s;
        } else {
            Path etiqueta = BASE_DIR.resolve("Etiqueta.txt");
            String s = lerRecursoOuDisco("Etiqueta.txt", etiqueta);
            return s;
        }
    }

    private static Path lerDestino() throws IOException {
        String cfg = lerRecursoOuDisco("config.txt", CONFIG_FILE);
        Map<String, String> m = lerCamposDeConteudo(cfg);
        String v = nv(m.get("DESTINO"));
        if (!v.isEmpty()) {
            return Paths.get(v);
        }
        throw new IOException("Chave 'destino' não definida");
    }

    private static void escreverLog(String msg) {
        String linha = DateTimeFormatter.ofPattern("yyyyMMddHHmmss").format(LocalDateTime.now()) + " - " + msg + System.lineSeparator();
        try {
            Files.write(LOG_FILE, linha.getBytes(StandardCharsets.UTF_8), StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException ignored) {
        }
    }

    private static Map<String, String> lerCampos(Path arquivo) throws IOException {
        Map<String, String> m = new HashMap<>();
        for (String l : Files.readAllLines(arquivo, StandardCharsets.UTF_8)) {
            String linha = l.trim();
            if (linha.isEmpty()) continue;
            if (linha.startsWith("#") || linha.startsWith(";")) continue;
            int idx = linha.indexOf('=');
            if (idx <= 0) continue;
            String k = linha.substring(0, idx).trim().toUpperCase();
            String v = linha.substring(idx + 1).trim();
            m.put(k, v);
        }
        if (m.containsKey("QUANT") && !m.containsKey("QTDNEG")) {
            m.put("QTDNEG", m.get("QUANT"));
        }
        return m;
    }

    private static String nv(String s) {
        if (s == null) return "";
        return s;
    }

    private static String alias(Map<String, String> m, String preferido, String alternativo) {
        if (m.containsKey(preferido)) return m.get(preferido);
        return m.getOrDefault(alternativo, "");
    }

    private static int lerXShift() {
        try {
            String cfg = lerRecursoOuDisco("config.txt", CONFIG_FILE);
            Map<String, String> m = lerCamposDeConteudo(cfg);
            String v = nv(m.get("XSHIFT"));
            if (v.isEmpty()) return 0;
            return Integer.parseInt(v.trim());
        } catch (Exception ignored) {
        }
        return 0;
    }
    private static boolean processarConsultaEDarCopy(Path destinoDir) {
        try {
            String cfgConteudo = lerRecursoOuDisco("config.txt", CONFIG_FILE);
            Map<String, String> cfg = lerCamposDeConteudo(cfgConteudo);
            String consultaNome = nv(cfg.get("SQLCONSULTAFILE"));
            String updateNome = nv(cfg.get("SQLUPDATEFILE"));
            String printerPath = nv(cfg.get("PRINTERPATH"));
            String printerTcp = nv(cfg.get("PRINTERTCP"));
            
            boolean imprimirDireto = (!printerPath.isEmpty() || !printerTcp.isEmpty());
            String srvPort = lerSrvPort(cfg);
            if (!srvPort.isEmpty()) {
                if (consultaNome.isEmpty()) {
                    return false;
                }
                String baseUrl = montarBaseUrl(srvPort);
                String nomUsu = nv(cfg.get("NOMUSU"));
                if (nomUsu.isEmpty()) nomUsu = "ADMIN";
                String interno = nv(cfg.get("INTERNO"));
                if (interno.isEmpty()) interno = "SYNC550V";
                String session = sankhyaLogin(baseUrl, nomUsu, interno);
                String sqlConsulta = lerRecursoOuDisco(consultaNome, BASE_DIR.resolve(consultaNome));
                List<List<Object>> rows = sankhyaExecuteQuery(baseUrl, session, sqlConsulta);
                int count = 0;
                for (List<Object> row : rows) {
                    String codprod = nv(objToString(row, 0));
                    String nunota = nv(objToString(row, 1));
                    String codbarra = nv(objToString(row, 2));
                    String qtdneg = nv(objToString(row, 3));
                    String controle = nv(objToString(row, 4));
                    String sequencia = nv(objToString(row, 5));
                    String chave = "";
                    if (!codprod.isEmpty() && !controle.isEmpty()) {
                        String seq = sequencia.isEmpty() ? "01" : sequencia;
                        chave = "00" + nunota + seq + "00000" + codprod + controle;
                        escreverLog("QR Code gerado: " + chave);
                    }
                    String txCod = codbarra.isEmpty() ? "" : "Cod: " + codbarra;
                    String txQtdVol = qtdneg.isEmpty() ? "" : "Quant.: " + qtdneg;
                    String txLot = controle.isEmpty() ? "" : "Lote: " + controle;
                    String s = "";
                    s = s + "^XA";
                    int xShift2 = lerXShift();
                    s = s + "^LS" + xShift2 + ",0";
                    s = s + "^CF0,100";
                    s = s + "^FO060,30^FD" + txCod + "^FS";
                    s = s + "^FO600,50";
                    s = s + "^BQN,2,7";
                    s = s + "^FDQA," + chave + "^FS";
                    s = s + "^CF0,60";
                    s = s + "^FO060,160^FD" + txQtdVol + "^FS";
                    s = s + "^CF0,55";
                    s = s + "^FO060,250^FD" + txLot + "^FS";
                    s = s + "^BY4,2,130";
                    s = s + "^FO150,350^BC^FD" + codprod + "^FS";
                    s = s + "^XZ";
                    boolean sucessoOutput = false;
                    if (imprimirDireto) {
                        boolean impresso = enviarZpl(s, printerPath, printerTcp);
                        if (impresso) {
                            escreverLog("SUCESSO: impressão enviada");
                            sucessoOutput = true;
                        } else {
                            escreverLog("ERRO: falha ao enviar impressão");
                        }
                    } else {
                        String nome = "Etiqueta_" + DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS").format(LocalDateTime.now()) + "_" + count + ".txt";
                        Path destinoArquivo = destinoDir.resolve(nome);
                        Files.write(destinoArquivo, s.getBytes(StandardCharsets.UTF_8), StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
                        escreverLog("SUCESSO: cópia realizada para " + destinoArquivo);
                        sucessoOutput = true;
                    }
                    if (sucessoOutput && !updateNome.isEmpty()) {
                        String sqlUpd = lerRecursoOuDisco(updateNome, BASE_DIR.resolve(updateNome));
                        String sqlUpdFinal = substituirParametrosSql(sqlUpd, codprod, controle);
                        sankhyaExecuteQuery(baseUrl, session, sqlUpdFinal);
                        escreverLog("Registro marcado como IMPRESSO='S'");
                    }
                    count++;
                    if (count >= 2) break;
                }
                return count > 0;
            }
            escreverLog("Config não tem SRVPORT/SERVIDOR; execução via API não configurada");
            return false;
        } catch (Exception e) {
            escreverLog("ERRO na consulta/atualização: " + e.getMessage());
            return false;
        }
    }

    private static String objToString(List<Object> row, int index) {
        if (row == null) return "";
        if (index < 0 || index >= row.size()) return "";
        Object v = row.get(index);
        if (v == null) return "";
        if (v instanceof Double) {
            double d = (Double) v;
            long l = (long) d;
            if (Math.abs(d - l) < 0.0000001) return String.valueOf(l);
        }
        return String.valueOf(v);
    }

    private static String lerSrvPort(Map<String, String> cfg) {
        String v = nv(cfg.get("SRVPORT"));
        if (!v.isEmpty()) return v;
        v = nv(cfg.get("SERVIDOR"));
        if (!v.isEmpty()) return v;
        v = nv(cfg.get("SANKHYASERVER"));
        if (!v.isEmpty()) return v;
        v = nv(cfg.get("MGEURL"));
        if (!v.isEmpty()) return v;
        return "";
    }

    private static String montarBaseUrl(String srvPortOrUrl) {
        String v = nv(srvPortOrUrl).trim();
        if (v.isEmpty()) return "";
        if (v.startsWith("http://") || v.startsWith("https://")) return v;
        return "http://" + v;
    }

    private static String sankhyaLogin(String baseUrl, String nomUsu, String interno) throws IOException {
        Map<String, Object> payload = new HashMap<>();
        payload.put("serviceName", "MobileLoginSP.login");
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("NOMUSU", singletonDollar(nomUsu));
        requestBody.put("INTERNO", singletonDollar(interno));
        requestBody.put("KEEPCONNECTED", singletonDollar("S"));
        payload.put("requestBody", requestBody);
        String json = GSON.toJson(payload);
        String url = baseUrl + "/mge/service.sbr?serviceName=MobileLoginSP.login&outputType=json";
        Map<String, Object> root = parseJsonMap(httpPostJson(url, json));
        int status = asInt(root.get("status"));
        if (status != 1) {
            throw new IOException("Login falhou: " + nv(objToString(root.get("statusMessage"))));
        }
        Map<String, Object> responseBody = asMap(root.get("responseBody"));
        Object jsessionidObj = responseBody.get("jsessionid");
        if (jsessionidObj instanceof Map) {
            Map<?, ?> m = (Map<?, ?>) jsessionidObj;
            if (!m.isEmpty()) {
                Object any = m.values().iterator().next();
                return String.valueOf(any);
            }
        }
        if (jsessionidObj != null) return String.valueOf(jsessionidObj);
        throw new IOException("Login falhou: jsessionid ausente");
    }

    private static Map<String, Object> singletonDollar(String value) {
        Map<String, Object> m = new HashMap<>();
        m.put("$", value);
        return m;
    }

    private static List<List<Object>> sankhyaExecuteQuery(String baseUrl, String session, String sql) throws IOException {
        Map<String, Object> payload = new HashMap<>();
        payload.put("serviceName", "DbExplorerSP.executeQuery");
        Map<String, Object> requestBody = new HashMap<>();
        String sqlOneLine = sql.replace("\r", " ").replace("\n", " ");
        requestBody.put("sql", sqlOneLine);
        payload.put("requestBody", requestBody);
        String json = GSON.toJson(payload);
        String url = baseUrl + "/mge/service.sbr?serviceName=DbExplorerSP.executeQuery&outputType=json&mgeSession=[" + session + "]";
        Map<String, Object> root = parseJsonMap(httpPostJson(url, json));
        int status = asInt(root.get("status"));
        if (status != 1) {
            throw new IOException("DbExplorerSP.executeQuery falhou: " + nv(objToString(root.get("statusMessage"))));
        }
        Map<String, Object> responseBody = asMap(root.get("responseBody"));
        Object rowsObj = responseBody.get("rows");
        if (rowsObj == null) return new ArrayList<>();
        List<?> rowsRaw = (List<?>) rowsObj;
        List<List<Object>> rows = new ArrayList<>();
        for (Object r : rowsRaw) {
            if (r instanceof List) {
                List<?> rr = (List<?>) r;
                List<Object> row = new ArrayList<>();
                row.addAll(rr);
                rows.add(row);
            }
        }
        return rows;
    }

    private static String substituirParametrosSql(String sql, String codprod, String controle) {
        String s = sql;
        s = s.replace(":CODPROD", codprod.replace("'", "''"));
        s = s.replace(":CONTROLE", "'" + controle.replace("'", "''") + "'");
        return s;
    }

    private static String httpPostJson(String urlStr, String body) throws IOException {
        URL url = new URL(urlStr);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setConnectTimeout(30000);
        conn.setReadTimeout(60000);
        conn.setDoOutput(true);
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setRequestProperty("Accept", "application/json");
        byte[] bytes = body.getBytes(StandardCharsets.ISO_8859_1);
        conn.setRequestProperty("Content-Length", String.valueOf(bytes.length));
        try (OutputStream os = conn.getOutputStream()) {
            os.write(bytes);
        }
        int code = conn.getResponseCode();
        InputStream is = (code >= 200 && code < 300) ? conn.getInputStream() : conn.getErrorStream();
        if (is == null) throw new IOException("HTTP " + code + " sem corpo");
        try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.ISO_8859_1))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) sb.append(line);
            return sb.toString();
        } finally {
            conn.disconnect();
        }
    }

    private static Map<String, Object> parseJsonMap(String json) {
        java.lang.reflect.Type t = new TypeToken<Map<String, Object>>() {}.getType();
        Map<String, Object> m = GSON.fromJson(json, t);
        if (m == null) return new HashMap<>();
        return m;
    }

    private static Map<String, Object> asMap(Object o) {
        if (o instanceof Map) {
            Map<?, ?> in = (Map<?, ?>) o;
            Map<String, Object> out = new HashMap<>();
            for (Map.Entry<?, ?> e : in.entrySet()) {
                out.put(String.valueOf(e.getKey()), e.getValue());
            }
            return out;
        }
        return new HashMap<>();
    }

    private static int asInt(Object o) {
        if (o == null) return 0;
        if (o instanceof Number) return ((Number) o).intValue();
        try {
            return Integer.parseInt(String.valueOf(o));
        } catch (Exception ignored) {
            return 0;
        }
    }

    private static String objToString(Object o) {
        if (o == null) return "";
        return String.valueOf(o);
    }

    private static String col(ResultSet rs, String name) throws SQLException {
        try {
            String v = rs.getString(name);
            if (v != null) return v;
        } catch (SQLException ignored) {
        }
        return "";
    }

    private static String aliasRow(ResultSet rs, String preferido, String alternativo) throws SQLException {
        try {
            String v = rs.getString(preferido);
            if (v != null) return v;
        } catch (SQLException ignored) {
        }
        try {
            String v = rs.getString(alternativo);
            if (v != null) return v;
        } catch (SQLException ignored) {
        }
        return "";
    }

    private static PreparedStatement prepararUpdate(Connection conn, String sql, ResultSet rs) throws SQLException {
        java.util.List<String> ordem = new java.util.ArrayList<>();
        StringBuilder sb = new StringBuilder();
        int i = 0;
        while (i < sql.length()) {
            char c = sql.charAt(i);
            if (c == ':' && i + 1 < sql.length()) {
                int j = i + 1;
                while (j < sql.length() && Character.isLetterOrDigit(sql.charAt(j))) j++;
                String name = sql.substring(i + 1, j).toUpperCase();
                ordem.add(name);
                sb.append('?');
                i = j;
            } else {
                sb.append(c);
                i++;
            }
        }
        String sql2 = sb.toString();
        PreparedStatement ps = conn.prepareStatement(sql2);
        int idx = 1;
        for (String name : ordem) {
            if ("CODPROD".equals(name)) {
                ps.setString(idx++, rs.getString("CODPROD"));
            } else if ("CONTROLE".equals(name)) {
                ps.setString(idx++, rs.getString("CONTROLE"));
            } else if ("CODBARRA".equals(name)) {
                ps.setString(idx++, rs.getString("CODBARRA"));
            } else if ("QUANT".equals(name) || "QTDNEG".equals(name)) {
                ps.setString(idx++, rs.getString("QUANT"));
            } else {
                ps.setString(idx++, rs.getString(name));
            }
        }
        return ps;
    }

    private static String lerRecursoOuDisco(String resourceName, Path diskPath) throws IOException {
        if (Files.exists(diskPath)) {
            return new String(Files.readAllBytes(diskPath), StandardCharsets.UTF_8);
        }
        InputStream is = EtiquetaPaleteAuto.class.getClassLoader().getResourceAsStream("EtiquetaPaleteAuto/" + resourceName);
        if (is != null) {
            try (InputStream in = is) {
                return lerStream(in);
            }
        }
        throw new IOException("Arquivo não encontrado: " + diskPath);
    }

    private static String lerStream(InputStream in) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int n;
        while ((n = in.read(buf)) != -1) {
            baos.write(buf, 0, n);
        }
        return new String(baos.toByteArray(), StandardCharsets.UTF_8);
    }

    private static Map<String, String> lerCamposDeConteudo(String conteudo) {
        Map<String, String> m = new HashMap<>();
        String[] linhas = conteudo.split("\\r?\\n");
        for (String l : linhas) {
            String linha = l.trim();
            if (linha.isEmpty()) continue;
            if (linha.startsWith("#") || linha.startsWith(";")) continue;
            int idx = linha.indexOf('=');
            if (idx <= 0) continue;
            String k = linha.substring(0, idx).trim().toUpperCase();
            String v = linha.substring(idx + 1).trim();
            m.put(k, v);
        }
        if (m.containsKey("QUANT") && !m.containsKey("QTDNEG")) {
            m.put("QTDNEG", m.get("QUANT"));
        }
        return m;
    }

    private static String montarJdbcUrl(Map<String, String> m) {
        String host = nv(m.get("HOST"));
        String db = nv(m.get("DATABASE"));
        String user = nv(m.get("USER"));
        String pass = nv(m.get("PASSWORD"));
        String port = nv(m.get("PORT"));
        String instance = nv(m.get("INSTANCE"));
        if (host.isEmpty() || db.isEmpty() || user.isEmpty() || pass.isEmpty()) {
            return null;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("jdbc:sqlserver://").append(host);
        if (!port.isEmpty()) sb.append(":").append(port);
        sb.append(";databaseName=").append(db);
        sb.append(";user=").append(user);
        sb.append(";password=").append(pass);
        sb.append(";encrypt=true;trustServerCertificate=true;");
        if (!instance.isEmpty()) sb.append("instanceName=").append(instance).append(';');
        return sb.toString();
    }

    private static boolean enviarZpl(String zpl, String printerPath, String printerTcp) {
        try {
            if (printerTcp != null && !printerTcp.isEmpty()) {
                String host;
                int port = 9100;
                if (printerTcp.contains(":")) {
                    String[] parts = printerTcp.split(":");
                    host = parts[0];
                    try {
                        port = Integer.parseInt(parts.length > 1 ? parts[1] : "9100");
                    } catch (NumberFormatException ignored) {
                        port = 9100;
                    }
                } else {
                    host = printerTcp;
                }
                try (Socket sock = new Socket(host, port)) {
                    sock.getOutputStream().write(zpl.getBytes(StandardCharsets.UTF_8));
                    sock.getOutputStream().flush();
                }
                return true;
            }
            if (printerPath != null && !printerPath.isEmpty()) {
                Path tmp = Files.createTempFile("zpl_", ".zpl");
                Files.write(tmp, zpl.getBytes(StandardCharsets.UTF_8), StandardOpenOption.TRUNCATE_EXISTING);
                ProcessBuilder pb = new ProcessBuilder("cmd.exe", "/c", "copy", "/b", tmp.toString(), printerPath);
                pb.redirectErrorStream(true);
                Process proc = pb.start();
                int code = proc.waitFor();
                try { Files.deleteIfExists(tmp); } catch (Exception ignored) {}
                return code == 0;
            }
        } catch (Exception ignored) {
        }
        return false;
    }
}
