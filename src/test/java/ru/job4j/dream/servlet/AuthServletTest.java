package ru.job4j.dream.servlet;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.job4j.dream.model.User;
import ru.job4j.dream.store.MemStore;
import ru.job4j.dream.store.PsqlStore;
import ru.job4j.dream.store.Store;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AuthServletTest {
        @Test
        public void whenAuth() throws IOException, ServletException {
            Store store = MemStore.instOf();
            try (MockedStatic<PsqlStore> psqlStore = Mockito.mockStatic(PsqlStore.class)) {
                psqlStore.when(PsqlStore::instOf).thenReturn(store);
                HttpServletRequest req = mock(HttpServletRequest.class);
                HttpServletResponse resp = mock(HttpServletResponse.class);
                HttpSession sc = mock(HttpSession.class);
                when(req.getSession()).thenReturn(sc);
                when(req.getParameter("email")).thenReturn("root@root.com");
                when(req.getParameter("password")).thenReturn("root");
                User actual = store.findUserByEmailPassword("root@root.com", "root");
                new AuthServlet().doPost(req, resp);
                assertEquals("root@root.com", actual.getEmail());
            }
        }
    }
