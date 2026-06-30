package org.example.s3lite;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

import java.io.File;
import java.io.IOException;

@Configuration
@ComponentScan
class ProjectConfig {

    @Bean
    Store store(@Value("${storage.path}") String path) throws IOException {
        File dir = new File(path);
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IOException("Could not create root: " + dir);
        }
        return new Store(path);
    }


}