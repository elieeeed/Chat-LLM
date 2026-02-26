package com.example.rag.util;

import java.util.ArrayList;
import java.util.List;

public class ChunkingUtil {
  // simple paragraph-based chunker. replace with your token-aware chunker if needed.
  public static List<String> paragraphChunks(String content) {
    List<String> out = new ArrayList<>();
    if (content == null) return out;
    String[] parts = content.split("\\r?\\n\\r?\\n");
    for (String p : parts) {
      String t = p.trim();
      if (!t.isEmpty()) out.add(t);
    }
    return out;
  }
}
