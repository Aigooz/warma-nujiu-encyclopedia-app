package com.aigooz.encyclopediaapp;

import com.google.gson.Gson;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppReleaseTest {
    private String json(String url, String digest) {
        return "{\"tag_name\":\"v1.3.1\",\"assets\":[{\"name\":\"app-release.apk\",\"size\":6000000,"
                + "\"browser_download_url\":\"" + url + "\",\"digest\":" + digest + "}]}";
    }

    private String hash() {
        return new String(new char[64]).replace('\0', 'a');
    }

    private String official() {
        return "https://github.com/" + AppRelease.REPOSITORY + "/releases/download/v1.3.1/app-release.apk";
    }

    @Test public void parsesExactApkFromGithubRelease() {
        AppRelease release = AppRelease.parse(json(official(), "\"sha256:" + hash() + "\""));
        assertEquals(hash(), release.sha256);
        assertEquals(6000000, release.size);
        assertEquals(official(), release.url);
        assertEquals("encyclopedia-1.3.1.apk", release.fileName());
    }

    /**
     * SHA-256 现在是必需项：缺少 digest 的发布会被拒绝，避免校验退化为「大小 + 签名」。
     * 用户在应用内仍可走「在浏览器下载安装包」的发布页入口手动更新。
     */
    @Test public void rejectsReleasesWithoutDigest() {
        assertInvalid(json(official(), "null"));
        assertInvalid(json(official(), "null").replace("\"digest\":null,", ""));
    }

    @Test public void rejectsUnexpectedSourcesAndMalformedMetadata() {
        String valid = "\"sha256:" + hash() + "\"";
        String[] invalid = {official().replace("https:", "http:"), official().replace("github.com", "evil.example"),
                official().replace("/Aigooz/", "/other/"), official() + "?file=other", official().replace("v1.3.1", "v1.3.0"),
                official().replace("github.com/", "github.com:443/"), official().replace("github.com", "user@github.com")};
        for (String url : invalid) assertInvalid(json(url, valid));
        assertInvalid(json(official(), "\"sha256:abc\""));
        assertInvalid(json(official(), valid).replace("6000000", "0"));
        assertInvalid(json(official(), valid).replace("app-release.apk\",\"size", "other.apk\",\"size"));
        assertInvalid(json(official(), valid).replace("{\"tag_name", "{\"draft\":true,\"tag_name"));
        assertInvalid(json(official(), valid).replace("{\"tag_name", "{\"prerelease\":true,\"tag_name"));
    }

    private void assertInvalid(String json) {
        try { AppRelease.parse(json); fail("Expected invalid release"); }
        catch (RuntimeException expected) { /* Invalid input must never produce a download URL. */ }
    }

    @Test public void versionComparisonHandlesPrefixesAndNumericSegments() {
        assertTrue(AppRelease.compareVersion("v1.3.1", "1.3.0") > 0);
        assertTrue(AppRelease.compareVersion("v1.10.0", "1.9.9") > 0);
        assertEquals(0, AppRelease.compareVersion("v1.3.1", "1.3.1"));
        assertTrue(AppRelease.compareVersion("1.2.9", "1.3.0") < 0);
    }

    @Test public void slowTransfersAreNotTreatedAsStalled() {
        UpdateDownload task = new UpdateDownload();
        task.track(0, 1000);
        assertFalse(task.stalled(60_000));
        assertFalse(task.stalled(299_999));
        assertTrue(task.stalled(301_000));
        task.track(100, 301_000);
        assertFalse(task.stalled(301_000));
        task.track(100, 302_000);
        assertEquals(301_000, task.lastProgressAt);
    }

    @Test public void taskRoundTripRetainsExactReleaseAndDownloadIdentity() {
        UpdateDownload task = new UpdateDownload();
        task.release = AppRelease.parse(json(official(), "\"sha256:" + hash() + "\""));
        task.id = 123;
        task.source = 1;
        task.ready = true;
        task.waitingForPermission = true;
        Gson gson = new Gson();
        UpdateDownload restored = gson.fromJson(gson.toJson(task), UpdateDownload.class);
        assertEquals(123, restored.id);
        assertEquals(1, restored.source);
        assertTrue(restored.ready);
        assertTrue(restored.waitingForPermission);
        assertEquals(official(), restored.release.url);
        assertTrue(restored.release.validUrl());
    }
}
