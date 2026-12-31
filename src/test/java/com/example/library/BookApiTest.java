package com.example.library;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class BookApiTest {
    @Autowired MockMvc mvc;
    @Autowired BookRepository books;
    @Autowired MemberRepository members;

    @Test
    void cannotBorrowTwice() throws Exception {
        Book book = new Book();
        book.setTitle("Dune");
        book.setAuthor("Frank Herbert");
        book.setIsbn("123");
        Long id = books.save(book).getId();
        Member member = new Member();
        member.setName("Meera");
        member.setEmail("meera@example.com");
        String body = "{\"memberId\":" + members.save(member).getId() + "}";

        mvc.perform(post("/api/books/{id}/borrow", id).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.member").value("Meera"));
        mvc.perform(post("/api/books/{id}/borrow", id).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict());
    }

    @Test
    void rejectsBlankTitle() throws Exception {
        mvc.perform(post("/api/books").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"\",\"author\":\"A\",\"isbn\":\"1\"}"))
                .andExpect(status().isBadRequest());
    }
}
