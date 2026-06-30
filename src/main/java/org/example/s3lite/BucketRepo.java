package org.example.s3lite;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class BucketRepo {
    @Autowired
    private JdbcTemplate jdbc;

    public List<Bucket> findAll() {
        String sql = "SELECT * FROM buckets";
        RowMapper<Bucket> bucketRowMapper = (r, i) -> {
            Bucket rowObject = new Bucket();
            rowObject.setName(r.getString("name"));
            rowObject.setCreatedAt(r.getString("created_at"));
            return rowObject;
        };
        return jdbc.query(sql, bucketRowMapper);
    }

    public boolean exists(String name) {
        String sql = "SELECT COUNT(*) FROM buckets WHERE name = ?";
        int count = jdbc.queryForObject(sql, Integer.class, name);
        return count > 0;
    }

    public void save(Bucket bucket) {
        String sql = "INSERT INTO buckets (name, created_at) VALUES (?, ?)";
        jdbc.update(sql, bucket.getName(), bucket.getCreatedAt());
    }

    public void deleteByName(String name) {
        String sql = "DELETE FROM buckets WHERE name = ?";
        jdbc.update(sql, name);
    }
}