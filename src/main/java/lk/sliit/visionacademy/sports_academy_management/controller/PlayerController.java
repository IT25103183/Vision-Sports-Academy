package lk.sliit.visionacademy.sports_academy_management.controller;
import lk.sliit.visionacademy.sports_academy_management.dto.PlayerRequest;
import lk.sliit.visionacademy.sports_academy_management.entity.*;
import lk.sliit.visionacademy.sports_academy_management.service.PlayerService;
import lk.sliit.visionacademy.sports_academy_management.service.AccessScopeService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController @RequestMapping("/api/players")
public class PlayerController {
 private final PlayerService service; private final AccessScopeService access;
 public PlayerController(PlayerService service, AccessScopeService access){this.service=service;this.access=access;}
 @GetMapping public List<Map<String,Object>> all(@RequestParam(required=false) String search, HttpSession session){
  String role=String.valueOf(session.getAttribute("role")), username=String.valueOf(session.getAttribute("user"));
  String query=search==null?"":search.trim().toLowerCase(Locale.ROOT);
  return access.playersFor(role,username).stream()
   .filter(p->query.isBlank()||p.getFullName().toLowerCase(Locale.ROOT).contains(query)||p.getPlayerCode().toLowerCase(Locale.ROOT).contains(query)||p.getAgeGroup().toLowerCase(Locale.ROOT).contains(query))
   .map(p->map(p,role)).toList();
 }
 @GetMapping("/{id}") public org.springframework.http.ResponseEntity<Map<String,Object>> get(@PathVariable Long id,HttpSession session){
  String role=String.valueOf(session.getAttribute("role")), username=String.valueOf(session.getAttribute("user"));
  if(!access.canAccessPlayer(role,username,id)) return org.springframework.http.ResponseEntity.notFound().build();
  return org.springframework.http.ResponseEntity.ok(map(service.get(id),role));
 }
 @PostMapping public Map<String,Object> create(@RequestBody PlayerRequest r){Player p=new Player();copy(p,r);return map(service.save(p,r.parentId(),r.username(),r.password()),"ADMIN");}
 @PutMapping("/{id}") public Map<String,Object> update(@PathVariable Long id,@RequestBody PlayerRequest r){Player p=new Player();copy(p,r);return map(service.update(id,p,r.parentId()),"ADMIN");}
 @DeleteMapping("/{id}") public Map<String,Object> delete(@PathVariable Long id){service.delete(id);return Map.of("success",true);}
 private void copy(Player p,PlayerRequest r){p.setPlayerCode(r.playerCode());p.setFullName(r.fullName());p.setDateOfBirth(r.dateOfBirth());p.setAgeGroup(r.ageGroup());p.setMedicalInformation(r.medicalInformation());p.setKitSize(r.kitSize());p.setStatus(r.status()==null?AccountStatus.ACTIVE:r.status());}
 private Map<String,Object> map(Player p,String role){Map<String,Object> m=new LinkedHashMap<>();m.put("id",p.getId());m.put("playerCode",p.getPlayerCode());m.put("fullName",p.getFullName());m.put("dateOfBirth",p.getDateOfBirth());m.put("ageGroup",p.getAgeGroup());if("ADMIN".equals(role)||"PARENT".equals(role)||"PLAYER".equals(role))m.put("medicalInformation",p.getMedicalInformation());m.put("kitSize",p.getKitSize());m.put("status",p.getStatus());m.put("parentId",p.getParent()==null?null:p.getParent().getId());m.put("parentName",p.getParent()==null?"":p.getParent().getFullName());return m;}
}
