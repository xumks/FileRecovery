package com.file.app.event;

import java.io.File;
import java.util.ArrayList;
import java.util.LinkedList;

public class FileEvent {
    public File file;
    public float progress;
    public int count;

    public FileEvent(File file,float progress,int count){
        this.progress = progress;
        this.count = count;
        this.file = file;
    }


}
