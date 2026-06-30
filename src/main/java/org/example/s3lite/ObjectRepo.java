package org.example.s3lite;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ObjectRepo {
    @Autowired
    private JdbcTemplate jdbc;

    private RowMapper<S3Object> objectRowMapper = (r, i) -> {
            S3Object rowObject = new S3Object();
            rowObject.setBucket(r.getString("bucket"));
            rowObject.setKey(r.getString("key"));
            rowObject.setContentType(r.getString("content_type"));
            rowObject.setSize(r.getLong("size"));
            return rowObject;
        };
    public List<S3Object> list(String bucket) {
        String sql = "SELECT * FROM objects WHERE bucket = ? ORDER BY key";
        return jdbc.query(sql, objectRowMapper, bucket);
    }


    public S3Object find(String bucket, String key) {
        String sql = "SELECT * FROM objects WHERE bucket = ? AND key = ?";
        List<S3Object> results = jdbc.query(sql, objectRowMapper, bucket, key);
        if (results.isEmpty()) {
            return null;
        }
        return results.get(0);
    }
    public long count(String bucket) {
        String sql = "SELECT COUNT(*) FROM objects WHERE bucket = ?";
        return jdbc.queryForObject(sql, Long.class, bucket);

    }
    public void deleteAll(String bucket) {
        jdbc.update("DELETE FROM objects WHERE bucket = ?", bucket);
    }

    public void delete(String bucket, String key) {
        jdbc.update("DELETE FROM objects WHERE bucket = ? AND key = ?", bucket, key);
    }

    public void save(S3Object obj) {
        jdbc.update("DELETE FROM objects WHERE bucket = ? AND key = ?", obj.getBucket(), obj.getKey());
        String sql = "INSERT INTO objects (bucket, key, content_type, size) VALUES (?, ?, ?, ?)";
        jdbc.update(sql, obj.getBucket(), obj.getKey(), obj.getContentType(), obj.getSize());
    }
}
