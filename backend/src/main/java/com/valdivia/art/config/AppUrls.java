package com.valdivia.art.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class AppUrls {
  private final String baseUrl;

  public AppUrls(@Value("${app.url}") String baseUrl) {
    this.baseUrl = baseUrl.replaceAll("/+$", "");
  }

  public String baseUrl() {
    return baseUrl;
  }

  // Email clients have no page origin, so site-relative paths like /media/<id> must be made absolute.
  public String absolute(String pathOrUrl) {
    if (pathOrUrl == null || !pathOrUrl.startsWith("/")) {
      return pathOrUrl;
    }
    return baseUrl + pathOrUrl;
  }
}
