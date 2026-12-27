package com.fualfit;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.security.Principal;
import java.time.LocalDate;
import java.util.*;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
class ApiController {
    private final JdbcTemplate db;
    private final PasswordEncoder encoder;

    ApiController(JdbcTemplate db, PasswordEncoder encoder) {
        this.db = db;
        this.encoder = encoder;
    }

    record Signup(@NotBlank @Email String email, @NotNull @Size(min = 8, max = 64) String password,
        @Min(18) @Max(120) int age, @Min(60) @Max(700) int weightLb, @Min(48) @Max(96) int heightIn,
        @NotNull @Pattern(regexp = "female|male") String sex,
        @DecimalMin("1.2") @DecimalMax("1.725") double activity) {}

    record Food(@NotBlank @Size(max = 100) String name, @Min(0) @Max(5000) int calories, @NotNull LocalDate date) {}

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    void register(@Valid @RequestBody Signup s) {
        try {
            db.update("insert into users(email, password_hash, age, weight_lb, height_in, sex, activity) values (?,?,?,?,?,?,?)",
                s.email().trim().toLowerCase(), encoder.encode(s.password()), s.age(), s.weightLb(), s.heightIn(), s.sex(), s.activity());
        } catch (DuplicateKeyException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
    }

    // Mifflin-St Jeor estimate of calories to maintain weight
    @GetMapping("/me")
    Map<String, Long> me(Principal who) {
        var u = db.queryForMap("select * from users where email = ?", who.getName());
        double base = 10 * num(u, "weight_lb") * 0.4536 + 6.25 * num(u, "height_in") * 2.54
            - 5 * num(u, "age") + ("male".equals(u.get("sex")) ? 5 : -161);
        return Map.of("maintenance", Math.round(base * num(u, "activity")));
    }

    private double num(Map<String, Object> row, String key) {
        return ((Number) row.get(key)).doubleValue();
    }

    @GetMapping("/foods")
    List<Map<String, Object>> foods(Principal who,
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return db.queryForList("select f.id, f.name, f.calories from foods f join users u on u.id = f.user_id where u.email = ? and f.eaten_on = ? order by f.id",
            who.getName(), date);
    }

    @PostMapping("/foods")
    void add(Principal who, @Valid @RequestBody Food f) {
        db.update("insert into foods(user_id, name, calories, eaten_on) values ((select id from users where email = ?),?,?,?)",
            who.getName(), f.name(), f.calories(), f.date());
    }

    @DeleteMapping("/foods/{id}")
    void delete(Principal who, @PathVariable("id") int id) {
        db.update("delete from foods where id = ? and user_id = (select id from users where email = ?)", id, who.getName());
    }
}
