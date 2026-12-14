package com.ub.sololearn;

import android.content.SharedPreferences;
import android.net.Uri;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.security.MessageDigest;
import java.util.Arrays;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import org.json.JSONObject;

final class GitHub {
    private static final String WEB = "https://github.com";
    private static final String API = "https://api.github.com";
    private static final String MARKER = "UB Sololearn practice solutions.";
    private static final String PROGRESS_MARKER = "UB Sololearn private study progress.";
    static final String PROGRESS_REPO = "ub-sololearn-progress";
    private static final String KEY = "ub-sololearn-github";
    private final SharedPreferences settings;

    GitHub(SharedPreferences settings) {
        this.settings = settings;
    }

    JSONObject start(String clientId) throws Exception {
        return form("/login/device/code", "client_id=" + Uri.encode(clientId) + "&scope=repo");
    }

    JSONObject poll(String clientId, String deviceCode) throws Exception {
        return form("/login/oauth/access_token", "client_id=" + Uri.encode(clientId)
            + "&device_code=" + Uri.encode(deviceCode)
            + "&grant_type=urn%3Aietf%3Aparams%3Aoauth%3Agrant-type%3Adevice_code");
    }

    String login(String token) throws Exception {
        return api("GET", "/user", token, null).getString("login");
    }

    void savePending(JSONObject grant) throws Exception {
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, secretKey());
        String secret = encode(cipher.doFinal(grant.toString().getBytes(StandardCharsets.UTF_8)));
        if (!settings.edit().putString("pendingAuth", secret)
                .putString("pendingAuthIv", encode(cipher.getIV())).commit()) {
            throw new IOException("Could not save your pending GitHub authorization.");
        }
    }

    JSONObject pending() throws Exception {
        String secret = settings.getString("pendingAuth", "");
        if (secret.isEmpty()) return null;
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.DECRYPT_MODE, secretKey(),
            new GCMParameterSpec(128, decode(settings.getString("pendingAuthIv", ""))));
        return new JSONObject(new String(cipher.doFinal(decode(secret)), StandardCharsets.UTF_8));
    }

    void saveConnection(JSONObject response, String login, String clientId) throws Exception {
        long lifetime = response.optLong("expires_in", 0);
        JSONObject credentials = new JSONObject()
            .put("access_token", response.getString("access_token"))
            .put("refresh_token", response.optString("refresh_token"))
            .put("expires_at", lifetime > 0 ? System.currentTimeMillis() + lifetime * 1000 : 0);
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, secretKey());
        String secret = encode(cipher.doFinal(credentials.toString().getBytes(StandardCharsets.UTF_8)));
        if (!settings.edit().putString("token", secret).putString("iv", encode(cipher.getIV()))
                .putString("login", login).putString("client", clientId)
                .remove("pendingAuth").remove("pendingAuthIv").commit()) {
            throw new IOException("Could not save your GitHub connection.");
        }
    }

    String token() throws Exception {
        String secret = settings.getString("token", "");
        if (secret.isEmpty()) return "";
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.DECRYPT_MODE, secretKey(),
            new GCMParameterSpec(128, decode(settings.getString("iv", ""))));
        JSONObject credentials = new JSONObject(new String(cipher.doFinal(decode(secret)), StandardCharsets.UTF_8));
        long expiresAt = credentials.getLong("expires_at");
        if (expiresAt == 0 || System.currentTimeMillis() + 60000 < expiresAt) {
            return credentials.getString("access_token");
        }
        String refreshToken = credentials.getString("refresh_token");
        if (refreshToken.isEmpty()) throw new HttpError(401);
        String clientId = settings.getString("client", "");
        JSONObject response = form("/login/oauth/access_token", "client_id=" + Uri.encode(clientId)
            + "&grant_type=refresh_token&refresh_token=" + Uri.encode(refreshToken));
        if (!response.has("access_token")) {
            if (response.optString("error").equals("bad_refresh_token")) throw new HttpError(401);
            throw new IOException("GitHub could not refresh the session.");
        }
        // A refresh rotates both credentials for the same authorization.
        saveConnection(response, settings.getString("login", ""), clientId);
        return response.getString("access_token");
    }

    private SecretKey secretKey() throws Exception {
        KeyStore store = KeyStore.getInstance("AndroidKeyStore");
        store.load(null);
        SecretKey existing = (SecretKey) store.getKey(KEY, null);
        if (existing != null) return existing;
        KeyGenerator generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore");
        generator.init(new KeyGenParameterSpec.Builder(KEY,
            KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build());
        return generator.generateKey();
    }

    String ensureRepo(String login, String name, String token, int project) throws Exception {
        String marker = project == 0 ? MARKER
            : "UB Sololearn practice solutions: " + Exercises.PROJECTS[project].id + ".";
        return ensurePrivateRepo(login, name, token, marker);
    }

    private String ensurePrivateRepo(String login, String name, String token, String marker) throws Exception {
        String path = "/repos/" + Uri.encode(login) + "/" + Uri.encode(name);
        JSONObject repo;
        try {
            repo = api("GET", path, token, null);
        } catch (HttpError error) {
            if (error.status != 404) throw error;
            repo = api("POST", "/user/repos", token, new JSONObject()
                .put("name", name).put("description", marker).put("private", true)
                .put("auto_init", true));
        }
        if (!repo.optBoolean("private") || !marker.equals(repo.optString("description"))
                || !login.equalsIgnoreCase(repo.getJSONObject("owner").getString("login"))) {
            throw new IOException("The " + (marker.equals(PROGRESS_MARKER) ? "progress" : "practice")
                + " repository is unavailable or has changed.");
        }
        return path;
    }

    // A private repository holds only an allowlisted snapshot, never credentials.
    // Re-read and merge on each sync; the contents SHA prevents lost concurrent writes.
    boolean syncProgress(String login, String token) throws Exception {
        String repo = ensurePrivateRepo(login, PROGRESS_REPO, token, PROGRESS_MARKER);
        String path = repo + "/contents/progress.json";
        JSONObject remote = new JSONObject().put("schema", 1)
            .put("libraryStarted", false).put("completedSteps", new JSONObject());
        String sha = null;
        try {
            JSONObject existing = api("GET", path, token, null);
            remote = new JSONObject(new String(decode(existing.getString("content")), StandardCharsets.UTF_8));
            sha = existing.getString("sha");
        } catch (HttpError error) {
            if (error.status != 404) throw error;
        }
        if (remote.optInt("schema", -1) != 1 || remote.optJSONObject("completedSteps") == null)
            throw new IOException("The progress repository has an unsupported data format.");
        String before = remote.toString();
        JSONObject steps = remote.getJSONObject("completedSteps");
        boolean started = remote.optBoolean("libraryStarted") || settings.getBoolean("library_started", false);
        JSONObject projects = remote.optJSONObject("startedProjects");
        if (projects == null) projects = new JSONObject();
        boolean restored = false;
        SharedPreferences.Editor editor = settings.edit();
        for (int i = 0; i < Exercises.FILES.length; i++) {
            int length = Exercises.STEPS[i].length;
            int local = settings.contains("pdp_solution" + i) ? length : 0;
            for (int j = local; j < length; j++) {
                if (!settings.getBoolean("pdp_step:" + i + ":" + j, false)) break;
                local = j + 1;
            }
            int cloud = Math.max(0, steps.optInt(Exercises.FILES[i], 0));
            int merged = Math.max(local, cloud);
            steps.put(Exercises.FILES[i], merged);
            if (merged > 0) {
                int p = Exercises.projectOf(i);
                projects.put(Exercises.PROJECTS[p].id, true);
                if (p == 0) started = true;
            }
            if (cloud > local) {
                restored = true;
                for (int j = 0; j < Math.min(cloud, length); j++)
                    editor.putBoolean("pdp_step:" + i + ":" + j, true);
                if (cloud >= length && !settings.contains("pdp_solution" + i))
                    editor.putString("pdp_solution" + i, Exercises.source(i));
            }
        }
        if (started && !settings.getBoolean("library_started", false)) {
            editor.putBoolean("library_started", true);
            restored = true;
        }
        for (int p=0; p<Exercises.PROJECTS.length; p++) {
            String id=Exercises.PROJECTS[p].id, key="pdp_project_started:" + id;
            boolean local=settings.getBoolean(key,false);
            boolean merged=local || projects.optBoolean(id) || (p==0 && started);
            if (merged) projects.put(id,true);
            if (merged && !local) { editor.putBoolean(key,true); restored=true; }
        }
        remote.put("startedProjects", projects);
        JSONObject big=remote.optJSONObject("bigProjects");
        if (big==null) big=new JSONObject();
        for (BigProjects.Project data:BigProjects.PROJECTS) {
            JSONObject record=big.optJSONObject(data.id);
            if (record==null) record=new JSONObject();
            int local=Math.max(0,Math.min(data.blocks.length,settings.getInt(data.countKey(),0)));
            int cloud=Math.max(0,Math.min(data.blocks.length,record.optInt("completed",0)));
            boolean localStarted=settings.getBoolean(data.startKey(),false);
            boolean mergedStarted=localStarted||record.optBoolean("started")||local>0||cloud>0;
            if (data.skippable()) {
                boolean localSkipped=settings.getBoolean(data.skipKey(),false);
                boolean mergedSkipped=localSkipped||record.optBoolean("skipped",false);
                if (mergedSkipped) {
                    record.put("skipped",true);
                    big.put(data.id,record);
                    if (!localSkipped) { editor.putBoolean(data.skipKey(),true); restored=true; }
                }
            }
            if (mergedStarted) {
                record.put("started",true).put("completed",Math.max(local,cloud));
                big.put(data.id,record);
                if (!localStarted) { editor.putBoolean(data.startKey(),true); restored=true; }
                if (cloud>local) { editor.putInt(data.countKey(),cloud); restored=true; }
            }
        }
        remote.put("bigProjects",big);
        // Keep the original Library Management repository, and restore its name on other devices.
        if (started || projects.optBoolean(Exercises.PROJECTS[0].id)) {
            String localRepo = settings.getString("repo", "");
            String cloudRepo = remote.optString("libraryRepo", "");
            if (cloudRepo.matches("[A-Za-z0-9._-]{1,100}") && !cloudRepo.equals(PROGRESS_REPO)) {
                if (!cloudRepo.equals(localRepo)) { editor.putString("repo", cloudRepo); restored=true; }
            } else if (localRepo.matches("[A-Za-z0-9._-]{1,100}") && !localRepo.equals(PROGRESS_REPO)) {
                remote.put("libraryRepo", localRepo);
            }
        }
        if (restored && !editor.commit()) throw new IOException("Could not save restored study progress.");
        remote.put("libraryStarted", started);
        if (sha == null || !before.equals(remote.toString())) {
            JSONObject body = new JSONObject().put("message", "Sync study progress")
                .put("content", encode((remote.toString(2) + "\n").getBytes(StandardCharsets.UTF_8)));
            if (sha != null) body.put("sha", sha);
            api("PUT", path, token, body);
        }
        return restored;
    }

    // Only upload the selected, resized JPEG; never upload credentials.
    // The fingerprint distinguishes a local edit from a previously restored image.
    boolean syncPhoto(String login, String token, ProfilePhoto photo) throws Exception {
        String repo = ensurePrivateRepo(login, PROGRESS_REPO, token, PROGRESS_MARKER);
        String path = repo + "/contents/profile-photo.jpg";
        byte[] local = photo.readBytes();
        byte[] cloud = null;
        String sha = null;
        try {
            JSONObject existing = api("GET", path, token, null);
            if (existing.optLong("size", 0) > 1024 * 1024)
                throw new IOException("Cloud profile picture is too large.");
            cloud = decode(existing.getString("content"));
            sha = existing.getString("sha");
        } catch (HttpError error) {
            if (error.status != 404) throw error;
        }
        String fingerprint = settings.getString("profilePhotoSyncedHash", "");
        String localHash = photoHash(local);
        boolean localEdit = local != null && (settings.getBoolean("profilePhotoDirty", false)
            || (!fingerprint.isEmpty() && !fingerprint.equals(localHash)));
        boolean restored = false;
        if (local != null && (cloud == null || localEdit)) {
            if (!Arrays.equals(local, cloud)) {
                JSONObject body = new JSONObject().put("message", "Back up profile picture")
                    .put("content", encode(local));
                if (sha != null) body.put("sha", sha);
                api("PUT", path, token, body);
            }
        } else if (cloud != null && !Arrays.equals(local, cloud)) {
            photo.restore(cloud);
            localHash = photoHash(cloud);
            restored = true;
        }
        if (!settings.edit().putString("profilePhotoSyncedHash", localHash)
                .remove("profilePhotoDirty").commit())
            throw new IOException("Could not save profile picture sync state.");
        return restored;
    }

    private static String photoHash(byte[] bytes) throws Exception {
        return bytes == null ? "" : encode(MessageDigest.getInstance("SHA-256").digest(bytes));
    }

    String ensureBigRepo(String login,String token,BigProjects.Project data) throws Exception {
        return ensurePrivateRepo(login,data.repoName(),token,"UB Sololearn capstone: "+data.id+".");
    }

    int bigRemoteCount(String repo,String token,BigProjects.Project data) throws Exception {
        try {
            JSONObject file=api("GET",repo+"/contents/"+data.filename,token,null);
            String current=new String(decode(file.getString("content")),StandardCharsets.UTF_8);
            for (int i=data.blocks.length;i>=0;i--)
                if (data.source(i).equals(current)) return i;
            throw new IOException("The practice repository contains manually edited project code. It was not overwritten.");
        } catch (HttpError error) {
            if (error.status==404) return 0;
            throw error;
        }
    }

    void uploadBigStep(String repo,String token,BigProjects.Project data,int count) throws Exception {
        String path=repo+"/contents/"+data.filename;
        String next=data.source(count);
        JSONObject body=new JSONObject().put("message","Build "+data.title+" — step "+count+": "+data.blocks[count-1].prompt)
            .put("content",encode(next.getBytes(StandardCharsets.UTF_8)));
        try {
            JSONObject file=api("GET",path,token,null);
            String current=new String(decode(file.getString("content")),StandardCharsets.UTF_8);
            for (int i=count;i<=data.blocks.length;i++) if (data.source(i).equals(current)) return;
            if (!data.source(count-1).equals(current)) throw new IOException("The practice repository code changed; no overwrite was made.");
            body.put("sha",file.getString("sha"));
        } catch (HttpError error) {
            if (error.status!=404||count!=1) throw error;
        }
        api("PUT",path,token,body);
    }

    void uploadPractice(String repo, String token, int exercise, int stepIndex) throws Exception {
        Exercises.Step step=Exercises.STEPS[exercise][stepIndex];
        String file=Exercises.FILES[exercise];
        String path="practice/" + file + "/step-" + (stepIndex+1) + ".txt";
        String answer=step.starter.replace("___",step.answer);
        String content="Feature: " + Exercises.TITLES[exercise] + "\nPractice: " + step.title
            + "\n\n" + step.prompt + "\n\n" + answer + "\n";
        // Never overwrite an existing practice record: it documents a completed activity.
        putSolution(repo, token, path, content, "Complete practice: " + Exercises.TITLES[exercise]
            + " / " + step.title, true);
    }

    void upload(String repo, String token, int exercise, String source) throws Exception {
        putSolution(repo, token, Exercises.FILES[exercise], source,
            "Complete " + Exercises.TITLES[exercise], false);
    }

    private void putSolution(String repo, String token, String file, String source, String message,
            boolean preserveExisting) throws Exception {
        String path = repo + "/contents/" + file;
        String encoded = encode(source.getBytes(StandardCharsets.UTF_8));
        JSONObject body = new JSONObject().put("message", message).put("content", encoded);
        try {
            JSONObject existing = api("GET", path, token, null);
            if (preserveExisting || encoded.equals(existing.optString("content").replaceAll("\\s", ""))) return;
            body.put("sha", existing.getString("sha"));
        } catch (HttpError error) {
            if (error.status != 404) throw error;
        }
        api("PUT", path, token, body);
    }

    private JSONObject form(String path, String data) throws Exception {
        return request("POST", WEB + path, null, "application/x-www-form-urlencoded", data);
    }

    String latestApkBuild() throws Exception {
        String repo = "/repos/atchoglogilbert5/ub-sololearn-android";
        String browser = WEB + "/atchoglogilbert5/ub-sololearn-android/actions/runs/";
        org.json.JSONArray runs = api("GET", repo
            + "/actions/workflows/452991506/runs?status=success&branch=main&per_page=10",
            null, null).getJSONArray("workflow_runs");
        for (int i = 0; i < runs.length(); i++) {
            long id = runs.getJSONObject(i).getLong("id");
            org.json.JSONArray artifacts = api("GET", repo + "/actions/runs/" + id
                + "/artifacts?name=UB-Sololearn-APK&per_page=10", null, null)
                .getJSONArray("artifacts");
            for (int j = 0; j < artifacts.length(); j++) {
                JSONObject artifact = artifacts.getJSONObject(j);
                if ("UB-Sololearn-APK".equals(artifact.optString("name"))
                        && !artifact.optBoolean("expired", true))
                    return browser + id;
            }
        }
        throw new IOException("No downloadable APK build is currently available.");
    }

    private JSONObject api(String method, String path, String token, JSONObject body) throws Exception {
        return request(method, API + path, token, "application/json",
            body == null ? null : body.toString());
    }

    private JSONObject request(String method, String url, String token, String contentType, String data)
            throws Exception {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        try {
            connection.setInstanceFollowRedirects(false);
            connection.setConnectTimeout(12000);
            connection.setReadTimeout(12000);
            connection.setRequestMethod(method);
            connection.setRequestProperty("Accept", token == null ? "application/json" : "application/vnd.github+json");
            connection.setRequestProperty("User-Agent", "UB-Sololearn-Android");
            if (token != null) {
                connection.setRequestProperty("Authorization", "Bearer " + token);
                connection.setRequestProperty("X-GitHub-Api-Version", "2022-11-28");
            }
            if (data != null) {
                connection.setDoOutput(true);
                connection.setRequestProperty("Content-Type", contentType);
                try (OutputStream output = connection.getOutputStream()) {
                    output.write(data.getBytes(StandardCharsets.UTF_8));
                }
            }
            int status = connection.getResponseCode();
            if (status < 200 || status >= 300) throw new HttpError(status);
            try (InputStream input = connection.getInputStream();
                    ByteArrayOutputStream response = new ByteArrayOutputStream()) {
                byte[] buffer = new byte[4096];
                int count;
                while ((count = input.read(buffer)) != -1) response.write(buffer, 0, count);
                return new JSONObject(new String(response.toByteArray(), StandardCharsets.UTF_8));
            }
        } finally {
            connection.disconnect();
        }
    }

    private static String encode(byte[] bytes) {
        return Base64.encodeToString(bytes, Base64.NO_WRAP);
    }

    private static byte[] decode(String value) {
        return Base64.decode(value, Base64.DEFAULT);
    }

    static final class HttpError extends IOException {
        final int status;
        HttpError(int status) {
            super("GitHub returned HTTP " + status + ".");
            this.status = status;
        }
    }
}
