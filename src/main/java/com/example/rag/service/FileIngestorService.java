package com.example.rag.service;

import com.example.rag.dto.IngestRequest;
import com.example.rag.util.ChunkingUtil;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
public class FileIngestorService {
  private final EmbeddingService embed;
  private final VectorService vectors;

  public FileIngestorService(EmbeddingService embed, VectorService vectors) {
    this.embed = embed;
    this.vectors = vectors;
  }

  public Mono<Map<String, Object>> ingestProject(IngestRequest req) {
    String root = Objects.requireNonNullElse(req.rootPath, "").trim();
    boolean dry = Boolean.TRUE.equals(req.dryRun);

    Collection<File> files = FileUtils.listFiles(new File(root), null, true);

    List<File> candidates = files.stream()
            .filter(f -> {
              String ext = FilenameUtils.getExtension(f.getName()).toLowerCase();
              if (ext.matches("exe|bin|png|jpg|jpeg|gif|ico|zip|rar|tar|gz|jar|class")) return false;
              if (req.maxFileSizeKB != null && f.length() > req.maxFileSizeKB * 1024L) return false;
              return !f.getAbsolutePath().contains("node_modules");
            })
            .toList();

    if (dry) {
      return Mono.just(Map.of("ok", true, "filesMatched", candidates.size()));
    }

    List<String> allText = new ArrayList<>();
    List<Map<String, Object>> meta = new ArrayList<>();

    for (File f : candidates) {
      try {
        String content = FileUtils.readFileToString(f, StandardCharsets.UTF_8);
        List<String> chunks = ChunkingUtil.paragraphChunks(content);
        for (int i = 0; i < chunks.size(); i++) {
          if (!chunks.get(i).isBlank()) {
            allText.add(chunks.get(i));
            meta.add(Map.of("path", f.getAbsolutePath(), "chunk_index", i));
          }
        }
      } catch (Exception e) {
        return Mono.error(e);
      }
    }

    if (allText.isEmpty()) {
      return Mono.just(Map.of("ok", false, "reason", "No chunks to index"));
    }

    return embed.embedMany(allText)
            .flatMap(vecs -> {
              int dim = vecs.get(0).size();
              vectors.ensureCollection(dim);

              final int BATCH = 128;

              for (int i = 0; i < allText.size(); i += BATCH) {
                int to = Math.min(i + BATCH, allText.size());
                List<VectorService.Point> pts = new ArrayList<>();

                for (int j = i; j < to; j++) {
                  VectorService.Point p = new VectorService.Point();
                  String key = meta.get(j).get("path") + "#" + meta.get(j).get("chunk_index");
                  p.id = UUID.nameUUIDFromBytes((key + ":" + allText.get(j)).getBytes(StandardCharsets.UTF_8)).toString();
                  p.vector = vecs.get(j);

                  Map<String, Object> payload = new HashMap<>(meta.get(j));
                  payload.put("text", allText.get(j));
                  p.payload = payload;

                  pts.add(p);
                }
                vectors.upsertPoints(pts);
              }

              return Mono.just(Map.of("ok", true, "indexed", allText.size()));
            });
  }
}
