package com.example.sportsclub.controller;

import com.example.sportsclub.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/members")
public class MemberController {

    private final SportsClub club = new SportsClub("Astana Sports Club");

    // 1) Add Player (POST) -> JSON қайтарады
    @PostMapping("/player")
    public ResponseEntity<Person> addPlayer(@RequestBody MemberRequest r) {
        if (r == null || r.name == null || r.age == null) {
            throw new IllegalArgumentException("name and age required");
        }
        Player p = new Player(r.id, r.name, r.age);
        club.addMember(p);
        return ResponseEntity.status(HttpStatus.CREATED).body(p);
    }

    // 2) Add Coach (POST) -> JSON қайтарады
    @PostMapping("/coach")
    public ResponseEntity<Person> addCoach(@RequestBody MemberRequest r) {
        if (r == null || r.name == null || r.experienceYears == null) {
            throw new IllegalArgumentException("name and experienceYears required");
        }
        Coach c = new Coach(r.id, r.name, r.experienceYears);
        club.addMember(c);
        return ResponseEntity.status(HttpStatus.CREATED).body(c);
    }

    // 3) View Members (GET ALL)
    @GetMapping
    public List<Person> viewMembers() {
        return club.getMembers();
    }

    // 4) Search Member by ID (GET BY ID)
    @GetMapping("/{id}")
    public Person searchById(@PathVariable int id) {
        Person p = club.findMemberById(id);
        if (p == null) throw new RuntimeException("Member not found: " + id);
        return p;
    }

    // 5) Update Member (FULL UPDATE) (PUT)
    // Player үшін: name + age
    // Coach үшін: name + experienceYears
    @PutMapping("/{id}")
    public Person update(@PathVariable int id, @RequestBody UpdateMemberRequest body) {
        if (body == null) {
            throw new IllegalArgumentException("Body required");
        }

        boolean ok = club.updateMember(
                id,
                body.name,
                body.age,
                body.experienceYears
        );

        if (!ok) {
            throw new RuntimeException("Member not found: " + id);
        }

        return club.findMemberById(id);
    }

    // 6) Delete Member by ID (DELETE)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable int id) {
        boolean ok = club.deleteById(id);
        if (!ok) return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        return ResponseEntity.noContent().build(); // 204
    }

    // DTO: update үшін
    public static class UpdateMemberRequest {
        public String name;
        public Integer age;              // Player үшін
        public Integer experienceYears;  // Coach үшін
    }
}
