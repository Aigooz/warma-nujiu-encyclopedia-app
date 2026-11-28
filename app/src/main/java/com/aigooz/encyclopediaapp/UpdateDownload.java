package com.aigooz.encyclopediaapp;

final class UpdateDownload {
    /**
     * 系统下载器会在连接真正断开时直接报错；这里只防“任务还在但永远不动”的死连接。
     * 慢速网络可能几十秒才写入一小段，阈值必须远大于 30 秒，不能把正常下载误杀。
     */
    static final long STALL_TIMEOUT_MS = 5 * 60_000L;
    AppRelease release;
    long id = -1;
    /** 旧版本的任务可能保存过 1/2；仅用于兼容续传，新任务固定为 GitHub 官方。 */
    int source;
    String sourceUrl;
    String sourceName;
    boolean ready;
    boolean waitingForPermission;
    long lastBytes;
    long lastProgressAt;

    void track(long bytes, long now) {
        if (bytes > lastBytes || lastProgressAt == 0 || now < lastProgressAt) {
            lastBytes = bytes;
            lastProgressAt = now;
        }
    }

    boolean stalled(long now) { return lastProgressAt > 0 && now - lastProgressAt >= STALL_TIMEOUT_MS; }
}
