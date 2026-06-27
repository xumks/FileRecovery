package com.file.app.tools;

import java.io.File;

/***
 * 遍历回调通知
 */
public interface FileScanListener {
    // 通知遍历文件
    void onScanFile(File file,int count);
    //进度
    void onProgress(float progress);
    // 通知遍历成功
    void onSuccess();
    // 通知遍历失败
    void onFailed();

    // 定量暂停
    void onPaid();
    // 通知遍历暂停
    void onPaused();
    //通知遍历取消
    void onCanceled();
    //当前遍历文件
}
