package com.aneesh.rest.secure;

import java.util.List;
import java.util.Map;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

@RestController
public class ApiController {

    public record Me(String username, List<String> authorities) {
    }

    @GetMapping("/api/public/ping")
    public Map<String, String> ping() {
        return Map.of("status", "ok");
    }

    /** Protected by HTTP Basic. */
    @GetMapping("/api/basic/me")
    public Me basicMe(Authentication auth) {
        return me(auth);
    }

    /** Protected by a JWT bearer token. */
    @GetMapping("/api/me")
    public Me me(Authentication auth) {
        return new Me(auth.getName(), auth.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList());
    }

    @GetMapping("/api/reports")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public List<String> reports() {
        return List.of("Monthly sales", "Reader feedback");
    }

    @DeleteMapping("/api/reports/{name}")
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, String> deleteReport(@PathVariable String name) {
        return Map.of("deleted", name);
    }
}
