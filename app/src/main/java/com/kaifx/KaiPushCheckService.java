package com.kaifx;

import android.app.job.JobInfo;
import android.app.job.JobParameters;
import android.app.job.JobScheduler;
import android.app.job.JobService;
import android.content.ComponentName;
import android.content.Context;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class KaiPushCheckService extends JobService {
    private static final int JOB_ID = 4402;

    public static void schedule(Context c) {
        try {
            JobScheduler js = (JobScheduler) c.getSystemService(Context.JOB_SCHEDULER_SERVICE);
            if (js == null) return;
            JobInfo job = new JobInfo.Builder(JOB_ID, new ComponentName(c, KaiPushCheckService.class))
                    .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                    .setPeriodic(6L * 3600_000L)
                    .setPersisted(true)
                    .build();
            js.schedule(job);
        } catch (Exception ignored) {}
    }

    @Override public boolean onStartJob(JobParameters params) {
        new Thread(() -> {
            try {
                DataRepository repo = DataRepository.get(this);
                HttpURLConnection conn = (HttpURLConnection) new URL(repo.otaUrl).openConnection();
                conn.setConnectTimeout(8000);
                conn.setReadTimeout(8000);
                if (conn.getResponseCode() == 200) {
                    StringBuilder sb = new StringBuilder();
                    try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                        String l;
                        while ((l = br.readLine()) != null) sb.append(l);
                    }
                    JSONObject root = new JSONObject(sb.toString());
                    String version = root.optString("version", root.optString("patch", ""));
                    String message = root.optString("message", "Cloud Vault has new patch data.");
                    VaultStore store = VaultStore.get(this);
                    if (!version.isEmpty() && !version.equals(store.lastPatch())) {
                        store.setLastPatch(version);
                        NotificationHelper.notifyPatchAlert(this, version, message);
                    }
                }
                conn.disconnect();
            } catch (Exception ignored) {}
            jobFinished(params, false);
        }).start();
        return true;
    }

    @Override public boolean onStopJob(JobParameters params) { return false; }
}
