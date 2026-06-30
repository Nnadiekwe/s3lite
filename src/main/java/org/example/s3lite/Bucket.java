package org.example.s3lite;

public class Bucket {
    String name, createdAt;

    Bucket(String name, String createdAt){
        this.name = name;
        this.createdAt = createdAt;
    }

    public Bucket() {

    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

}
