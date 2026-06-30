package org.example.s3lite;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/buckets/{bucket}/objects")
public class ObjectController {

    @Autowired
    private ObjectRepo objectRepo;

    @Autowired
    private BucketRepo bucketRepo;

    @Autowired
    private Store store;

    @GetMapping
    public ResponseEntity listObjects(@PathVariable String bucket) {
        if (!bucketRepo.exists(bucket)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("bucket not found");
        }

        return ResponseEntity.status(HttpStatus.OK).body(objectRepo.list(bucket));
    }
//https://stackoverflow.com/a/28411901/26745999 for MultipartFile Issue.
    @PostMapping
    public ResponseEntity putObject(@PathVariable String bucket,
                                    @RequestParam MultipartFile file,
                                    @RequestParam String key) {
        if (!bucketRepo.exists(bucket)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("bucket not found");
        }

        try {
            store.putObject(bucket, key, file.getInputStream());

            String contentType = file.getContentType();

            S3Object obj = new S3Object();
            obj.setBucket(bucket);
            obj.setKey(key);
            obj.setContentType(contentType);
            obj.setSize(file.getSize());
            objectRepo.save(obj);

            return ResponseEntity.status(HttpStatus.CREATED).body(obj);
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }
// TODO : Build key automatically from path

    @GetMapping("/{key:.+}")
    public ResponseEntity getObject(@PathVariable String bucket, @PathVariable String key) {
        S3Object meta = objectRepo.find(bucket, key);
        if (meta == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("object not found");
        }
        try {
            byte[] data = store.getObject(bucket, key);
            return ResponseEntity.status(HttpStatus.OK).body(data);
        }  catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    @DeleteMapping("/{key:.+}")
    public ResponseEntity deleteObject(@PathVariable String bucket, @PathVariable String key) {
        S3Object meta = objectRepo.find(bucket, key);
        if (meta == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("object not found");
        }

        objectRepo.delete(bucket, key);
        store.deleteObject(bucket, key);

        return ResponseEntity.status(HttpStatus.NO_CONTENT).body(null);
    }
}