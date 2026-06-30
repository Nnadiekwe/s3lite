package org.example.s3lite;

public class S3Object {

    String bucket, key, contentType;
    long size;

    S3Object(String bucket, String key, String contentType, long size){
        this.bucket = bucket;
        this.key = key ;
        this.contentType = contentType;
        this.size = size;
    }

    public S3Object() {

    }

    public String getBucket() { return bucket; }
    public void setBucket(String bucket) { this.bucket = bucket; }

    public String getKey() { return key; }
    public void setKey(String key) { this.key = key; }

    public String getContentType() { return contentType; }
    public void setContentType(String contentType) { this.contentType = contentType; }

    public long getSize() { return size; }
    public void setSize(long size) { this.size = size; }
}
