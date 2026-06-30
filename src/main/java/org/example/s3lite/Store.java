package org.example.s3lite;

import java.io.*;

public class Store {
private final String root;

Store(String root){
   this.root = root;
}
void createBucket(String bucket) throws IOException{

File dir = new File(root,bucket);
if (!dir.exists() && !dir.mkdir()){
    throw  new IOException("Could not create directory: "+ dir);
}
}
 void deleteBucket(String bucket) throws IOException{
    File dir = new File(root, bucket);
    recursiveDelete(dir);
 }
private void recursiveDelete(File file){
    if (!file.exists()) return;
    File[] children = file.listFiles();
    if (children != null) {
    for (File child : children) recursiveDelete(child);
    }
    file.delete();
}

void putObject(String bucket, String key, InputStream data) throws IOException{
    File dest = new File(new File(root, bucket), key);
    File parent = dest.getParentFile();
    if (!parent.exists() && !parent.mkdirs()){
        throw new IOException("Could not create directory: "+ parent);
    }
    try(OutputStream out = new FileOutputStream(dest)) {
        data.transferTo(out);

    }
}
byte[] getObject(String bucket, String key) throws IOException{
    File file = new File(new File(root,bucket), key);
    try (InputStream in = new FileInputStream(file)){
        return in.readAllBytes();
    }
  }

   void deleteObject(String bucket, String key){
    new File(new File(root,bucket),key).delete();
   }
}

