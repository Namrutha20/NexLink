package com.nexlink.repository;
import com.nexlink.model.ClickEvent; import org.springframework.data.jpa.repository.JpaRepository; import org.springframework.data.jpa.repository.Query; import org.springframework.data.repository.query.Param; import java.util.List;
public interface ClickEventRepository extends JpaRepository<ClickEvent,Long>{
 long countByShortCode(String code);
 List<ClickEvent> findTop20ByShortCodeOrderByClickedAtDesc(String code);
 @Query("select function('date',c.clickedAt),count(c) from ClickEvent c where c.shortCode=:code group by function('date',c.clickedAt) order by function('date',c.clickedAt)")
 List<Object[]> daily(@Param("code") String code);
 @Query("select coalesce(c.referrer,'Direct'),count(c) from ClickEvent c where c.shortCode=:code group by c.referrer order by count(c) desc")
 List<Object[]> referrers(@Param("code") String code);
}
