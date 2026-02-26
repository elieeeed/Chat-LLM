package com.example.rag.dto;

import java.io.Serializable;
import java.util.List;

public class IngestRequest implements Serializable {
  public String rootPath;
  public String namespace;
  public List<String> include;
  public List<String> exclude;
  public Integer maxFileSizeKB;
  public Boolean dryRun;
}
