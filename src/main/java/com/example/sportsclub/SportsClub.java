package com.example.sportsclub;

import java.sql.*;
import java.util.*;

public class SportsClub {
    private final String name;

    public SportsClub(String name) { this.name = name; }

    // CREATE
    public void addMember(Person person) {
        String sql = "INSERT INTO member(id, role, name, age, experience_years) VALUES (?, ?, ?, ?, ?)";
        try (var con = DB.getConnection(); var ps = con.prepareStatement(sql)) {

            ps.setInt(1, person.getId());
            ps.setString(2, person.getRole());
            ps.setString(3, person.getName());

            if (person instanceof Player p) {
                ps.setInt(4, p.getAge());
                ps.setNull(5, Types.INTEGER);
            } else {
                Coach c = (Coach) person;
                ps.setNull(4, Types.INTEGER);
                ps.setInt(5, c.getExperienceYears());
            }

            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("DB error (addMember): " + e.getMessage(), e);
        }
    }

    // READ ALL
    public List<Person> getMembers() {
        return selectMembers("SELECT * FROM member", null);
    }

    // READ BY ID
    public Person findMemberById(int id) {
        var list = selectMembers("SELECT * FROM member WHERE id = ?", id);
        return list.isEmpty() ? null : list.get(0);
    }

    // UPDATE ONLY NAME (қалдырсаңыз болады)
    public boolean updateName(int id, String newName) {
        String sql = "UPDATE member SET name = ? WHERE id = ?";
        try (var con = DB.getConnection(); var ps = con.prepareStatement(sql)) {
            ps.setString(1, newName);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("DB error (updateName): " + e.getMessage(), e);
        }
    }

    // ✅ FULL UPDATE (name + age/experienceYears)
    // Player болса: age жаңарады, experience_years NULL болады
    // Coach болса: experience_years жаңарады, age NULL болады
    public boolean updateMember(int id, String newName, Integer newAge, Integer newExperienceYears) {
        Person existing = findMemberById(id);
        if (existing == null) return false;

        if (existing instanceof Player oldPlayer) {
            String sql = "UPDATE member SET name = ?, age = ?, experience_years = NULL WHERE id = ?";
            try (var con = DB.getConnection(); var ps = con.prepareStatement(sql)) {
                String finalName = (newName != null) ? newName : oldPlayer.getName();
                int finalAge = (newAge != null) ? newAge : oldPlayer.getAge();

                ps.setString(1, finalName);
                ps.setInt(2, finalAge);
                ps.setInt(3, id);

                return ps.executeUpdate() > 0;
            } catch (SQLException e) {
                throw new RuntimeException("DB error (updateMember Player): " + e.getMessage(), e);
            }
        } else {
            Coach oldCoach = (Coach) existing;
            String sql = "UPDATE member SET name = ?, experience_years = ?, age = NULL WHERE id = ?";
            try (var con = DB.getConnection(); var ps = con.prepareStatement(sql)) {
                String finalName = (newName != null) ? newName : oldCoach.getName();
                int finalExp = (newExperienceYears != null) ? newExperienceYears : oldCoach.getExperienceYears();

                ps.setString(1, finalName);
                ps.setInt(2, finalExp);
                ps.setInt(3, id);

                return ps.executeUpdate() > 0;
            } catch (SQLException e) {
                throw new RuntimeException("DB error (updateMember Coach): " + e.getMessage(), e);
            }
        }
    }

    // DELETE
    public boolean deleteById(int id) {
        String sql = "DELETE FROM member WHERE id = ?";
        try (var con = DB.getConnection(); var ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("DB error (deleteById): " + e.getMessage(), e);
        }
    }

    // helper SELECT
    private List<Person> selectMembers(String sql, Integer id) {
        List<Person> list = new ArrayList<>();
        try (var con = DB.getConnection(); var ps = con.prepareStatement(sql)) {

            if (id != null) ps.setInt(1, id);

            try (var rs = ps.executeQuery()) {
                while (rs.next()) {
                    int mid = rs.getInt("id");
                    String role = rs.getString("role");
                    String mname = rs.getString("name");

                    if ("Player".equalsIgnoreCase(role)) {
                        list.add(new Player(mid, mname, rs.getInt("age")));
                    } else if ("Coach".equalsIgnoreCase(role)) {
                        list.add(new Coach(mid, mname, rs.getInt("experience_years")));
                    } else {
                        // role басқа болып кетсе де құлатпаймыз
                        throw new RuntimeException("Unknown role in DB: " + role);
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("DB error (selectMembers): " + e.getMessage(), e);
        }
        return list;
    }
}
