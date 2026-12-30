package com.logistics.api;

import com.logistics.api.common.BizException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/kb")
@CrossOrigin
public class KbController {
    private final JdbcTemplate db;

    public KbController(JdbcTemplate db) {
        this.db = db;
    }

    @GetMapping
    public List<Map<String, Object>> list() {
        return db.queryForList("SELECT * FROM t_kb_article ORDER BY id DESC");
    }

    @PostMapping
    public Map<String, Object> create(@RequestBody Map<String, Object> x) {
        String title = String.valueOf(x.getOrDefault("title", "")).trim();
        String keywords = String.valueOf(x.getOrDefault("keywords", "")).trim();
        String content = String.valueOf(x.getOrDefault("content", "")).trim();
        if (title.isEmpty() || content.isEmpty()) throw BizException.badRequest("标题与正文不能为空");
        db.update("INSERT INTO t_kb_article(title,keywords,content,status) VALUES(?,?,?,1)", title, keywords, content);
        return Map.of("success", true);
    }

    @PutMapping("/{id}")
    public Map<String, Object> update(@PathVariable long id, @RequestBody Map<String, Object> x) {
        int n = db.update(
            "UPDATE t_kb_article SET title=?, keywords=?, content=?, status=? WHERE id=?",
            x.get("title"), x.get("keywords"), x.get("content"), x.getOrDefault("status", 1), id
        );
        if (n != 1) throw BizException.notFound("知识条目不存在");
        return Map.of("success", true);
    }

    @DeleteMapping("/{id}")
    public Map<String, Object> delete(@PathVariable long id) {
        db.update("DELETE FROM t_kb_article WHERE id=?", id);
        return Map.of("success", true);
    }
}
