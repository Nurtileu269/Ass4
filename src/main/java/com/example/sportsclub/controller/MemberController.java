package com.example.sportsclub.controller;

import com.example.sportsclub.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/members")
public class MemberController {

    private final SportsClub club = new SportsClub("Astana Sports Club");

    // 1) Add Player (POST)
    @PostMapping("/player")
    public String addPlayer(@RequestBody MemberRequest r) {
        if (r.name == null || r.age == null) return "name and age required";
        club.addMember(new Player(r.id, r.name, r.age));
        return "Player added";
    }

    // 2) Add Coach (POST)
    @PostMapping("/coach")
    public String addCoach(@RequestBody MemberRequest r) {
        if (r.name == null || r.experienceYears == null) return "name and experienceYears required";
        club.addMember(new Coach(r.id, r.name, r.experienceYears));
        return "Coach added";
    }

    // 3) View Members (GET ALL)
    @GetMapping
    public List<Person> viewMembers() {
        return club.getMembers();
    }

    // 4) Search Member by ID (GET BY ID)
    @GetMapping("/{id}")
    public Person searchById(@PathVariable int id) {
        return club.findMemberById(id);
    }

    // 5) Update Member Name (DB) (PUT)
    @PutMapping("/{id}/name")
    public String updateName(@PathVariable int id, @RequestBody NameUpdate body) {
        if (body == null || body.name == null) return "name required";
        boolean ok = club.updateName(id, body.name);
        return ok ? "Updated" : "Not found";
    }

    // 6) Delete Member by ID (DB) (DELETE)
    @DeleteMapping("/{id}")
    public String deleteById(@PathVariable int id) {
        boolean ok = club.deleteById(id);
        return ok ? "Deleted" : "Not found";
    }

    // DTO тек update name үшін
    public static class NameUpdate {
        public String name;
    }
}
