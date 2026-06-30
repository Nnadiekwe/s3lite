package org.example.s3lite;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/buckets")
public class BucketController {

    @Autowired
    private BucketRepo bucketRepo;

    @Autowired
    private ObjectRepo objectRepo;

    @Autowired
    private Store store;

    @GetMapping
    public List<Bucket> listBuckets() {
        return bucketRepo.findAll();
    }

    @PostMapping
    public ResponseEntity createBucket(@RequestBody Map<String, String> body) {
        String name = body.get("name");

        if (name == null ) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("name required");
        }
        if (bucketRepo.exists(name)) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("it already exists");
        }

        try {
            store.createBucket(name);
            Bucket bucket = new Bucket();
            bucket.setName(name);
            bucket.setCreatedAt(Instant.now().toString());
            bucketRepo.save(bucket);
            return ResponseEntity.status(HttpStatus.CREATED).body(bucket);
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    @DeleteMapping("/{name}")
    public ResponseEntity deleteBucket(@PathVariable String name,
                                       @RequestParam(defaultValue = "false" ) boolean force) {
        if (!bucketRepo.exists(name)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("bucket not found");
        }
        if (objectRepo.count(name) > 0 && !force) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("bucket not empty, use force");
        }

        objectRepo.deleteAll(name);
        try {
            store.deleteBucket(name);
        } catch (IOException e) {
        }
        bucketRepo.deleteByName(name);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).body(null);
    }
}