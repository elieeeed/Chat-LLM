package com.example.rag.controller;

import com.example.rag.dto.AskRequest;
import com.example.rag.dto.IngestRequest;
import com.example.rag.service.FileIngestorService;
import com.example.rag.service.RagService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/rag")
public class RagController {
  private final FileIngestorService ingestor;
  private final RagService rag;

  public RagController(FileIngestorService ingestor, RagService rag) {
    this.ingestor = ingestor;
    this.rag = rag;
  }

  @PostMapping("/ingest-project")
  public ResponseEntity<?> ingestProject(@RequestBody IngestRequest req) throws Exception {
    return ResponseEntity.ok(ingestor.ingestProject(req));
  }

  @PostMapping("/ask")
  public ResponseEntity<?> ask(@RequestBody AskRequest req) {
    return ResponseEntity.ok(rag.ask(req.namespace, req.question));
  }
}
