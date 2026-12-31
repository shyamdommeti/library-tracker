package com.example.library;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/members")
@RequiredArgsConstructor
public class MemberController {
    private final MemberRepository members;

    @GetMapping
    public List<Member> list() {
        return members.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Member add(@Valid @RequestBody MemberRequest request) {
        String email = request.email().trim();
        if (members.existsByEmailIgnoreCase(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This email is already registered");
        }
        Member member = new Member();
        member.setName(request.name().trim());
        member.setEmail(email);
        return members.save(member);
    }
}
