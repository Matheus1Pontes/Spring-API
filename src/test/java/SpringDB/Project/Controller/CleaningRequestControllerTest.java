package SpringDB.Project.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(CleaningRequestController.class)
public class CleaningRequestControllerTest {

    @Autowired
    private MockMvc mockMvc;
}
