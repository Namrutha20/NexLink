package com.nexlink.model;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="short_urls", indexes=@Index(name="idx_short_code",columnList="code",unique=true))
public class ShortUrl {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,length=2048) private String originalUrl;
 @Column(nullable=false,unique=true,length=32) private String code;
 @Column(nullable=false) private Instant createdAt;
 private Instant expiresAt;
 @Column(nullable=false) private long clickCount=0;
 protected ShortUrl(){}
 public ShortUrl(String url,String code,Instant expiry){this.originalUrl=url;this.code=code;this.expiresAt=expiry;this.createdAt=Instant.now();}
 public Long getId(){return id;} public String getOriginalUrl(){return originalUrl;} public String getCode(){return code;}
 public Instant getCreatedAt(){return createdAt;} public Instant getExpiresAt(){return expiresAt;} public long getClickCount(){return clickCount;}
 public void incrementClicks(){clickCount++;} public boolean isExpired(){return expiresAt!=null&&expiresAt.isBefore(Instant.now());}
}
