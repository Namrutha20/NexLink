package com.nexlink.service;
import com.nexlink.model.*; import com.nexlink.repository.*; import org.springframework.data.redis.core.StringRedisTemplate; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional;
import java.net.URI; import java.time.*; import java.util.*; import java.security.SecureRandom;
@Service public class UrlService {
 private final ShortUrlRepository urls; private final ClickEventRepository events; private final StringRedisTemplate redis;
 private static final String ABC="0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ"; private final SecureRandom random=new SecureRandom();
 public UrlService(ShortUrlRepository u,ClickEventRepository e,StringRedisTemplate r){urls=u;events=e;redis=r;}
 @Transactional public ShortUrl create(String raw,String alias,Instant expiry){
  String url=validate(raw); if(expiry!=null&&!expiry.isAfter(Instant.now()))throw new IllegalArgumentException("Expiry must be in the future.");
  String code=(alias==null||alias.isBlank())?newCode():alias;
  if(alias!=null&&!alias.isBlank()&&!alias.matches("[A-Za-z0-9_-]{3,24}"))throw new IllegalArgumentException("Alias must be 3–24 characters (letters, numbers, _ or -).");
  if(urls.existsByCode(code))throw new IllegalArgumentException("This alias is already taken.");
  ShortUrl saved=urls.save(new ShortUrl(url,code,expiry)); cache(code,url,expiry); return saved;
 }
 private String newCode(){for(int n=0;n<12;n++){StringBuilder b=new StringBuilder();for(int i=0;i<7;i++)b.append(ABC.charAt(random.nextInt(ABC.length())));if(!urls.existsByCode(b.toString()))return b.toString();}throw new IllegalStateException("Unable to allocate a unique code.");}
 private String validate(String raw){try{URI u=URI.create(raw.trim());if(u.getHost()==null||!(u.getScheme().equalsIgnoreCase("http")||u.getScheme().equalsIgnoreCase("https")))throw new Exception();return u.toASCIIString();}catch(Exception e){throw new IllegalArgumentException("Enter a valid HTTP or HTTPS URL.");}}
 private void cache(String code,String url,Instant expiry){try{if(expiry==null)redis.opsForValue().set("nex:"+code,url);else{long s=Duration.between(Instant.now(),expiry).getSeconds();if(s>0)redis.opsForValue().set("nex:"+code,url,Duration.ofSeconds(s));}}catch(Exception ignored){}}
 public String resolve(String code){try{String v=redis.opsForValue().get("nex:"+code);if(v!=null)return v;}catch(Exception ignored){} ShortUrl u=get(code);if(u.isExpired())throw new NoSuchElementException("This short link has expired.");cache(code,u.getOriginalUrl(),u.getExpiresAt());return u.getOriginalUrl();}
 @Transactional public void click(String code,String ref){ShortUrl u=get(code);if(u.isExpired())throw new NoSuchElementException("This short link has expired.");u.incrementClicks();events.save(new ClickEvent(code,ref==null||ref.isBlank()?"Direct":ref.substring(0,Math.min(512,ref.length()))));}
 public ShortUrl get(String code){return urls.findByCode(code).orElseThrow(()->new NoSuchElementException("Short link not found."));}
 public List<ShortUrl> list(){return urls.findTop100ByOrderByCreatedAtDesc();}
 @Transactional public void delete(String code){urls.delete(get(code));try{redis.delete("nex:"+code);}catch(Exception ignored){}}
 public Map<String,Object> analytics(String code){ShortUrl u=get(code);List<Map<String,Object>> daily=events.daily(code).stream().map(x->Map.<String,Object>of("day",x[0].toString(),"clicks",x[1])).toList();List<Map<String,Object>> refs=events.referrers(code).stream().map(x->Map.<String,Object>of("source",x[0],"clicks",x[1])).toList();List<Map<String,Object>> recent=events.findTop20ByShortCodeOrderByClickedAtDesc(code).stream().map(x->Map.<String,Object>of("clickedAt",x.getClickedAt().toString(),"referrer",x.getReferrer())).toList();return Map.of("code",code,"originalUrl",u.getOriginalUrl(),"totalClicks",events.countByShortCode(code),"dailyClicks",daily,"referrers",refs,"recentClicks",recent);}
}
