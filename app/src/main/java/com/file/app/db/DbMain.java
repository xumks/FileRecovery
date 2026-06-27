package com.file.app.db;

import android.os.Environment;

import org.xutils.DbManager;
import org.xutils.ex.DbException;
import org.xutils.x;

import java.io.File;

public class DbMain {
   static DbManager dbManager =null;

   public static DbManager db(){
        if(dbManager==null){
            try {
                dbManager = x.getDb(daoConfig);
            } catch (DbException e) {
                e.printStackTrace();
            }
        }
        return dbManager;
    }

   static DbManager.DaoConfig daoConfig = new DbManager.DaoConfig()
            .setDbName("user.db")
           .setAllowTransaction(true)
            // 不设置dbDir时, 默认存储在app的私有目录.
//            .setDbDir(new File(Environment.getExternalStorageDirectory().getAbsolutePath()+File.separator+"/Android/UserDB")) // "sdcard"的写法并非最佳实践, 这里为了简单, 先这样写了.
            .setDbVersion(2)
            .setDbOpenListener(new DbManager.DbOpenListener() {
                @Override
                public void onDbOpened(DbManager db) {
                    // 开启WAL, 对写入加速提升巨大
                    db.getDatabase().enableWriteAheadLogging();
                }
            });

}
