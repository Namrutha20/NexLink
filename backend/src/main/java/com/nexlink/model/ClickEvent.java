package com.nexlink.model;
import jakarta.persistence.*; import java.time.Instant;
@Entity @Table(name="click_events",indexes=@Index(name="idx_click_code_time",columnList="shortCode,clickedAt"))
public class ClickEvent {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,length=32) private String shortCode;
 @Column(nullable=false) private Instant clickedAt;
 @Column(length=512) private String referrer;
 protected ClickEvent(){}
 public ClickEvent(String code,String ref){shortCode=code;referrer=ref;clickedAt=Instant.now();}
 public String getReferrer(){return referrer;} public Instant getClickedAt(){return clickedAt;}
}
