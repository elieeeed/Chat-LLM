package com.example.rag.dto;

import java.io.Serializable;

public class AskRequest implements Serializable {
  public String namespace;
  public String question;
}
