package com.example.redditvault.redditAccount;

import com.example.redditvault.JwtService;
import com.example.redditvault.client.JobStatusRepository;
import com.example.redditvault.client.RedditClientService;
import com.example.redditvault.client.User;
import com.example.redditvault.client.dto.SavedRequest;
import com.example.redditvault.redditPost.RedditPost;
import com.example.redditvault.web.UserTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@RestController
@RequestMapping(path = "api/v1/redditaccount")
public class RedditAccountController {
    private final RedditClientService redditClientService;
    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;


    @Autowired
    public RedditAccountController(RedditClientService redditClientService, JwtService jwtService,
                                   UserDetailsService userDetailsService) {
        this.redditClientService = redditClientService;
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
    }

    @CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
    @GetMapping("/me/{redditUsername}")
    public ResponseEntity<String> getUserInfo(@RequestHeader("Authorization") String authHeader, @PathVariable String redditUsername) {
        // TODO: extract email from jwt then pass it to service to get Reddit username and than
        // we can get other infos
        if(authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Missing auth token");
        }
        String jwt = authHeader.substring(7);
        try {
            String userJson = redditClientService.getUserInfo(jwt, redditUsername);
            return ResponseEntity.ok(userJson);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }
    @CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
    @GetMapping("/me")
    public ResponseEntity<?> getUserInfo(@RequestHeader("Authorization") String authHeader) {
        // TODO: extract email from jwt then pass it to service to get Reddit username and than
        // we can get other infos
        if(authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Missing auth token");
        }
        String jwt = authHeader.substring(7);
        final String userEmail = jwtService.extractUsername(jwt);
        UserTest user = (UserTest) this.userDetailsService.loadUserByUsername(userEmail);
        List<User> redditUsers = new ArrayList<User>();
        Set<RedditAccount> userRedditAccounts = user.getRedditAccounts();
        for(RedditAccount account: userRedditAccounts){
            User redditUser = new User(account.getRedditUsername(), account.getId());
            redditUsers.add(redditUser);
        }
        return ResponseEntity.ok(redditUsers);
    }

    @CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
    @PostMapping("/me/{redditUsername}/saved")
    public ResponseEntity<List<Optional<RedditPost>>> getUserSaved(@PathVariable String redditUsername)throws Exception {
        List<Optional<RedditPost>> posts = redditClientService.getUserSaved(redditUsername);
        return ResponseEntity.ok(posts);
    }
}
