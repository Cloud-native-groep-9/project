package be.ucll.cloudnative.groep9.global;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/status")
public class StatusController {
    @GetMapping
    public Map<String, String> status() {
        return Map.of("message", "Finance app backend is running or is it? v2");
    }
}
