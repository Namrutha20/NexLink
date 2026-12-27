package com.nexlink.controller;
import com.nexlink.model.ShortUrl; import com.nexlink.service.UrlService; import jakarta.servlet.http.HttpServletRequest; import jakarta.validation.Valid; import jakarta.validation.constraints.*; import org.springframework.beans.factory.annotation.Value; import org.springframework.http.*; import org.springframework.web.bind.annotation.*; import org.springframework.web.servlet.view.RedirectView; import java.time.Instant; import java.util.*; import java.util.concurrent.ConcurrentHashMap;
@RestController public class UrlController {
 private final UrlService service; private final String base; private final Map<String,Deque<Instant>> limits=new ConcurrentHashMap<>();
 public UrlController(UrlService s,@Value("${app.base-url}")String b){service=s;base=b;}
 public record CreateRequest(@NotBlank @Size(max=2048)String originalUrl,@Size(max=24)String customAlias,Instant expiresAt){}
 @PostMapping("/api/urls") public Map<String,Object> create(@Valid @RequestBody CreateRequest r,HttpServletRequest req){limit(req.getRemoteAddr());return dto(service.create(r.originalUrl(),r.customAlias(),r.expiresAt()));}
 @GetMapping("/api/urls") public List<Map<String,Object>> list(){return service.list().stream().map(this::dto).toList();}
 @GetMapping("/api/urls/{code}/analytics") public Map<String,Object> analytics(@PathVariable String code){return service.analytics(code);}
 @DeleteMapping("/api/urls/{code}") public ResponseEntity<Void> delete(@PathVariable String code){service.delete(code);return ResponseEntity.noContent().build();}
 @GetMapping("/{code:[A-Za-z0-9_-]{3,24}}") public RedirectView redirect(@PathVariable String code,HttpServletRequest req){String target=service.resolve(code);service.click(code,req.getHeader("Referer"));RedirectView v=new RedirectView(target);v.setStatusCode(HttpStatus.FOUND);return v;}
 @GetMapping("/api/health") public Map<String,String> health(){return Map.of("status","ok","application","nexlink-api");}
 @ExceptionHandler(IllegalArgumentException.class) public ResponseEntity<Map<String,String>> bad(IllegalArgumentException e){return ResponseEntity.badRequest().body(Map.of("error",e.getMessage()));}
 @ExceptionHandler(NoSuchElementException.class) public ResponseEntity<Map<String,String>> missing(NoSuchElementException e){return ResponseEntity.status(404).body(Map.of("error",e.getMessage()));}
 private Map<String,Object> dto(ShortUrl u){Map<String,Object>m=new LinkedHashMap<>();m.put("id",u.getId());m.put("code",u.getCode());m.put("originalUrl",u.getOriginalUrl());m.put("shortUrl",base+"/"+u.getCode());m.put("createdAt",u.getCreatedAt().toString());m.put("expiresAt",u.getExpiresAt()==null?null:u.getExpiresAt().toString());m.put("clickCount",u.getClickCount());return m;}
 private void limit(String ip){Deque<Instant> q=limits.computeIfAbsent(ip,k->new ArrayDeque<>());synchronized(q){Instant now=Instant.now();while(!q.isEmpty()&&q.peekFirst().isBefore(now.minusSeconds(60)))q.removeFirst();if(q.size()>=20)throw new IllegalArgumentException("Rate limit reached. Try again in a minute.");q.addLast(now);}}
}
