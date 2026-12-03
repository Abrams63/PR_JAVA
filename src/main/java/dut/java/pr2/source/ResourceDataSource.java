package dut.java.pr2.source;

import lombok.RequiredArgsConstructor;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public class ResourceDataSource implements DataSource {
    private final String resourceName;

    @Override
    public List<String> readLines() throws IOException {
        InputStream in = ResourceDataSource.class.getClassLoader().getResourceAsStream(resourceName);
        if (in == null) {
            throw new FileNotFoundException("Ресурс не знайдено: " + resourceName);
        }
        try (BufferedReader br = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            return br.lines().collect(Collectors.toList());
        }
    }
}
