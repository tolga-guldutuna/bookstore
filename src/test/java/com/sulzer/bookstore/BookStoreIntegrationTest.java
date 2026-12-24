package com.sulzer.bookstore;

import com.sulzer.bookstore.constants.Category;
import com.sulzer.bookstore.domain.Book;
import com.sulzer.bookstore.domain.BookRepository;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.Assert.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Exercises controller, service and repository together on the in-memory database. */
@RunWith(SpringRunner.class)
@SpringBootTest
@AutoConfigureMockMvc
public class BookStoreIntegrationTest {
    @Autowired
    private MockMvc mvc;
    @Autowired
    private BookRepository books;

    @Before
    public void setUp() {
        books.deleteAll();
        save(1L, 5);
        save(2L, 1);
    }

    @Test
    public void sellingMovesStockToSold() throws Exception {
        mvc.perform(put("/api/sell-book/1")).andExpect(status().isOk());
        assertStock(1L, 4, 1);
    }

    @Test
    public void failedBulkSaleRollsBackEveryBook() throws Exception {
        mvc.perform(put("/api/sell-books").contentType(MediaType.APPLICATION_JSON)
                .content("[{\"bookId\":1,\"quantity\":2},{\"bookId\":2,\"quantity\":3}]"))
                .andExpect(status().isBadRequest());
        assertStock(1L, 5, 0);
        assertStock(2L, 1, 0);
    }

    @Test
    public void reportsAnUnknownBookAsNotFound() throws Exception {
        mvc.perform(put("/api/sell-book/99")).andExpect(status().isNotFound());
    }

    private void save(long id, int totalCount) {
        books.save(Book.builder().id(id).title("Book " + id).author("Author").category(Category.DRAMA)
                .price(10).totalCount(totalCount).build());
    }

    private void assertStock(long id, int totalCount, int sold) {
        Book book = books.findById(id).get();
        assertEquals(totalCount, book.getTotalCount());
        assertEquals(sold, book.getSold());
    }
}
